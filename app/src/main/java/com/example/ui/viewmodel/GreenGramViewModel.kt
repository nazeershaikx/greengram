package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.repository.GreenGramRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GreenGramViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GreenGramRepository
    
    // UI state flows
    val userSession: StateFlow<UserSession?>
    val smartBins: StateFlow<List<SmartBin>>
    val pickupRequests: StateFlow<List<PickupRequest>>
    val schedules: StateFlow<List<CollectionSchedule>>
    val rewards: StateFlow<List<Reward>>
    val leaderboard: StateFlow<List<LeaderboardItem>>
    val complaints: StateFlow<List<Complaint>>
    val impactRecords: StateFlow<List<ImpactRecord>>

    // Live search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val segregationGuides: StateFlow<List<SegregationGuide>>

    // System Notifications list managed live in State
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.greenGramDao()
        repository = GreenGramRepository(dao)

        // Initialize lists from DB
        userSession = repository.userSession.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        smartBins = repository.smartBins.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        pickupRequests = repository.pickupRequests.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        schedules = repository.schedules.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        rewards = repository.rewards.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        leaderboard = repository.leaderboard.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        complaints = repository.complaints.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        impactRecords = repository.impactRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Setup guide search flow
        segregationGuides = _searchQuery
            .flatMapLatest { query ->
                if (query.isEmpty()) {
                    repository.segregationGuides
                } else {
                    repository.searchGuides(query)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Prepopulate database and check bin levels for automatic dynamic notifications
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            
            // Listen to smart bins levels to dynamically trigger alerts
            smartBins.collect { bins ->
                val currentAlerts = mutableListOf<NotificationItem>()
                bins.forEach { bin ->
                    if (bin.fillLevel >= 90) {
                        currentAlerts.add(
                            NotificationItem(
                                id = "bin_full_${bin.binId}",
                                title = "🚨 Bin Critical Level!",
                                message = "${bin.name} is ${bin.fillLevel}% full! Schedule a pickup immediately.",
                                time = "Just Now",
                                type = "CRITICAL"
                            )
                        )
                    } else if (bin.fillLevel >= 75) {
                        currentAlerts.add(
                            NotificationItem(
                                id = "bin_high_${bin.binId}",
                                title = "⚠️ Bin High Level Alert",
                                message = "${bin.name} is reaching ${bin.fillLevel}%. Avoid adding heavy compact trash.",
                                time = "1 hour ago",
                                type = "WARNING"
                            )
                        )
                    }
                }
                
                // Add some static informative eco ones too for real-world application depth
                currentAlerts.add(
                    NotificationItem(
                        id = "eco_tip",
                        title = "🌱 Eco-Point Milestone",
                        message = "Collect 80 more GreenCredits to redeem your Organic Compost reward!",
                        time = "3 hours ago",
                        type = "INFO"
                    )
                )
                currentAlerts.add(
                    NotificationItem(
                        id = "schedule_rem",
                        title = "🚛 Collection Tomorrow morning",
                        message = "Rajesh Kumar collects Wet Organic leftovers tomorrow morning 8:30 AM. Keep bins outside.",
                        time = "5 hours ago",
                        type = "INFO"
                    )
                )

                _notifications.value = currentAlerts
            }
        }
    }

    // Search Segregation Guide
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Authenticate / Switch User
    fun login(name: String, email: String, phone: String, role: String) {
        viewModelScope.launch {
            repository.loginUser(name, email, phone, role)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
        }
    }

    // Smart Bin Admin/Simulation Actions
    fun connectNewSmartBin(id: String, name: String, type: String) {
        viewModelScope.launch {
            repository.addSmartBin(id, name, type)
        }
    }

    fun modifyBinLevel(binId: String, newFillLevel: Int) {
        viewModelScope.launch {
            repository.updateBinFillAndCapacity(binId, newFillLevel, 15.0)
        }
    }

    fun deleteBin(binId: String) {
        viewModelScope.launch {
            repository.deleteSmartBin(binId)
        }
    }

    // Pickup request actions
    fun submitPickup(binId: String, date: String, slot: String) {
        viewModelScope.launch {
            repository.submitPickupRequest(binId, date, slot)
        }
    }

    fun updatePickupStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updatePickupStatus(id, status)
        }
    }

    // Reward Actions
    fun claimReward(rewardId: Int, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            val code = repository.claimRewardItem(rewardId)
            onComplete(code)
        }
    }

    // Complaint Actions
    fun submitComplaint(title: String, description: String, category: String) {
        viewModelScope.launch {
            repository.submitComplaint(title, description, category)
        }
    }

    fun adminRespondToComplaint(id: Int, status: String, comment: String) {
        viewModelScope.launch {
            repository.updateComplaintStatus(id, status, comment)
        }
    }

    // Collector actions
    fun collectorMarkPickupComplete(requestId: Int, binId: String) {
        viewModelScope.launch {
            repository.updatePickupStatus(requestId, "COMPLETED")
        }
    }

    // Dismiss custom notification
    fun dismissNotification(id: String) {
        _notifications.value = _notifications.value.filter { it.id != id }
    }
}

// Visual Notification details model
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val type: String // "CRITICAL", "WARNING", "INFO"
)
