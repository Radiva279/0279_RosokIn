package com.example.rosokin

import android.app.Application
import com.example.rosokin.data.local.TokenManager
import com.example.rosokin.data.remote.ApiService
import com.example.rosokin.data.remote.RetrofitClient
import com.example.rosokin.data.repository.AuthRepository
import com.example.rosokin.data.repository.CategoryRepository
import com.example.rosokin.data.repository.CollectionRepository
import com.example.rosokin.data.repository.PickupRepository
import com.example.rosokin.data.repository.ScheduleRepository
import kotlin.getValue

class AppContainer(application: Application) {
    val tokenManager: TokenManager = TokenManager(application)
    val apiService: ApiService = RetrofitClient.create(application, tokenManager)
    val authRepository: AuthRepository = AuthRepository(apiService, tokenManager)
    val categoryRepository: CategoryRepository = CategoryRepository(apiService)
    val scheduleRepository: ScheduleRepository = ScheduleRepository(apiService)
    val pickupRepository: PickupRepository = PickupRepository(apiService)

    val collectionRepository: CollectionRepository = CollectionRepository(apiService)
}

class RosokInApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}