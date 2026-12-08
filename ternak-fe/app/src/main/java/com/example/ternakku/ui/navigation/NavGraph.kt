package com.example.ternakku.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.detail.DetailScreen
import com.example.ternakku.ui.hewan.form.FormScreen
import com.example.ternakku.ui.hewan.list.ListScreen
import com.example.ternakku.ui.theme.Paper

object Routes {
    const val ARG_REGISTERED = "registered"
    const val ARG_ID = "id"

    const val LOGIN_ROUTE = "login?registered={$ARG_REGISTERED}"
    const val REGISTER_ROUTE = "register"
    const val HEWAN_LIST_ROUTE = "hewan"
    const val HEWAN_DETAIL_ROUTE = "hewan/{$ARG_ID}"
    const val HEWAN_FORM_ROUTE = "hewan/form?id={$ARG_ID}"

    fun login(registered: Boolean = false): String = "login?registered=$registered"

    fun hewanDetail(id: Int): String = "hewan/$id"

    fun hewanForm(id: Int = -1): String = "hewan/form?id=$id"
}

@Composable
fun TernakNavGraph(
    sessionManager: SessionManager,
) {
    val sessionState by sessionManager.state.collectAsStateWithLifecycle()

    if (sessionState is SessionState.Unknown) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Paper),
        )
        return
    }

    val navController = rememberNavController()
    val startDestination = remember {
        if (sessionState is SessionState.LoggedIn) {
            Routes.HEWAN_LIST_ROUTE
        } else {
            Routes.LOGIN_ROUTE
        }
    }

    LaunchedEffect(sessionState) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        when (sessionState) {
            is SessionState.LoggedOut -> {
                if (currentRoute != Routes.LOGIN_ROUTE && currentRoute != Routes.REGISTER_ROUTE) {
                    navController.navigate(Routes.login(registered = false)) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            is SessionState.LoggedIn -> {
                if (currentRoute == Routes.LOGIN_ROUTE || currentRoute == Routes.REGISTER_ROUTE) {
                    navController.navigate(Routes.HEWAN_LIST_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            SessionState.Unknown -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier
            .fillMaxSize()
            .background(Paper),
    ) {
        composable(
            route = Routes.LOGIN_ROUTE,
            arguments = listOf(
                navArgument(Routes.ARG_REGISTERED) {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) { backStackEntry ->
            val registered = backStackEntry.arguments?.getBoolean(Routes.ARG_REGISTERED) == true
            LoginScreen(
                onGoToRegister = {
                    navController.navigate(Routes.REGISTER_ROUTE)
                },
                notice = if (registered) "Akun dibuat" else null,
            )
        }

        composable(route = Routes.REGISTER_ROUTE) {
            RegisterScreen(
                onBackToLogin = {
                    navController.popBackStack()
                },
                onRegistered = {
                    navController.navigate(Routes.login(registered = true)) {
                        popUpTo(Routes.LOGIN_ROUTE) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = Routes.HEWAN_LIST_ROUTE) {
            ListScreen(
                onItemClick = { id -> navController.navigate(Routes.hewanDetail(id)) },
                onAddClick = { navController.navigate(Routes.hewanForm()) },
            )
        }

        // Daftarkan rute form sebelum rute detail agar "hewan/form" tidak bentrok dengan "hewan/{id}".
        composable(
            route = Routes.HEWAN_FORM_ROUTE,
            arguments = listOf(
                navArgument(Routes.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) {
            FormScreen(
                onBack = { navController.popBackStack() },
                onSavedCreate = { newId ->
                    navController.navigate(Routes.hewanDetail(newId)) {
                        popUpTo(Routes.HEWAN_FORM_ROUTE) { inclusive = true }
                    }
                },
                onSavedUpdate = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(Routes.ARG_ID) {
                    type = NavType.IntType
                },
            ),
        ) {
            DetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { hewanId -> navController.navigate(Routes.hewanForm(hewanId)) },
            )
        }
    }
}
