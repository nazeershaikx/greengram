package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GreenGramDao {

    // --- User Session ---
    @Query("SELECT * FROM user_session LIMIT 1")
    fun getUserSession(): Flow<UserSession?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSession(session: UserSession)

    @Update
    suspend fun updateUserSession(session: UserSession)

    // --- Smart Bins ---
    @Query("SELECT * FROM smart_bins ORDER BY name ASC")
    fun getAllSmartBins(): Flow<List<SmartBin>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSmartBin(bin: SmartBin)

    @Update
    suspend fun updateSmartBin(bin: SmartBin)

    @Query("DELETE FROM smart_bins WHERE binId = :binId")
    suspend fun deleteSmartBin(binId: String)

    // --- Pickup Requests ---
    @Query("SELECT * FROM pickup_requests ORDER BY timestamp DESC")
    fun getAllPickupRequests(): Flow<List<PickupRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPickupRequest(request: PickupRequest)

    @Update
    suspend fun updatePickupRequest(request: PickupRequest)

    // --- Collection Schedules ---
    @Query("SELECT * FROM collection_schedules ORDER BY id ASC")
    fun getAllSchedules(): Flow<List<CollectionSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(schedules: List<CollectionSchedule>)

    @Update
    suspend fun updateSchedule(schedule: CollectionSchedule)

    // --- Rewards list ---
    @Query("SELECT * FROM rewards ORDER BY pointsCost ASC")
    fun getAllRewards(): Flow<List<Reward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<Reward>)

    @Update
    suspend fun updateReward(reward: Reward)

    // --- Segregation Guide ---
    @Query("SELECT * FROM segregation_guides ORDER BY itemName ASC")
    fun getAllGuides(): Flow<List<SegregationGuide>>

    @Query("SELECT * FROM segregation_guides WHERE itemName LIKE '%' || :query || '%' ORDER BY itemName ASC")
    fun searchGuides(query: String): Flow<List<SegregationGuide>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuides(guides: List<SegregationGuide>)

    // --- Leaderboard ---
    @Query("SELECT * FROM leaderboard_items ORDER BY rank ASC")
    fun getLeaderboard(): Flow<List<LeaderboardItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboard(items: List<LeaderboardItem>)

    // --- Complaints ---
    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaints(): Flow<List<Complaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint)

    @Update
    suspend fun updateComplaint(complaint: Complaint)

    // --- Impact Records ---
    @Query("SELECT * FROM impact_records ORDER BY monthYear DESC")
    fun getAllImpactRecords(): Flow<List<ImpactRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImpactRecords(records: List<ImpactRecord>)
}
