package com.example.repocompare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.repocompare.ui.screens.PhoneListScreen
import com.example.repocompare.ui.screens.CompareScreen
import com.example.repocompare.viewmodel.PhoneViewModel
import com.example.repocompare.viewmodel.PhoneUiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    val viewModel: PhoneViewModel = viewModel()
                    NavHost(
                        navController = navController,
                        startDestination = "phone_list"
                    ) {
                        composable(
                            route = "phone_list?selectingSecond={selectingSecond}&firstPhoneId={firstPhoneId}",
                            arguments = listOf(
                                navArgument("selectingSecond") { type = NavType.BoolType; defaultValue = false },
                                navArgument("firstPhoneId") { type = NavType.StringType; defaultValue = "" }
                            )
                        ) { backStackEntry ->
                            val selectingSecond = backStackEntry.arguments?.getBoolean("selectingSecond") ?: false
                            val firstPhoneId = backStackEntry.arguments?.getString("firstPhoneId") ?: ""
                            PhoneListScreen(
                                viewModel = viewModel,
                                selectingSecond = selectingSecond,
                                firstPhoneId = firstPhoneId,
                                onPhoneClick = { selectedPhone ->
                                    if (selectingSecond && firstPhoneId.isNotEmpty()) {
                                        // Selecting second phone - navigate to compare with both
                                        navController.navigate("compare_screen/$firstPhoneId?id2=${selectedPhone.getIdAsString()}") {
                                            // Remove the current selecting_second screen from back stack
                                            popUpTo("phone_list") { inclusive = true }
                                        }
                                    } else {
                                        // Selecting first phone - navigate to compare screen with single phone
                                        navController.navigate("compare_screen/${selectedPhone.getIdAsString()}")
                                    }
                                    // Clear search query after selection
                                    viewModel.updateSearchQuery("")
                                },
                                onCompareClick = { phone1, phone2 ->
                                    viewModel.clearSelection()
                                    navController.navigate("compare_screen/${phone1.getIdAsString()}?id2=${phone2.getIdAsString()}")
                                    // Clear search query after selection
                                    viewModel.updateSearchQuery("")
                                }
                            )
                        }

                        composable(
                            route = "compare_screen/{id1}?id2={id2}",
                            arguments = listOf(
                                navArgument("id1") { type = NavType.StringType },
                                navArgument("id2") { type = NavType.StringType; defaultValue = "" },
                            )
                        ) { backStackEntry ->
                            val id1 = backStackEntry.arguments?.getString("id1") ?: ""
                            val id2 = backStackEntry.arguments?.getString("id2") ?: ""
                            val state = viewModel.uiState.collectAsState().value
                            val phone1 = if (state is PhoneUiState.Success) state.phones.find { it.getIdAsString() == id1 } else null
                            val phone2 = if (id2.isNotEmpty() && state is PhoneUiState.Success) state.phones.find { it.getIdAsString() == id2 } else null
                            if (id1.isNotEmpty()) {
                                CompareScreen(
                                    id1 = id1,
                                    id2 = id2.takeIf { it.isNotEmpty() },
                                    phone1 = phone1,
                                    phone2 = phone2,
                                    onBack = { navController.popBackStack() },
                                    onAddSecondPhone = {
                                        // Navigate back to phone list with selecting second flag
                                        navController.navigate("phone_list?selectingSecond=true&firstPhoneId=$id1")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
