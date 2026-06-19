package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_session")
data class UserSession(
    @PrimaryKey val id: String = "current_user",
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "HOUSEHOLD", "COLLECTOR", "ADMIN"
    val greenCredits: Int = 120,
    val totalImpactKg: Double = 45.5,
    val address: String = "Greenfield Apartments, Block B-402, Metro City"
)

@Entity(tableName = "smart_bins")
data class SmartBin(
    @PrimaryKey val binId: String,
    val name: String,
    val type: String, // "WET", "DRY"
    val fillLevel: Int, // 0 to 100 percentage
    val capacityKg: Double,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "pickup_requests")
data class PickupRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val binId: String,
    val preferredDate: String,
    val preferredSlot: String, // "Morning (8 AM - 12 PM)", "Afternoon (1 PM - 5 PM)", "Evening (6 PM - 9 PM)"
    val status: String, // "PENDING", "ASSIGNED", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "collection_schedules")
data class CollectionSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val wasteType: String, // "WET & DRY", "DRY & RECYCLABLES", "E-WASTE ONLY"
    val timeSlot: String, // "08:30 AM", "11:00 AM"
    val collectorName: String,
    val status: String // "UPCOMING", "COMPLETED", "MISSED"
)

@Entity(tableName = "rewards")
data class Reward(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val pointsCost: Int,
    val partner: String,
    val description: String,
    val imageResName: String, // "eco_bag", "compost", "discount"
    val claimCode: String = "",
    val isClaimed: Boolean = false
)

@Entity(tableName = "segregation_guides")
data class SegregationGuide(
    @PrimaryKey val itemName: String,
    val category: String, // "WET", "DRY", "HAZARDOUS", "E-WASTE"
    val disposalTip: String
)

@Entity(tableName = "leaderboard_items")
data class LeaderboardItem(
    @PrimaryKey val id: Int,
    val name: String,
    val area: String,
    val greenCredits: Int,
    val rank: Int,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "Missed Pickup", "Full Public Bin", "Damaged Smart Bin", "Other"
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "OPEN", "IN_PROGRESS", "RESOLVED"
    val comment: String = ""
)

@Entity(tableName = "impact_records")
data class ImpactRecord(
    @PrimaryKey val monthYear: String, // "June 2026", "May 2026", etc.
    val kgWet: Double,
    val kgDry: Double,
    val co2SavedKg: Double,
    val pointsEarned: Int
)
