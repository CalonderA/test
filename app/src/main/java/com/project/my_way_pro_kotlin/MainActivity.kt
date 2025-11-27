package com.project.my_way_pro_kotlin

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.project.my_way_pro_kotlin.ui.components.OfflineStatusBanner
import com.project.my_way_pro_kotlin.ui.navigation.Screen
import com.project.my_way_pro_kotlin.ui.screens.*
import com.project.my_way_pro_kotlin.ui.theme.MyWayProTheme
import com.project.my_way_pro_kotlin.ui.util.ConnectivityStatus
import com.project.my_way_pro_kotlin.ui.util.rememberConnectivityStatus
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLDecoder

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyWayProTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    val connectivityStatus = rememberConnectivityStatus()
                    val isOffline = connectivityStatus == ConnectivityStatus.Unavailable
                    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

                    Box(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                            modifier = Modifier.fillMaxSize(),
                            navController = navController,
                            startDestination = Screen.Auth.route,
                            enterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(200)
                                ) + fadeIn(animationSpec = tween(200))
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(200)
                                ) + fadeOut(animationSpec = tween(200))
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(200)
                                ) + fadeIn(animationSpec = tween(200))
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(200)
                                ) + fadeOut(animationSpec = tween(200))
                            }
                        ) {
                            composable(Screen.Auth.route) {
                                AuthScreen(
                                    onNavigateToMain = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Auth.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToOtp = { email, password ->
                                        navController.navigate(Screen.Otp.createRoute(email, password))
                                    }
                                )
                            }

                            composable(
                                route = "otp?email={email}&password={password}",
                                arguments = listOf(
                                    navArgument("email") { type = NavType.StringType },
                                    navArgument("password") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val email = backStackEntry.arguments?.getString("email") ?: ""
                                val password = backStackEntry.arguments?.getString("password") ?: ""

                                OtpScreen(
                                    email = URLDecoder.decode(email, "UTF-8"),
                                    password = URLDecoder.decode(password, "UTF-8"),
                                    onNavigateToMain = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Auth.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(Screen.Main.route) {
                                MainScreen(
                                    onNavigateToAuth = {
                                        navController.navigate(Screen.Auth.route) {
                                            popUpTo(Screen.Main.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToHabits = {
                                        navController.navigate(Screen.Habits.route)
                                    },
                                    onNavigateToProfessions = {
                                        navController.navigate(Screen.Professions.route)
                                    },
                                    onNavigateToEvents = {
                                        navController.navigate(Screen.Events.route)
                                    },
                                    onNavigateToProfile = {
                                        navController.navigate(Screen.Profile.route)
                                    },
                                    onNavigateToDiary = {
                                        navController.navigate(Screen.Diary.route)
                                    }
                                )
                            }

                            composable(Screen.Habits.route) {
                                HabitsScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToTasks = {
                                        navController.navigate(Screen.Professions.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHome = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Main.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToEvents = {
                                        navController.navigate(Screen.Events.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToDiary = {
                                        navController.navigate(Screen.Diary.route) { popUpTo(Screen.Main.route) }
                                    }
                                )
                            }

                            composable(Screen.Professions.route) {
                                ProfessionsScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToProfessionTasks = { professionId, professionName ->
                                        navController.navigate(
                                            Screen.ProfessionTasks.createRoute(professionId, professionName)
                                        )
                                    },
                                    onNavigateToHabits = {
                                        navController.navigate(Screen.Habits.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHome = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Main.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToEvents = {
                                        navController.navigate(Screen.Events.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToDiary = {
                                        navController.navigate(Screen.Diary.route) { popUpTo(Screen.Main.route) }
                                    }
                                )
                            }

                            composable(
                                route = Screen.ProfessionTasks.route,
                                arguments = listOf(
                                    navArgument("professionId") { type = NavType.StringType },
                                    navArgument("professionName") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val professionId = backStackEntry.arguments?.getString("professionId") ?: ""
                                val professionName = URLDecoder.decode(
                                    backStackEntry.arguments?.getString("professionName") ?: "",
                                    "UTF-8"
                                )
                                ProfessionTasksScreen(
                                    professionId = professionId,
                                    professionName = professionName,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(Screen.Events.route) {
                                EventsScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onOpenEventDetail = { event ->
                                        val payload = Gson().toJson(event)
                                        navController.navigate(
                                            Screen.EventDetail.createRoute(
                                                Uri.encode(payload)
                                            )
                                        )
                                    },
                                    onNavigateToTasks = {
                                        navController.navigate(Screen.Professions.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHabits = {
                                        navController.navigate(Screen.Habits.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHome = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Main.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToDiary = {
                                        navController.navigate(Screen.Diary.route) { popUpTo(Screen.Main.route) }
                                    }
                                )
                            }

                            composable(
                                route = Screen.EventDetail.route,
                                arguments = listOf(
                                    navArgument("payload") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val payload = backStackEntry.arguments?.getString("payload")
                                EventDetailScreen(
                                    encodedPayload = payload,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(Screen.Profile.route) {
                                ProfileScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToAuth = {
                                        navController.navigate(Screen.Auth.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Screen.Diary.route) {
                                DiaryScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    onNavigateToTasks = {
                                        navController.navigate(Screen.Professions.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHabits = {
                                        navController.navigate(Screen.Habits.route) { popUpTo(Screen.Main.route) }
                                    },
                                    onNavigateToHome = {
                                        navController.navigate(Screen.Main.route) {
                                            popUpTo(Screen.Main.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToEvents = {
                                        navController.navigate(Screen.Events.route) { popUpTo(Screen.Main.route) }
                                    }
                                )
                            }
                        }

                        OfflineStatusBanner(
                            visible = isOffline,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 16.dp)
                                .padding(top = statusBarPadding + 12.dp)
                        )
                    }
                }
            }
        }
    }
}
