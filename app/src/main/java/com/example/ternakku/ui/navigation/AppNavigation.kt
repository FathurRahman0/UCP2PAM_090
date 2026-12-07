package com.example.ternakku.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.components.TernakBottomBar
import com.example.ternakku.ui.components.TernakBrand
import com.example.ternakku.ui.components.TernakTab
import com.example.ternakku.ui.screen.auth.LoginScreen
import com.example.ternakku.ui.screen.auth.RegisterScreen
import com.example.ternakku.ui.screen.hewan.DetailHewanScreen
import com.example.ternakku.ui.screen.hewan.FormHewanScreen
import com.example.ternakku.ui.screen.hewan.HewanScreen
import com.example.ternakku.ui.screen.home.HomeScreen
import com.example.ternakku.ui.screen.profile.ProfileScreen
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.SurfaceCream
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanEvent
import com.example.ternakku.viewmodel.HewanViewModel
import kotlinx.coroutines.launch

object TernakRoute {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val HEWAN = "hewan"
    const val PROFILE = "profile"
    const val DETAIL_HEWAN = "hewan/detail/{id}"
    const val FORM_HEWAN = "hewan/form"
    const val EDIT_HEWAN = "hewan/form/{id}"

    fun detailHewan(id: Int) = "hewan/detail/$id"
    fun editHewan(id: Int) = "hewan/form/$id"
}

private fun routeToTab(route: String?): TernakTab? = when (route) {
    TernakRoute.HOME -> TernakTab.BERANDA
    TernakRoute.HEWAN -> TernakTab.HEWAN
    TernakRoute.PROFILE -> TernakTab.PROFIL
    else -> null
}

private fun tabToRoute(tab: TernakTab): String = when (tab) {
    TernakTab.BERANDA -> TernakRoute.HOME
    TernakTab.HEWAN -> TernakRoute.HEWAN
    TernakTab.PROFIL -> TernakRoute.PROFILE
}

private fun NavHostController.navigateToTab(tab: TernakTab) {
    navigate(tabToRoute(tab)) {
        popUpTo(TernakRoute.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavBackStackEntry.intArg(name: String): Int? = arguments?.getInt(name)

@Composable
fun TernakNavigation() {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Satu instance ViewModel dipakai bersama oleh semua halaman.
    val authViewModel: AuthViewModel = viewModel()
    val hewanViewModel: HewanViewModel = viewModel()

    val authState by authViewModel.uiState.collectAsState()

    // Halaman awal ditentukan SEKALI setelah pengecekan sesi selesai.
    // (Jika berubah-ubah, NavHost akan membangun ulang graph.)
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authState.isCheckingSession) {
        if (!authState.isCheckingSession && startDestination == null) {
            startDestination = if (authState.isLoggedIn) {
                TernakRoute.HOME
            } else {
                TernakRoute.LOGIN
            }
        }
    }

    // Reaksi terhadap perubahan status login:
    // - login / auto-login -> muat data hewan dari API
    // - logout / sesi hilang -> kosongkan data dan kembali ke Login
    LaunchedEffect(authState.isCheckingSession, authState.isLoggedIn, startDestination) {
        if (authState.isCheckingSession || startDestination == null) {
            return@LaunchedEffect
        }

        if (authState.isLoggedIn) {
            hewanViewModel.loadHewan()
        } else {
            hewanViewModel.reset()

            val route = navController.currentDestination?.route
            if (route != null && route != TernakRoute.LOGIN && route != TernakRoute.REGISTER) {
                navController.navigate(TernakRoute.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    // Event sekali pakai dari HewanViewModel: tutup form / detail + tampilkan snackbar.
    LaunchedEffect(Unit) {
        hewanViewModel.events.collect { event ->
            when (event) {
                is HewanEvent.Saved -> {
                    navController.popBackStack()
                    scope.launch { snackbarHostState.showSnackbar(event.message) }
                }

                is HewanEvent.Deleted -> {
                    // Hapus dari halaman detail -> kembali ke daftar.
                    // Hapus dari daftar -> tetap di daftar.
                    if (navController.currentDestination?.route == TernakRoute.DETAIL_HEWAN) {
                        navController.popBackStack()
                    }
                    scope.launch { snackbarHostState.showSnackbar(event.message) }
                }
            }
        }
    }

    // Selama sesi dicek, tampilkan splash singkat.
    val start = startDestination
    if (start == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream),
            contentAlignment = Alignment.Center
        ) {
            TernakBrand(logoSize = 64.dp, textSize = 28)
        }
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentTab = routeToTab(currentRoute)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = WarmCream,
        // Setiap layar mengatur sendiri status bar / safe area.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = PrimaryGreen,
                    contentColor = SurfaceCream
                )
            }
        },
        bottomBar = {
            // Hanya tampil di tiga halaman utama, tidak ikut scroll.
            if (currentTab != null) {
                TernakBottomBar(
                    selectedTab = currentTab,
                    onTabSelected = { tab ->
                        if (tab != currentTab) navController.navigateToTab(tab)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(TernakRoute.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        navController.navigate(TernakRoute.REGISTER)
                    },
                    onLoginSuccess = {
                        navController.navigate(TernakRoute.HOME) {
                            popUpTo(TernakRoute.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(TernakRoute.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(TernakRoute.HOME) {
                HomeScreen(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel,
                    onNavigateToHewan = {
                        navController.navigateToTab(TernakTab.HEWAN)
                    },
                    onNavigateToProfile = {
                        navController.navigateToTab(TernakTab.PROFIL)
                    }
                )
            }

            composable(TernakRoute.HEWAN) {
                HewanScreen(
                    viewModel = hewanViewModel,
                    onAddClick = {
                        navController.navigate(TernakRoute.FORM_HEWAN)
                    },
                    onDetailClick = { id ->
                        navController.navigate(TernakRoute.detailHewan(id))
                    },
                    onEditClick = { id ->
                        navController.navigate(TernakRoute.editHewan(id))
                    }
                )
            }

            composable(TernakRoute.PROFILE) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        // Navigasi ke Login dilakukan otomatis oleh LaunchedEffect
                        // di atas setelah status login benar-benar false.
                        authViewModel.logout()
                    }
                )
            }

            composable(
                route = TernakRoute.DETAIL_HEWAN,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.intArg("id") ?: return@composable

                DetailHewanScreen(
                    hewanId = id,
                    viewModel = hewanViewModel,
                    onBack = { navController.popBackStack() },
                    onEditClick = { hewanId ->
                        navController.navigate(TernakRoute.editHewan(hewanId))
                    }
                )
            }

            composable(TernakRoute.FORM_HEWAN) {
                FormHewanScreen(
                    viewModel = hewanViewModel,
                    hewanId = null,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = TernakRoute.EDIT_HEWAN,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.intArg("id") ?: return@composable

                FormHewanScreen(
                    viewModel = hewanViewModel,
                    hewanId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}