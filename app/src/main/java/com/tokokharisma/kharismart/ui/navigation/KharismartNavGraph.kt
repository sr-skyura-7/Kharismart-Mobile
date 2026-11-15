package com.tokokharisma.kharismart.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tokokharisma.kharismart.domain.model.User
import com.tokokharisma.kharismart.ui.screens.home.MainPlaceholderScreen
import com.tokokharisma.kharismart.ui.screens.lock.LockScreen
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel

@Composable
fun KharismartNavGraph(
    lockViewModel: LockViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    var currentUser by remember { mutableStateOf<User?>(null) }

    NavHost(
        navController = navController,
        startDestination = Screen.Lock.route,
        modifier = modifier
    ) {
        composable(Screen.Lock.route) {
            LockScreen(
                viewModel = lockViewModel,
                onLoginSuccess = { user ->
                    currentUser = user
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Lock.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            currentUser?.let { user ->
                MainPlaceholderScreen(
                    user = user,
                    onLockApp = {
                        lockViewModel.clearAuthenticatedUser()
                        currentUser = null
                        navController.navigate(Screen.Lock.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
