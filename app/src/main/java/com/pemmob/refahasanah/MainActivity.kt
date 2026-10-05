package com.pemmob.refahasanah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pemmob.refahasanah.ui.screen.BasicInfoScreen
import com.pemmob.refahasanah.ui.screen.HubungiKamiScreen
import com.pemmob.refahasanah.ui.screen.DaftarProductScreen
import com.pemmob.refahasanah.ui.theme.JualanTheme
import com.pemmob.refahasanah.ui.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            JualanTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    val navController = rememberNavController()

                    val productViewModel: ProductViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = "daftar_produk" // Ubah start destination ke daftar produk
                    ) {

                        composable(route = "daftar_produk") {
                            DaftarProductScreen(
                                navController = navController,
                                viewModel = productViewModel
                            )
                        }

                        composable(route = "basic_info") {
                            BasicInfoScreen(
                                onNavigateToContact = {
                                    navController.navigate("hubungi_kami")
                                }
                            )
                        }

                        composable(route = "hubungi_kami") { // Route disamakan dengan yang ada di DaftarProductScreen
                            HubungiKamiScreen(
                                navController = navController
                            )
                        }

                        composable(route = "detail/{productId}") { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("productId")?.toIntOrNull()
                            if (id != null) {
                                com.pemmob.refahasanah.ui.screen.DetailProductScreen(
                                    productId = id,
                                    navController = navController,
                                    viewModel = productViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}