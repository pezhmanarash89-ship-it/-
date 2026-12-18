package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EstimationDao {

    // Price Profiles
    @Transaction
    @Query("SELECT * FROM price_profiles ORDER BY updatedAtMillis DESC")
    fun observeAllPriceProfiles(): Flow<List<PriceProfileWithItems>>

    @Transaction
    @Query("SELECT * FROM price_profiles WHERE id = :profileId")
    fun observePriceProfile(profileId: Long): Flow<PriceProfileWithItems?>

    @Transaction
    @Query("SELECT * FROM price_profiles WHERE id = :profileId")
    suspend fun getPriceProfile(profileId: Long): PriceProfileWithItems?

    @Query("SELECT COUNT(*) FROM price_profiles")
    suspend fun getPriceProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceProfile(profile: PriceProfileEntity): Long

    @Update
    suspend fun updatePriceProfile(profile: PriceProfileEntity)

    @Query("DELETE FROM price_profiles WHERE id = :profileId")
    suspend fun deletePriceProfileById(profileId: Long)

    // Price Items
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceItem(item: PriceItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceItems(items: List<PriceItemEntity>)

    @Update
    suspend fun updatePriceItem(item: PriceItemEntity)

    @Query("DELETE FROM price_items WHERE id = :itemId")
    suspend fun deletePriceItemById(itemId: Long)

    @Query("SELECT * FROM price_items WHERE id = :itemId")
    suspend fun getPriceItemById(itemId: Long): PriceItemEntity?

    // Price History
    @Query("SELECT * FROM price_history WHERE profileId = :profileId ORDER BY changedAtMillis DESC")
    fun observePriceHistory(profileId: Long): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(history: PriceHistoryEntity)

    // Cost Estimates
    @Transaction
    @Query("SELECT * FROM cost_estimates ORDER BY updatedAtMillis DESC")
    fun observeAllEstimates(): Flow<List<CostEstimateFull>>

    @Transaction
    @Query("SELECT * FROM cost_estimates WHERE id = :estimateId")
    fun observeEstimate(estimateId: Long): Flow<CostEstimateFull?>

    @Transaction
    @Query("SELECT * FROM cost_estimates WHERE id = :estimateId")
    suspend fun getEstimate(estimateId: Long): CostEstimateFull?

    @Query("SELECT COUNT(*) FROM cost_estimates WHERE mode = 'DETAILED'")
    suspend fun getDetailedEstimateCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstimate(estimate: CostEstimateEntity): Long

    @Update
    suspend fun updateEstimate(estimate: CostEstimateEntity)

    @Query("DELETE FROM cost_estimates WHERE id = :estimateId")
    suspend fun deleteEstimateById(estimateId: Long)

    // Estimate Items
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstimateItem(item: EstimateCostItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstimateItems(items: List<EstimateCostItemEntity>)

    @Update
    suspend fun updateEstimateItem(item: EstimateCostItemEntity)

    @Query("DELETE FROM estimate_cost_items WHERE id = :itemId")
    suspend fun deleteEstimateItemById(itemId: Long)

    // Snapshots
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: EstimateSnapshotEntity): Long

    @Query("SELECT * FROM estimate_snapshots WHERE estimateId = :estimateId ORDER BY createdAtMillis DESC")
    fun observeSnapshots(estimateId: Long): Flow<List<EstimateSnapshotEntity>>
}
