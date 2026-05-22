package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "products")
data class ProductInventory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val sku: String,
    val stockLevel: Int,
    val maxCapacity: Int,
    val price: Double,
    val demandForecastingTrend: Double, // trend multiplier (e.g. +18%, or -5%)
    val stockoutRiskProbability: Double, // 0.0 to 1.0 (e.g. 0.95 = 95%)
    val location: String,
    val pricingMatch: Boolean = true,
    val detectedLabelPrice: Double = price
) : Serializable

@Entity(tableName = "restock_tasks")
data class RestockTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val quantityNeeded: Int,
    val priority: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val status: String,   // "PENDING", "IN_PROGRESS", "COMPLETED"
    val assignedStocker: String,
    val location: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "AI_ENGINE", "SYSTEM", "MANUAL_ACTION"
    val action: String,
    val timestamp: Long = System.currentTimeMillis(),
    val operatorRole: String // "Store Manager", "Shelf Stocker", "AI Shelf Analyser"
) : Serializable

@Entity(tableName = "notifications")
data class StoreNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val severity: String, // "CRITICAL", "WARNING", "INFO"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) : Serializable
