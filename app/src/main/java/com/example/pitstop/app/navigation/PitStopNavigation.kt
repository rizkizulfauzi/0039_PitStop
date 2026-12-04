package com.example.pitstop.app.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pitstop.core.ui.components.PitStopBottomBar
import com.example.pitstop.core.ui.components.bottomTabsForRole
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopTheme
import com.example.pitstop.data.local.Session
import com.example.pitstop.ui.screens.auth.LoginScreen
import com.example.pitstop.ui.screens.auth.RegisterScreen
import com.example.pitstop.ui.screens.auth.SplashScreen
import com.example.pitstop.ui.screens.customer.CustomerFormScreen
import com.example.pitstop.ui.screens.customer.CustomerScreen
import com.example.pitstop.ui.screens.dashboard.DashboardScreen
import com.example.pitstop.ui.screens.export.ExportScreen
import com.example.pitstop.ui.screens.profile.ProfileScreen
import com.example.pitstop.ui.screens.service.ServiceDetailScreen
import com.example.pitstop.ui.screens.service.ServiceFormScreen
import com.example.pitstop.ui.screens.service.ServiceScreen
import com.example.pitstop.ui.screens.sparepart.CategoryScreen
import com.example.pitstop.ui.screens.sparepart.SparepartFormScreen
import com.example.pitstop.ui.screens.sparepart.SparepartScreen
import com.example.pitstop.ui.screens.users.UserScreen
import com.example.pitstop.ui.screens.vehicle.VehicleDetailScreen
import com.example.pitstop.ui.screens.vehicle.VehicleFormScreen
import com.example.pitstop.ui.screens.vehicle.VehicleListScreen
import com.example.pitstop.ui.viewmodel.AuthViewModel
import com.example.pitstop.ui.viewmodel.SessionState
import kotlinx.coroutines.delay

private object Route {
    const val DASHBOARD = "dashboard"
    const val SERVICES = "services"
    const val SPAREPARTS = "spareparts"
    const val CUSTOMERS = "customers"
    const val USERS = "users"
    const val CATEGORIES = "categories"
    const val SERVICE_FORM = "serviceForm"
    const val SERVICE_DETAIL = "serviceDetail/{id}"
    const val SPAREPART_FORM = "sparepartForm?id={id}"
    const val CUSTOMER_FORM = "customerForm?id={id}"
    const val VEHICLES = "vehicles/{customerId}/{customerName}"
    const val VEHICLE_FORM = "vehicleForm/{customerId}?id={id}"
    const val VEHICLE_DETAIL = "vehicleDetail/{id}"
    const val EXPORT = "export"
    const val PROFILE = "profile"
}

@Composable
fun PitStopNavigation() {
    PitStopTheme {
        val authViewModel: AuthViewModel = containerViewModel { AuthViewModel(it.repository) }
        val sessionState by authViewModel.sessionState.collectAsState()
        var splashDone by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            if (!splashDone) {
                delay(1600)
                splashDone = true
            }
        }

        when {
            !splashDone -> SplashScreen(onContinue = { splashDone = true })
            sessionState is SessionState.Loading -> SplashScreen(onContinue = { splashDone = true })
            sessionState is SessionState.LoggedOut -> AuthFlow(authViewModel)
            else -> MainFlow((sessionState as SessionState.LoggedIn).session, authViewModel)
        }
    }
}

@Composable
private fun AuthFlow(authViewModel: AuthViewModel) {
    var screen by remember { mutableStateOf("login") }
    when (screen) {
        "register" -> RegisterScreen(
            viewModel = authViewModel,
            onBack = { screen = "login" },
            onRegistered = { screen = "login" }
        )
        "forgot" -> com.example.pitstop.ui.screens.auth.ForgotPasswordScreen(onBack = { screen = "login" })
        else -> LoginScreen(
            viewModel = authViewModel,
            onRegister = { screen = "register" },
            onForgot = { screen = "forgot" }
        )
    }
}

@Composable
private fun MainFlow(session: Session, authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val tabs = bottomTabsForRole(session.role)
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar && currentRoute != null) {
                PitStopBottomBar(session.role, currentRoute) { target ->
                    navController.navigate(target) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = tabs.first().route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Route.DASHBOARD) {
                DashboardScreen(
                    userName = session.name.ifBlank { session.role },
                    onNavigate = { navController.navigate(it) },
                    onOpenService = { navController.navigate("serviceDetail/$it") }
                )
            }
            composable(Route.SERVICES) {
                ServiceScreen(
                    onAdd = { navController.navigate(Route.SERVICE_FORM) },
                    onOpen = { navController.navigate("serviceDetail/$it") },
                    onExport = { navController.navigate(Route.EXPORT) }
                )
            }
            composable(Route.SPAREPARTS) {
                SparepartScreen(
                    role = session.role,
                    onAdd = { navController.navigate("sparepartForm") },
                    onEdit = { navController.navigate("sparepartForm?id=$it") },
                    onOpenCategories = { navController.navigate(Route.CATEGORIES) },
                    onProfile = { navController.navigate(Route.PROFILE) }
                )
            }
            composable(Route.CUSTOMERS) {
                CustomerScreen(
                    onAdd = { navController.navigate("customerForm") },
                    onEdit = { navController.navigate("customerForm?id=$it") },
                    onOpenVehicles = { id, name ->
                        navController.navigate("vehicles/$id/${Uri.encode(name)}")
                    }
                )
            }
            composable(Route.USERS) { UserScreen(currentUserEmail = session.email) }
            composable(Route.CATEGORIES) { CategoryScreen(session.role) { navController.popBackStack() } }

            composable(Route.SERVICE_FORM) {
                ServiceFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { id ->
                        navController.popBackStack()
                        navController.navigate("serviceDetail/$id")
                    }
                )
            }
            composable(
                route = Route.SERVICE_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                ServiceDetailScreen(
                    serviceId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onDeleted = { navController.popBackStack() }
                )
            }
            composable(
                route = Route.SPAREPART_FORM,
                arguments = listOf(navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                SparepartFormScreen(
                    sparePartId = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = Route.CUSTOMER_FORM,
                arguments = listOf(navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                CustomerFormScreen(
                    customerId = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = Route.VEHICLES,
                arguments = listOf(
                    navArgument("customerId") { type = NavType.StringType },
                    navArgument("customerName") { type = NavType.StringType }
                )
            ) { entry ->
                val customerId = entry.arguments?.getString("customerId").orEmpty()
                val customerName = Uri.decode(entry.arguments?.getString("customerName").orEmpty())
                VehicleListScreen(
                    customerId = customerId,
                    customerName = customerName,
                    onBack = { navController.popBackStack() },
                    onAdd = { navController.navigate("vehicleForm/$customerId") },
                    onEdit = { navController.navigate("vehicleForm/$customerId?id=$it") },
                    onOpen = { navController.navigate("vehicleDetail/$it") }
                )
            }
            composable(
                route = Route.VEHICLE_FORM,
                arguments = listOf(
                    navArgument("customerId") { type = NavType.StringType },
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                VehicleFormScreen(
                    customerId = entry.arguments?.getString("customerId").orEmpty(),
                    vehicleId = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = Route.VEHICLE_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                VehicleDetailScreen(
                    vehicleId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Route.EXPORT) { ExportScreen(onBack = { navController.popBackStack() }) }
            composable(Route.PROFILE) {
                ProfileScreen(
                    name = session.name,
                    email = session.email,
                    role = session.role,
                    onBack = { navController.popBackStack() },
                    onLogout = { authViewModel.logout { } }
                )
            }
        }
    }
}
