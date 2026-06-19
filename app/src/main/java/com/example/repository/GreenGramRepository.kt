package com.example.repository

import com.example.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GreenGramRepository(private val dao: GreenGramDao) {

    val userSession: Flow<UserSession?> = dao.getUserSession()
    val smartBins: Flow<List<SmartBin>> = dao.getAllSmartBins()
    val pickupRequests: Flow<List<PickupRequest>> = dao.getAllPickupRequests()
    val schedules: Flow<List<CollectionSchedule>> = dao.getAllSchedules()
    val rewards: Flow<List<Reward>> = dao.getAllRewards()
    val segregationGuides: Flow<List<SegregationGuide>> = dao.getAllGuides()
    val leaderboard: Flow<List<LeaderboardItem>> = dao.getLeaderboard()
    val complaints: Flow<List<Complaint>> = dao.getAllComplaints()
    val impactRecords: Flow<List<ImpactRecord>> = dao.getAllImpactRecords()

    fun searchGuides(query: String): Flow<List<SegregationGuide>> {
        return dao.searchGuides(query)
    }

    suspend fun loginUser(name: String, email: String, phone: String, role: String) {
        val defaultCredits = when(role) {
            "HOUSEHOLD" -> 520
            "COLLECTOR" -> 150
            else -> 1000
        }
        val defaultImpact = when(role) {
            "HOUSEHOLD" -> 45.5
            "COLLECTOR" -> 320.0
            else -> 12500.0
        }
        val defaultAddress = when(role) {
            "HOUSEHOLD" -> "Greenfield Apartments, Block B-402, Metro City"
            "COLLECTOR" -> "Central Depot #3, West Ward Metro City"
            else -> "Municipal Administration Head Office, City Center"
        }
        val session = UserSession(
            name = name.ifEmpty { "Default User" },
            email = email.ifEmpty { "user@greengram.org" },
            phone = phone.ifEmpty { "+91 98765 43210" },
            role = role,
            greenCredits = defaultCredits,
            totalImpactKg = defaultImpact,
            address = defaultAddress
        )
        dao.insertUserSession(session)
    }

    suspend fun logoutUser() {
        val emptySession = UserSession(
            name = "",
            email = "",
            phone = "",
            role = "LOGGED_OUT",
            greenCredits = 0,
            totalImpactKg = 0.0,
            address = ""
        )
        dao.insertUserSession(emptySession)
    }

    suspend fun addCredits(points: Int) {
        val current = dao.getUserSession().firstOrNull()
        if (current != null) {
            dao.updateUserSession(current.copy(
                greenCredits = current.greenCredits + points,
                totalImpactKg = current.totalImpactKg + (points * 0.1) // 100g recycled per point gained roughly
            ))
        }
    }

    suspend fun deductCredits(points: Int): Boolean {
        val current = dao.getUserSession().firstOrNull()
        if (current != null && current.greenCredits >= points) {
            dao.updateUserSession(current.copy(greenCredits = current.greenCredits - points))
            return true
        }
        return false
    }

    suspend fun addSmartBin(id: String, name: String, type: String) {
        val newBin = SmartBin(
            binId = id,
            name = name,
            type = type,
            fillLevel = 0,
            capacityKg = 15.0
        )
        dao.insertSmartBin(newBin)
    }

    suspend fun updateBinFillAndCapacity(binId: String, fillLevel: Int, capacityKg: Double) {
        val bins = dao.getAllSmartBins().firstOrNull() ?: emptyList()
        val bin = bins.firstOrNull { it.binId == binId }
        if (bin != null) {
            dao.updateSmartBin(bin.copy(fillLevel = fillLevel.coerceIn(0, 100), capacityKg = capacityKg))
        }
    }

    suspend fun simulateEmptyBin(binId: String) {
        val bins = dao.getAllSmartBins().firstOrNull() ?: emptyList()
        val bin = bins.firstOrNull { it.binId == binId }
        if (bin != null) {
            dao.updateSmartBin(bin.copy(fillLevel = 0))
        }
    }

    suspend fun deleteSmartBin(binId: String) {
        dao.deleteSmartBin(binId)
    }

    suspend fun submitComplaint(title: String, description: String, category: String) {
        val comp = Complaint(
            title = title,
            description = description,
            category = category,
            status = "OPEN"
        )
        dao.insertComplaint(comp)
    }

    suspend fun updateComplaintStatus(id: Int, status: String, comment: String) {
        val comps = dao.getAllComplaints().firstOrNull() ?: emptyList()
        val c = comps.firstOrNull { it.id == id }
        if (c != null) {
            dao.updateComplaint(c.copy(status = status, comment = comment))
        }
    }

    suspend fun submitPickupRequest(binId: String, date: String, slot: String) {
        val req = PickupRequest(
            binId = binId,
            preferredDate = date,
            preferredSlot = slot,
            status = "PENDING"
        )
        dao.insertPickupRequest(req)
    }

    suspend fun updatePickupStatus(id: Int, status: String) {
        val requests = dao.getAllPickupRequests().firstOrNull() ?: emptyList()
        val req = requests.firstOrNull { it.id == id }
        if (req != null) {
            dao.updatePickupRequest(req.copy(status = status))
            if (status == "COMPLETED") {
                // Empty the bin as well and add eco points
                simulateEmptyBin(req.binId)
                addCredits(25) // Earn green credits for completed sorted recycle request!
            }
        }
    }

    suspend fun updateScheduleStatus(id: Int, status: String) {
        val schs = dao.getAllSchedules().firstOrNull() ?: emptyList()
        val s = schs.firstOrNull { it.id == id }
        if (s != null) {
            dao.updateSchedule(s.copy(status = status))
        }
    }

    suspend fun claimRewardItem(rewardId: Int): String? {
        val rewardsList = dao.getAllRewards().firstOrNull() ?: emptyList()
        val rc = rewardsList.firstOrNull { it.id == rewardId }
        if (rc != null && !rc.isClaimed) {
            val success = deductCredits(rc.pointsCost)
            if (success) {
                val code = "GG-" + (1000..9999).random() + "-" + ('A'..'Z').random() + ('A'..'Z').random()
                dao.updateReward(rc.copy(isClaimed = true, claimCode = code))
                return code
            }
        }
        return null
    }


    suspend fun prepopulateIfEmpty() {
        withContext(Dispatchers.IO) {
            // Check Smart Bins
            val bins = dao.getAllSmartBins().firstOrNull()
            if (bins.isNullOrEmpty()) {
                dao.insertSmartBin(SmartBin("bin_001", "Kitchen Wet Waste", "WET", 42, 15.0))
                dao.insertSmartBin(SmartBin("bin_002", "Balcony Dry Waste", "DRY", 68, 20.0))
                dao.insertSmartBin(SmartBin("bin_003", "Common Area Block A", "DRY", 95, 50.0))
                dao.insertSmartBin(SmartBin("bin_004", "Kitchen Organic Bin B", "WET", 15, 12.0))
            }

            // Check User Session
            val currentUserDoc = dao.getUserSession().firstOrNull()
            if (currentUserDoc == null) {
                // Preload an initial logged-in user to make the first-turn dashboard fully interactive immediately
                dao.insertUserSession(
                    UserSession(
                        id = "current_user",
                        name = "Aravind Sharma",
                        email = "aravind@greengram.org",
                        phone = "+91 98450 11220",
                        role = "HOUSEHOLD",
                        greenCredits = 520,
                        totalImpactKg = 87.2,
                        address = "Greenfield Apartments, Block B-402, Outer Ring Road, Bengaluru"
                    )
                )
            }

            // Check Schedules
            val sch = dao.getAllSchedules().firstOrNull()
            if (sch.isNullOrEmpty()) {
                dao.insertSchedules(listOf(
                    CollectionSchedule(1, "Mon, Wed, Fri", "WET & ORGANIC", "08:30 AM", "Rajesh Kumar", "UPCOMING"),
                    CollectionSchedule(2, "Tuesdays", "DRY & PLASTICS", "10:15 AM", "Akash Singh", "UPCOMING"),
                    CollectionSchedule(3, "Thursdays", "PAPER & CARDBOARD", "11:00 AM", "Akash Singh", "UPCOMING"),
                    CollectionSchedule(4, "Saturdays", "E-WASTE & HAZARDOUS", "02:30 PM", "Elena D'Souza", "UPCOMING")
                ))
            }

            // Check Rewards
            val rew = dao.getAllRewards().firstOrNull()
            if (rew.isNullOrEmpty()) {
                dao.insertRewards(listOf(
                    Reward(1, "Eco Bamboo Straw & Cutlery Kit", 50, "GreenEarth Co.", "Reusable anti-microbial organic bamboo straw and cutlery set with canvas pouch.", "toothbrush"),
                    Reward(2, "Premium Organic Compost (5 Kg)", 120, "SoilHeal organic", "Nutrient-rich, fully aerobic compost made of municipal wet-waste for premium home gardening.", "compost"),
                    Reward(3, "15% Eco-store Discount Voucher", 80, "Nature Cart", "Flat 15% discount code valid on all bamboo products, natural cosmetics, and solid soaps.", "coupon"),
                    Reward(4, "Foldable Heavy-Duty Canvas Shopping Bag", 100, "GreenLife Corp", "Tote pattern double-stitched durable bag replacing up to 500 single-use bags.", "bag"),
                    Reward(5, "Self-Watering Terracotta Soil Planter", 200, "EarthPots", "Traditional crafted red clay porous planter with water container base for indoor succulents.", "planter")
                ))
            }

            // Check Segregation Guide
            val guides = dao.getAllGuides().firstOrNull()
            if (guides.isNullOrEmpty()) {
                dao.insertGuides(listOf(
                    SegregationGuide("Banana / Fruits Peel", "WET", "Organic compostable. Always toss into the Green Smart Wet Waste bin."),
                    SegregationGuide("Plastic PET Bottle / Cap", "DRY", "Highly recyclable. Wash off remaining liquids, dry, compress, and place in the Blue Dry Waste bin."),
                    SegregationGuide("Eggshells & Teabags", "WET", "Excellent natural nitrogen compost base. Put directly into wet organic container."),
                    SegregationGuide("Cardboard & Newspaper", "DRY", "Flatted and keep completely dry. Wet cardboard is hard to recycle, keep dry."),
                    SegregationGuide("Aluminium Soda Cans", "DRY", "Rinse, crush flat to save space, and deposit in dry waste recyclables."),
                    SegregationGuide("LED Tubelight & Bulbs", "HAZARDOUS", "Dangerous if broken. Place in safe protective wrapping and keep for Saturday specialized Hazardous collection."),
                    SegregationGuide("Lithium Phone Battery", "E-WASTE", "Extremely flammable when compressed in municipal trucks. Highly volatile. Deliver to E-waste center or scheduled collection."),
                    SegregationGuide("Half-Eaten Pizza & Leftovers", "WET", "Organic food residue. Put into wet bin. Clean greased boxes can go in dry waste, soggy boxes in wet waste."),
                    SegregationGuide("Broken Glass Bottle", "HAZARDOUS", "A major safety hazard for manual collectors. Seal securely in cardboard box marked 'Glass' before disposing.")
                ))
            }

            // Check Leaderboard
            val leaders = dao.getLeaderboard().firstOrNull()
            if (leaders.isNullOrEmpty()) {
                dao.insertLeaderboard(listOf(
                    LeaderboardItem(1, "Aravind Sharma (You)", "B-402, Greenfield", 520, 1, isCurrentUser = true),
                    LeaderboardItem(2, "Nisha Kapoor", "A-101, Greenfield", 495, 2),
                    LeaderboardItem(3, "Dr. Rohan Roy", "Penthouse 2, Greenwood", 450, 3),
                    LeaderboardItem(4, "Meera Deshmukh", "C-201, Greenfield", 420, 4),
                    LeaderboardItem(5, "Subramaniam Family", "B-108, Greenfield", 390, 5),
                    LeaderboardItem(6, "Karan Johar", "Block D-502", 310, 6)
                ))
            }

            // Check Impact Records
            val reqs = dao.getAllImpactRecords().firstOrNull()
            if (reqs.isNullOrEmpty()) {
                dao.insertImpactRecords(listOf(
                    ImpactRecord("June 2026 (MTD)", 14.5, 27.2, 32.5, 120),
                    ImpactRecord("May 2026", 24.5, 38.0, 50.1, 200),
                    ImpactRecord("April 2026", 18.0, 32.5, 41.2, 150),
                    ImpactRecord("March 2026", 22.0, 41.0, 52.8, 210)
                ))
            }
        }
    }
}
