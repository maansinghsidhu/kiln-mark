package com.northfield.kilnmark.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.kilnmark.domain.ExportableThriftFind
import com.northfield.kilnmark.domain.ItemCategory

@Entity(tableName = "thrift_finds")
data class ThriftFindEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val makerName: String,
    val origin: String,
    val yearStart: Int,
    val yearEnd: Int,
    val dateLetterOrCode: String,
    val purityOrBody: String,
    val purchasePrice: Double,
    val estimatedValue: Double,
    val platformFeePercent: Double,
    val shippingCost: Double,
    val notes: String,
    val photoUri: String?,
    val reproductionWarning: String,
    val updatedAtMillis: Long,
    val isSynced: Boolean = false,
) {
    fun toCategory(): ItemCategory {
        return ItemCategory.entries.firstOrNull { it.name == category } ?: ItemCategory.SILVER
    }

    fun toExportable(): ExportableThriftFind {
        return ExportableThriftFind(
            id = id,
            title = title,
            category = toCategory(),
            makerName = makerName,
            origin = origin,
            yearStart = yearStart,
            yearEnd = yearEnd,
            dateLetterOrCode = dateLetterOrCode,
            purityOrBody = purityOrBody,
            purchasePrice = purchasePrice,
            estimatedValue = estimatedValue,
            platformFeePercent = platformFeePercent,
            shippingCost = shippingCost,
            notes = notes,
            reproductionWarning = reproductionWarning,
            updatedAtMillis = updatedAtMillis,
        )
    }

    companion object {
        fun fromExportable(item: ExportableThriftFind, photoUri: String? = null): ThriftFindEntity {
            return ThriftFindEntity(
                id = item.id,
                title = item.title,
                category = item.category.name,
                makerName = item.makerName,
                origin = item.origin,
                yearStart = item.yearStart,
                yearEnd = item.yearEnd,
                dateLetterOrCode = item.dateLetterOrCode,
                purityOrBody = item.purityOrBody,
                purchasePrice = item.purchasePrice,
                estimatedValue = item.estimatedValue,
                platformFeePercent = item.platformFeePercent,
                shippingCost = item.shippingCost,
                notes = item.notes,
                photoUri = photoUri,
                reproductionWarning = item.reproductionWarning,
                updatedAtMillis = item.updatedAtMillis,
                isSynced = false,
            )
        }
    }
}

@Entity(tableName = "maker_bookmarks")
data class MakerBookmarkEntity(
    @PrimaryKey val id: String,
    val makerName: String,
    val category: String,
    val origin: String,
    val eraSummary: String,
    val watchMaxPrice: Double,
    val notes: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "estate_lots")
data class EstateLotEntity(
    @PrimaryKey val id: String,
    val lotName: String,
    val clientName: String,
    val itemCount: Int,
    val totalPurchaseCost: Double,
    val totalEstimatedValue: Double,
    val notes: String,
    val updatedAtMillis: Long,
)
