package com.mandarinlearn.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.mandarinlearn.app.ui.theme.MandarinLearnTheme
import com.mandarinlearn.app.ui.worddetail.WordDetailScreen
import com.mandarinlearn.app.ui.worddetail.WordDetailViewModel
import com.mandarinlearn.app.ui.wordlist.WordListScreen
import com.mandarinlearn.app.ui.wordlist.WordListViewModel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Gracefully continue whether granted or denied (AC-4.2) */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        val app = application as MandarinLearnApp

        setContent {
            MandarinLearnTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "wordlist"
                ) {
                    composable("wordlist") {
                        val listViewModel: WordListViewModel = viewModel(
                            factory = WordListViewModel.Factory(app.repository)
                        )
                        WordListScreen(
                            viewModel = listViewModel,
                            onWordClick = { wordId ->
                                navController.navigate("word/$wordId")
                            }
                        )
                    }

                    composable(
                        route = "word/{wordId}",
                        arguments = listOf(
                            navArgument("wordId") { type = NavType.StringType }
                        ),
                        deepLinks = listOf(
                            navDeepLink { uriPattern = "mandarinlearn://word/{wordId}" }
                        )
                    ) { backStackEntry ->
                        val wordId = backStackEntry.arguments?.getString("wordId").orEmpty()
                        val detailViewModel: WordDetailViewModel = viewModel(
                            key = "detail_$wordId",
                            factory = WordDetailViewModel.Factory(wordId, app.repository)
                        )
                        WordDetailScreen(
                            viewModel = detailViewModel,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate("wordlist") {
                                        popUpTo(0)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
