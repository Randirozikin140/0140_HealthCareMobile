package com.example.healthcaremobile

import android.app.Application
import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.healthcaremobile.data.AdminRepository
import com.example.healthcaremobile.data.AppointmentRepository
import com.example.healthcaremobile.data.AuthRepository
import com.example.healthcaremobile.data.CatalogRepository
import com.example.healthcaremobile.data.MedicalRecordRepository
import com.example.healthcaremobile.data.NetworkModule
import com.example.healthcaremobile.data.SessionStore
import com.example.healthcaremobile.data.UserRepository

class HealthCareApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

// Wiring manual (tanpa framework DI) agar alur ketergantungannya mudah ditelusuri.
class AppContainer(context: Context) {
    val session = SessionStore(context.applicationContext)
    private val network = NetworkModule(BuildConfig.API_BASE_URL, session)

    val auth = AuthRepository(network.authPublicApi, session)
    val users = UserRepository(network.userApi)
    val catalog = CatalogRepository(network.catalogApi)
    val appointments = AppointmentRepository(network.appointmentApi)
    val records = MedicalRecordRepository(network.medicalRecordApi)
    val admin = AdminRepository(network.adminApi)
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer belum disediakan. Pastikan MainActivity membungkus UI dengan CompositionLocalProvider.")
}
