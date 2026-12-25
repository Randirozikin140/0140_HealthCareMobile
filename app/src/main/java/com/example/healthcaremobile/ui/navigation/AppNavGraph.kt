package com.example.healthcaremobile.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.healthcaremobile.LocalAppContainer
import com.example.healthcaremobile.ui.auth.LoginScreen
import com.example.healthcaremobile.ui.auth.RegisterScreen
import com.example.healthcaremobile.ui.booking.BookingScreen
import com.example.healthcaremobile.ui.home.AdminHomeScreen
import com.example.healthcaremobile.ui.home.DoctorHomeScreen
import com.example.healthcaremobile.ui.home.PatientHomeScreen
import com.example.healthcaremobile.ui.record.RecordDetailScreen
import com.example.healthcaremobile.ui.record.RecordFormScreen
import com.example.healthcaremobile.ui.record.RecordsInboxScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME_PASIEN = "home/pasien"
    const val HOME_DOKTER = "home/dokter"
    const val HOME_ADMIN = "home/admin"
    const val BOOKING = "booking?doctorId={doctorId}"
    const val RECORDS = "records"
    const val RECORD_DETAIL = "record/{id}"
    const val RECORD_FORM = "record/form/{appointmentId}"

    fun booking(doctorId: Long? = null): String =
        if (doctorId != null && doctorId > 0L) "booking?doctorId=$doctorId" else "booking?doctorId=-1"
    fun recordDetail(id: Long) = "record/$id"
    fun recordForm(appointmentId: Long) = "record/form/$appointmentId"

    fun homeFor(role: String): String = when (role) {
        "Dokter" -> HOME_DOKTER
        "Admin" -> HOME_ADMIN
        else -> HOME_PASIEN
    }
}

@Composable
fun AppNavGraph() {
    val container = LocalAppContainer.current
    val navController = rememberNavController()
    val session by container.session.session.collectAsStateWithLifecycle()
    val target = session?.let { Routes.homeFor(it.user.role) } ?: Routes.LOGIN

    LaunchedEffect(target) {
        if (navController.currentDestination?.route != target) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        enterTransition = {
            fadeIn(tween(220)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(260),
            ) { it / 8 }
        },
        exitTransition = {
            fadeOut(tween(180)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(220),
            ) { it / 10 }
        },
        popEnterTransition = {
            fadeIn(tween(220)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(260),
            ) { it / 8 }
        },
        popExitTransition = {
            fadeOut(tween(180)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(220),
            ) { it / 10 }
        },
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(onRegister = { navController.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.HOME_PASIEN) {
            PatientHomeScreen(
                onBook = { doctorId -> navController.navigate(Routes.booking(doctorId)) },
                onOpenRecord = { id -> navController.navigate(Routes.recordDetail(id)) },
                onOpenRecordsList = { navController.navigate(Routes.RECORDS) },
            )
        }
        composable(Routes.HOME_DOKTER) {
            DoctorHomeScreen(
                onFillRecord = { appointmentId -> navController.navigate(Routes.recordForm(appointmentId)) },
                onOpenRecord = { id -> navController.navigate(Routes.recordDetail(id)) },
            )
        }
        composable(Routes.HOME_ADMIN) {
            AdminHomeScreen()
        }
        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("doctorId") { type = NavType.LongType; defaultValue = -1L }),
        ) { entry ->
            val rawId = entry.arguments?.getLong("doctorId") ?: -1L
            BookingScreen(
                initialDoctorId = rawId.takeIf { it > 0L },
                onDone = { navController.popBackStack() },
            )
        }
        composable(Routes.RECORDS) {
            RecordsInboxScreen(
                onOpenRecord = { id -> navController.navigate(Routes.recordDetail(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.RECORD_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            RecordDetailScreen(
                recordId = entry.arguments?.getLong("id") ?: 0L,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.RECORD_FORM,
            arguments = listOf(navArgument("appointmentId") { type = NavType.LongType }),
        ) { entry ->
            RecordFormScreen(
                appointmentId = entry.arguments?.getLong("appointmentId") ?: 0L,
                onSaved = { recordId ->
                    navController.navigate(Routes.recordDetail(recordId)) {
                        popUpTo(Routes.RECORD_FORM) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
