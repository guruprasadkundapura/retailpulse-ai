package com.example.data.local

import androidx.room.*
import com.example.data.models.ProductInventory
import com.example.data.models.RestockTask
import com.example.data.models.AuditLog
import com.example.data.models.StoreNotification
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductInventory>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): ProductInventory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductInventory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductInventory>)

    @Update
    suspend fun updateProduct(product: ProductInventory)

    @Delete
    suspend fun deleteProduct(product: ProductInventory)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()
}

@Dao
interface RestockTaskDao {
    @Query("SELECT * FROM restock_tasks ORDER BY timestamp DESC")
    fun getAllTasks(): Flow<List<RestockTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: RestockTask)

    @Update
    suspend fun updateTask(task: RestockTask)

    @Delete
    suspend fun deleteTask(task: RestockTask)

    @Query("DELETE FROM restock_tasks")
    suspend fun deleteAllTasks()
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog)

    @Query("DELETE FROM audit_logs")
    suspend fun deleteAllLogs()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<StoreNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: StoreNotification)

    @Update
    suspend fun updateNotification(notification: StoreNotification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("DELETE FROM notifications")
    suspend fun deleteAllNotifications()
}
