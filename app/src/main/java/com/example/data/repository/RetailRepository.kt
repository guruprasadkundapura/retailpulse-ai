package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.api.GeminiClient
import com.example.data.local.*
import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class RetailRepository(private val db: AppDatabase) {

    private val productDao = db.productDao()
    private val restockTaskDao = db.restockTaskDao()
    private val auditLogDao = db.auditLogDao()
    private val notificationDao = db.notificationDao()

    // Exposed Flows for Reactive UI (as guided by Room Skill)
    val productsFlow: Flow<List<ProductInventory>> = productDao.getAllProducts()
    val tasksFlow: Flow<List<RestockTask>> = restockTaskDao.getAllTasks()
    val auditLogsFlow: Flow<List<AuditLog>> = auditLogDao.getAllLogs()
    val notificationsFlow: Flow<List<StoreNotification>> = notificationDao.getAllNotifications()

    /**
     * Populate realistic demo retail dataset on first deployment.
     */
    suspend fun populateDemoDataIfNeeded() = withContext(Dispatchers.IO) {
        val count = productsFlow.first().size
        if (count == 0) {
            Log.d("RetailRepository", "Database empty. Seeding retail intelligence datasets...")

            val defaultProducts = listOf(
                ProductInventory(
                    name = "Cyber Soda Lite 330ml",
                    category = "Beverages",
                    sku = "BEV-001",
                    stockLevel = 4,
                    maxCapacity = 50,
                    price = 1.89,
                    demandForecastingTrend = 1.18, // +18%
                    stockoutRiskProbability = 0.94, // 94% risk
                    location = "Aisle 3, Shelf A",
                    pricingMatch = true
                ),
                ProductInventory(
                    name = "Hyper Energy Drink",
                    category = "Beverages",
                    sku = "BEV-002",
                    stockLevel = 12,
                    maxCapacity = 40,
                    price = 2.99,
                    demandForecastingTrend = 1.25, // +25%
                    stockoutRiskProbability = 0.88, // 88%
                    location = "Aisle 3, Shelf B",
                    pricingMatch = true
                ),
                ProductInventory(
                    name = "Glastic Mineral Water 500ml",
                    category = "Beverages",
                    sku = "BEV-003",
                    stockLevel = 38,
                    maxCapacity = 60,
                    price = 1.49,
                    demandForecastingTrend = 1.05, // +5%
                    stockoutRiskProbability = 0.12, // 12%
                    location = "Aisle 3, Shelf C",
                    pricingMatch = false, // detected mismatch
                    detectedLabelPrice = 0.99
                ),
                ProductInventory(
                    name = "Organic Whole Milk 1L",
                    category = "Dairy",
                    sku = "DRY-001",
                    stockLevel = 2,
                    maxCapacity = 30,
                    price = 3.49,
                    demandForecastingTrend = 1.14, // +14%
                    stockoutRiskProbability = 0.96, // 96%
                    location = "Aisle 1, Shelf B",
                    pricingMatch = true
                ),
                ProductInventory(
                    name = "Premium Cheddar Slices 200g",
                    category = "Dairy",
                    sku = "DRY-002",
                    stockLevel = 18,
                    maxCapacity = 25,
                    price = 5.49,
                    demandForecastingTrend = 1.08, // +8%
                    stockoutRiskProbability = 0.35, // 35%
                    location = "Aisle 1, Shelf C",
                    pricingMatch = false, // detected mismatch
                    detectedLabelPrice = 4.99
                ),
                ProductInventory(
                    name = "Whole Grain Bread 500g",
                    category = "Produce",
                    sku = "PRD-001",
                    stockLevel = 3,
                    maxCapacity = 20,
                    price = 2.49,
                    demandForecastingTrend = 1.11, // +11%
                    stockoutRiskProbability = 0.89, // 89%
                    location = "Aisle 2, Shelf A",
                    pricingMatch = true
                ),
                ProductInventory(
                    name = "Pretzel Sticks Jumbo 300g",
                    category = "Snacks",
                    sku = "SNK-001",
                    stockLevel = 45,
                    maxCapacity = 50,
                    price = 2.29,
                    demandForecastingTrend = 0.95, // -5%
                    stockoutRiskProbability = 0.05, // 5%
                    location = "Aisle 4, Shelf A",
                    pricingMatch = true
                )
            )

            productDao.insertProducts(defaultProducts)

            // Seed Restock Tasks
            restockTaskDao.insertTask(
                RestockTask(
                    productId = 1,
                    productName = "Cyber Soda Lite 330ml",
                    quantityNeeded = 46,
                    priority = "CRITICAL",
                    status = "PENDING",
                    assignedStocker = "Stocker James",
                    location = "Aisle 3, Shelf A"
                )
            )
            restockTaskDao.insertTask(
                RestockTask(
                    productId = 4,
                    productName = "Organic Whole Milk 1L",
                    quantityNeeded = 28,
                    priority = "CRITICAL",
                    status = "IN_PROGRESS",
                    assignedStocker = "Stocker Sarah",
                    location = "Aisle 1, Shelf B"
                )
            )

            // Seed Notifications
            notificationDao.insertNotification(
                StoreNotification(
                    title = "Critical Stockout Forecast",
                    message = "Organic Whole Milk 1L is down to 2 units on shelf. Restocking required immediately.",
                    severity = "CRITICAL"
                )
            )
            notificationDao.insertNotification(
                StoreNotification(
                    title = "Label Price Discrepancy",
                    message = "Aisle 3 'Glastic Mineral Water' exhibits standard vs shelf mismatch of -${'$'}0.50.",
                    severity = "WARNING"
                )
            )

            // Seed Audit Logs
            auditLogDao.insertLog(
                AuditLog(
                    type = "SYSTEM",
                    action = "RetailPulse platform database initialized.",
                    operatorRole = "System Admin"
                )
            )
            auditLogDao.insertLog(
                AuditLog(
                    type = "AI_ENGINE",
                    action = "Predictive inventory sweeps computed: 3 Critical Risks detected.",
                    operatorRole = "AI Shelf Analyser"
                )
            )
        }
    }

    // --- Product Methods ---
    suspend fun updateProduct(product: ProductInventory) = withContext(Dispatchers.IO) {
        productDao.updateProduct(product)
    }

    suspend fun insertProduct(product: ProductInventory) = withContext(Dispatchers.IO) {
        productDao.insertProduct(product)
        logAudit("MANUAL_ACTION", "Added new inventory product: ${product.name}", "Store Manager")
    }

    // --- Task Methods ---
    suspend fun insertRestockTask(task: RestockTask) = withContext(Dispatchers.IO) {
        restockTaskDao.insertTask(task)
        logAudit("SYSTEM", "Created restock assignment for ${task.productName}", "System Dispatcher")
    }

    suspend fun updateRestockTask(task: RestockTask) = withContext(Dispatchers.IO) {
        restockTaskDao.updateTask(task)

        // If a task is completed, we replenish the stock of that product in the shop
        if (task.status == "COMPLETED") {
            val product = productDao.getProductById(task.productId)
            if (product != null) {
                val replenishedStock = product.stockLevel + task.quantityNeeded
                val updatedProduct = product.copy(
                    stockLevel = replenishedStock.coerceAtMost(product.maxCapacity),
                    stockoutRiskProbability = 0.05 // Reset stockout risk to safe 5%
                )
                productDao.updateProduct(updatedProduct)
                logAudit(
                    "MANUAL_ACTION",
                    "Resolved restock task #${task.id}. Replenished ${product.name} to ${updatedProduct.stockLevel} units.",
                    "Shelf Stocker"
                )
            }
        } else {
            logAudit("MANUAL_ACTION", "Restock task #${task.id} status modified to: ${task.status}", "Shelf Stocker")
        }
    }

    // --- Dynamic AI Vision shelf analyzer trigger ---
    suspend fun runShelfAnalysis(bitmap: Bitmap, section: String) = withContext(Dispatchers.IO) {
        logAudit("AI_ENGINE", "Initiated visual shelf analysis on $section section cameras...", "AI Shelf Analyser")

        val rawResponse = GeminiClient.analyzeShelfImage(bitmap, section)
        Log.d("RetailRepository", "Gemini vision raw payload: $rawResponse")

        try {
            // Locate JSON inside backticks if returned as markdown formatting
            var jsonString = rawResponse.trim()
            if (jsonString.startsWith("```json")) {
                jsonString = jsonString.substringAfter("```json").substringBeforeLast("```").trim()
            } else if (jsonString.startsWith("```")) {
                jsonString = jsonString.substringAfter("```").substringBeforeLast("```").trim()
            }

            val jsonObject = JSONObject(jsonString)
            val issuesArray = jsonObject.optJSONArray("issues")
            if (issuesArray != null && issuesArray.length() > 0) {
                for (i in 0 until issuesArray.length()) {
                    val issue = issuesArray.getJSONObject(i)
                    val type = issue.optString("type")
                    val item = issue.optString("item")

                    when (type) {
                        "stockout" -> {
                            val position = issue.optString("position")
                            val qty = issue.optInt("qtyNeeded", 20)
                            val loc = issue.optString("location", "Aisle 3, Shelf B")

                            // Find matching product or invent details to insert task
                            var prodId = 999
                            val currentProducts = productDao.getAllProducts().first()
                            val matchingProd = currentProducts.firstOrNull { it.name.contains(item, ignoreCase = true) }
                            if (matchingProd != null) {
                                prodId = matchingProd.id
                                // Mark product risk high
                                productDao.updateProduct(matchingProd.copy(stockoutRiskProbability = 0.99))
                            }

                            // Auto Dispatch restock task
                            restockTaskDao.insertTask(
                                RestockTask(
                                    productId = prodId,
                                    productName = item,
                                    quantityNeeded = qty,
                                    priority = "HIGH",
                                    status = "PENDING",
                                    assignedStocker = "Stocker James",
                                    location = loc
                                )
                            )

                            // Alert notification
                            notificationDao.insertNotification(
                                StoreNotification(
                                    title = "Vision: Stockout Detected",
                                    message = "$item is critically empty at $position! Auto-created restock task.",
                                    severity = "CRITICAL"
                                )
                            )
                        }
                        "pricing_mismatch" -> {
                            val priceLabel = issue.optDouble("currentPriceLabel", 0.99)
                            val priceSys = issue.optDouble("actualSystemPrice", 1.49)

                            val currentProducts = productDao.getAllProducts().first()
                            val matchingProd = currentProducts.firstOrNull { it.name.contains(item, ignoreCase = true) }
                            if (matchingProd != null) {
                                productDao.updateProduct(matchingProd.copy(
                                    pricingMatch = false,
                                    detectedLabelPrice = priceLabel,
                                    price = priceSys
                                ))
                            }

                            notificationDao.insertNotification(
                                StoreNotification(
                                    title = "Vision: Pricing Discrepancy",
                                    message = "Shelf price ($${priceLabel}) differs from system billing ($${priceSys}) for $item.",
                                    severity = "WARNING"
                                )
                            )
                        }
                        "misplaced" -> {
                            val pos = issue.optString("position")
                            notificationDao.insertNotification(
                                StoreNotification(
                                    title = "Vision: Misplaced Product",
                                    message = "Found $item misplaced on $pos section.",
                                    severity = "INFO"
                                )
                            )
                        }
                    }
                }
            }
            logAudit("AI_ENGINE", "Completed vision analysis on $section. Auto-repaired shelf records.", "AI Shelf Analyser")
            return@withContext "Success: Analyzed shelf scans on $section. Automated adjustments complete."
        } catch (e: Exception) {
            Log.e("RetailRepository", "Exception parsing Vision analysis JSON, treating as raw message: ", e)
            logAudit("AI_ENGINE", "Completed vision scanning. Manual oversight required.", "AI Shelf Analyser")
            return@withContext "Scan processed. AI output:\n$rawResponse"
        }
    }

    // --- Alert Notification Methods ---
    suspend fun triggerAlertNotification(title: String, message: String, severity: String) = withContext(Dispatchers.IO) {
        notificationDao.insertNotification(
            StoreNotification(
                title = title,
                message = message,
                severity = severity
            )
        )
    }

    suspend fun dismissAlert(id: Int) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(id)
    }

    // --- Audit Log Methods ---
    suspend fun logAudit(type: String, action: String, operatorRole: String) = withContext(Dispatchers.IO) {
        auditLogDao.insertLog(
            AuditLog(
                type = type,
                action = action,
                operatorRole = operatorRole
            )
        )
    }
}
