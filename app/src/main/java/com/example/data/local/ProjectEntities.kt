package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class ToolType(val id: String) {
    TILE("tile"),
    PAINT("paint"),
    CONCRETE("concrete"),
    FLOORING("flooring"),
    AREA("area"),
    COST("cost"),
    BUILT_UP_AREA("built_up_area"),
    FLOOR_COUNT("floor_count"),
    BUILDING_MATERIALS("building_materials"),
    QUICK_ESTIMATE("quick_estimate"),
    DETAILED_ESTIMATE("detailed_estimate"),
    FOUNDATION("foundation"),
    CONCRETE_STRUCTURE("concrete_structure"),
    STEEL_STRUCTURE("steel_structure"),
    BRICK_BLOCK("brick_block"),
    PLASTER_CEMENT("plaster_cement"),
    PLASTERING_WHITEWASH("plastering_whitewash"),
    MORTAR_SAND("mortar_sand"),
    FACADE_STONE("facade_stone"),
    WATERPROOFING_ISOGAM("waterproofing_isogam"),
    PIPES_FITTINGS("pipes_fittings"),
    ELECTRICAL_WIRING("electrical_wiring"),
    DOORS_WINDOWS("doors_windows"),
    ROOF_CEILING("roof_ceiling"),
    STAIRS("stairs"),
    WALL_PARTITIONING("wall_partitioning"),
    LABOR_WAGE("labor_wage"),
    TRANSPORT_MACHINERY("transport_machinery"),
    MATERIAL_WASTE("material_waste"),
    PERMITS_OVERHEAD("permits_overhead"),
    CONTINGENCY_RISK("contingency_risk");

    companion object {
        fun fromId(id: String): ToolType = entries.firstOrNull { it.id == id } ?: TILE
    }
}

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_calculations",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val toolType: String,
    val title: String,
    val inputSummary: String,
    val resultSummary: String,
    val estimatedCost: Double = 0.0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ProjectWithCalculations(
    @Embedded val project: ProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId"
    )
    val calculations: List<SavedCalculationEntity>
) {
    val totalEstimatedCost: Double
        get() = calculations.sumOf { it.estimatedCost }

    val calculationCount: Int
        get() = calculations.size
}
