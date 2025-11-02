package com.example.repocompare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.repocompare.ui.screens.PhoneDetailScreen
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
                        composable("phone_list") {
                            PhoneListScreen(
                                viewModel = viewModel,
                                onPhoneClick = { selectedPhone ->
                                    navController.navigate("phone_detail/${selectedPhone.getIdAsString()}")
                                },
                                onCompareClick = { phone1, phone2 ->
                                    navController.navigate("compare_screen/${phone1.getIdAsString()}/${phone2.getIdAsString()}")
                                }
                            )
                        }
                        composable(
                            "phone_detail/{phoneId}",
                            arguments = listOf(navArgument("phoneId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val phoneId = backStackEntry.arguments?.getString("phoneId") ?: ""
                            val state = viewModel.uiState.value
                            val phone = if (state is PhoneUiState.Success) state.phones.find { it.getIdAsString() == phoneId } else null
                            phone?.let { PhoneDetailScreen(it) }
                        }
                        composable(
                            route = "compare_screen/{id1}/{id2}",
                            arguments = listOf(
                                navArgument("id1") { type = NavType.StringType },
                                navArgument("id2") { type = NavType.StringType },
                            )
                        ) { backStackEntry ->
                            val id1 = backStackEntry.arguments?.getString("id1") ?: ""
                            val id2 = backStackEntry.arguments?.getString("id2") ?: ""
                            val state = viewModel.uiState.value
                            val phone1 = if (state is PhoneUiState.Success) state.phones.find { it.getIdAsString() == id1 } else null
                            val phone2 = if (state is PhoneUiState.Success) state.phones.find { it.getIdAsString() == id2 } else null
                            if (id1.isNotEmpty() && id2.isNotEmpty()) {
                                CompareScreen(
                                    id1 = id1,
                                    id2 = id2,
                                    phone1 = phone1,
                                    phone2 = phone2,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
