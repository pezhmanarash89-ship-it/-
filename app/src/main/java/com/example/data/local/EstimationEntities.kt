package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "price_profiles")
data class PriceProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val province: String = "تهران",
    val city: String = "تهران",
    val baseCostPerSqmToman: Double = 0.0,
    val isSampleProfile: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "price_items",
    foreignKeys = [
        ForeignKey(
            entity = PriceProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class PriceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val categoryId: String,
    val itemName: String,
    val unitId: String,
    val materialUnitPrice: Double = 0.0,
    val laborUnitPrice: Double = 0.0,
    val equipmentUnitPrice: Double = 0.0,
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "price_history",
    foreignKeys = [
        ForeignKey(
            entity = PriceProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val priceItemId: Long,
    val itemName: String,
    val previousMaterialPrice: Double,
    val newMaterialPrice: Double,
    val previousLaborPrice: Double,
    val newLaborPrice: Double,
    val changedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cost_estimates")
data class CostEstimateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val title: String,
    val mode: String, // "QUICK" or "DETAILED"
    val projectTypeId: String,
    val province: String,
    val city: String,
    val landArea: Double,
    val builtUpPerFloor: Double,
    val aboveGroundFloors: Int,
    val basementFloors: Int,
    val structuralSystemId: String,
    val qualityId: String,
    val conditionId: String,
    val startDateText: String,
    val totalBuiltArea: Double,
    val contingencyPercent: Double,
    val preventDuplicateLabor: Boolean = true,
    val priceProfileId: Long? = null,
    val priceProfileNameSnapshot: String = "",
    val priceProfileUpdatedAtSnapshot: Long? = null,
    val customBaseCostPerSqmToman: Double? = null,
    val isIllustrative: Boolean = true,
    val cachedTotalToman: Double = 0.0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "estimate_cost_items",
    foreignKeys = [
        ForeignKey(
            entity = CostEstimateEntity::class,
            parentColumns = ["id"],
            childColumns = ["estimateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["estimateId"])]
)
data class EstimateCostItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val estimateId: Long,
    val categoryId: String,
    val itemName: String,
    val quantity: Double,
    val unitId: String,
    val materialUnitPrice: Double,
    val laborUnitPrice: Double,
    val equipmentUnitPrice: Double,
    val additionalCost: Double,
    val wastePercent: Double = 0.0,
    val applyWaste: Boolean = false,
    val linkedToolType: String? = null,
    val notes: String = "",
    val supplierInfo: String = "",
    val targetCategoryForLaborId: String? = null,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "estimate_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = CostEstimateEntity::class,
            parentColumns = ["id"],
            childColumns = ["estimateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["estimateId"])]
)
data class EstimateSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val estimateId: Long,
    val snapshotTitle: String,
    val totalMaterialCost: Double,
    val totalLaborCost: Double,
    val totalEquipmentCost: Double,
    val totalAdditionalCost: Double,
    val adminAndIndirectCost: Double,
    val contingencyAmount: Double,
    val grandTotal: Double,
    val costPerSqm: Double?,
    val priceProfileName: String,
    val priceProfileUpdatedAtMillis: Long?,
    val isIllustrative: Boolean,
    val categoryBreakdownJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class PriceProfileWithItems(
    @Embedded val profile: PriceProfileEntity,
    @Relation(parentColumn = "id", entityColumn = "profileId")
    val items: List<PriceItemEntity>
)

data class CostEstimateFull(
    @Embedded val estimate: CostEstimateEntity,
    @Relation(parentColumn = "id", entityColumn = "estimateId")
    val items: List<EstimateCostItemEntity>,
    @Relation(parentColumn = "id", entityColumn = "estimateId")
    val snapshots: List<EstimateSnapshotEntity>
)
