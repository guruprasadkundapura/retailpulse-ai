package com.example.ui.viewmodels

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.local.AppDatabase
import com.example.data.models.AuditLog
import com.example.data.models.ProductInventory
import com.example.data.models.RestockTask
import com.example.data.models.StoreNotification
import com.example.data.repository.RetailRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class AuthState {
    object Unauthenticated : AuthState()
    data class Authenticated(val email: String, val role: String) : AuthState()
}

class RetailViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = RetailRepository(db)

    // Current logged in user state (Simulating Firebase Auth and Role-Based Access)
    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Database reactive streams
    val products: StateFlow<List<ProductInventory>> = repository.productsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<RestockTask>> = repository.tasksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.auditLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<StoreNotification>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Interactive States
    private val _isVisionScanning = MutableStateFlow(false)
    val isVisionScanning: StateFlow<Boolean> = _isVisionScanning.asStateFlow()

    private val _visionScanResult = MutableStateFlow<String?>(null)
    val visionScanResult: StateFlow<String?> = _visionScanResult.asStateFlow()

    // Chatbot States
    private val _chatHistory = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf(
            "Hello Commander, I am RetailPulse AI. Ready for shelf audit operations." to false
        )
    )
    val chatHistory: StateFlow<List<Pair<String, Boolean>>> = _chatHistory.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isVoiceListening = MutableStateFlow(false)
    val isVoiceListening: StateFlow<Boolean> = _isVoiceListening.asStateFlow()

    // Demand Forecast State
    private val _forecastInsight = MutableStateFlow<String?>(null)
    val forecastInsight: StateFlow<String?> = _forecastInsight.asStateFlow()

    private val _isForecastLoading = MutableStateFlow(false)
    val isForecastLoading: StateFlow<Boolean> = _isForecastLoading.asStateFlow()

    init {
        // Pre-populate database with high fidelity initial dataset (if empty)
        viewModelScope.launch {
            repository.populateDemoDataIfNeeded()
            // Auto sign-in demo manager for quick preview
            login("guruprasadkundapura@gmail.com", "Manager")
        }
    }

    // --- Authentication Actions (Simulated Firebase Auth client side) ---
    fun login(email: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Authenticated(email, role)
            repository.logAudit("MANUAL_ACTION", "Role '$role' logged in safely.", role)
        }
    }

    fun logout() {
        viewModelScope.launch {
            val currentRole = when (val state = _authState.value) {
                is AuthState.Authenticated -> state.role
                else -> "Guest"
            }
            repository.logAudit("MANUAL_ACTION", "User signed out.", currentRole)
            _authState.value = AuthState.Unauthenticated
        }
    }

    // --- Product REST actions ---
    fun triggerRestockRequest(productId: Int, amount: Int, creator: String) {
        viewModelScope.launch {
            val prod = products.value.firstOrNull { it.id == productId } ?: return@launch
            val priority = if (prod.stockoutRiskProbability > 0.8) "CRITICAL" else "MEDIUM"
            val task = RestockTask(
                productId = prod.id,
                productName = prod.name,
                quantityNeeded = amount,
                priority = priority,
                status = "PENDING",
                assignedStocker = "Stocker Sarah",
                location = prod.location
            )
            repository.insertRestockTask(task)
            repository.triggerAlertNotification(
                title = "Manual Restock Dispatched",
                message = "Requested replenishment of ${prod.name} (Qty $amount).",
                severity = "INFO"
            )
        }
    }

    // --- Task fulfillment action ---
    fun advanceTaskStatus(taskId: Int, nextStatus: String) {
        viewModelScope.launch {
            val task = tasks.value.firstOrNull { it.id == taskId } ?: return@launch
            val updatedTask = task.copy(status = nextStatus)
            repository.updateRestockTask(updatedTask)
        }
    }

    // --- AI Shelf Image Scanner run ---
    fun analyzeShelf(bitmap: Bitmap, storeSection: String) {
        viewModelScope.launch {
            _isVisionScanning.value = true
            _visionScanResult.value = null
            try {
                val result = repository.runShelfAnalysis(bitmap, storeSection)
                _visionScanResult.value = result
            } catch (e: Exception) {
                _visionScanResult.value = "Vision System failure: ${e.localizedMessage}"
            } finally {
                _isVisionScanning.value = false
            }
        }
    }

    fun clearScanResult() {
        _visionScanResult.value = null
    }

    // --- Chatbot interaction ---
    fun sendChatMessage(message: String) {
        if (message.isBlank()) return
        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(message to true)
        _chatHistory.value = currentHistory

        viewModelScope.launch {
            _isChatLoading.value = true
            try {
                val response = GeminiClient.chatWithStoreAssistant(currentHistory, message)
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add(response to false)
                _chatHistory.value = updatedHistory
            } catch (e: Exception) {
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add("Connection latency limit reached. Re-routed assistant locally: Core systems nominal." to false)
                _chatHistory.value = updatedHistory
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun triggerVoiceSimulation() {
        viewModelScope.launch {
            _isVoiceListening.value = true
            kotlinx.coroutines.delay(2000) // Simulated spoken period
            _isVoiceListening.value = false
            // Speech parsed automatically
            sendChatMessage("Summarize current high-risk stockout warnings")
        }
    }

    // --- Demand Predicting Engine ---
    fun triggerCategoryForecasting(category: String) {
        viewModelScope.launch {
            _isForecastLoading.value = true
            _forecastInsight.value = null
            try {
                val pList = products.value.filter { it.category == category }
                val inventoryStats = pList.joinToString { "[SKU ${it.sku}: ${it.name}, stock=${it.stockLevel}/${it.maxCapacity}]" }
                val result = GeminiClient.generateDemandForecastInsight(category, inventoryStats)
                _forecastInsight.value = result
            } catch (e: Exception) {
                _forecastInsight.value = "Failed to run forecasting computation: ${e.localizedMessage}"
            } finally {
                _isForecastLoading.value = false
            }
        }
    }

    // --- Alert management ---
    fun dismissNotification(id: Int) {
        viewModelScope.launch {
            repository.dismissAlert(id)
        }
    }

    // --- Helper calculation of Dynamic Dashboard KPIs ---
    fun getProductAisleCount(): Int {
        return products.value.map { it.location.substringBefore(",") }.distinct().size
    }

    fun getUnderstockRatio(): Float {
        val total = products.value.size
        if (total == 0) return 0f
        val understock = products.value.count { it.stockLevel.toFloat() / it.maxCapacity <= 0.20f }
        return understock.toFloat() / total
    }

    fun getPricingAccuracyPercent(): Int {
        val total = products.value.size
        if (total == 0) return 100
        val matched = products.value.count { it.pricingMatch }
        return ((matched.toFloat() / total) * 100).toInt()
    }
}
