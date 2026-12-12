package com.mealmap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mealmap.app.ui.drivehome.DriveHomeScreen
import com.mealmap.app.ui.fridge.FridgeScreen
import com.mealmap.app.ui.recipes.RecipesScreen
import com.mealmap.app.ui.schedule.ScheduleScreen
import com.mealmap.app.ui.theme.MealMapTheme
import com.mealmap.app.ui.theme.PureWhiteSurface
import com.mealmap.app.ui.theme.SagePrimary
import com.mealmap.app.ui.theme.SagePrimaryContainer
import com.mealmap.app.ui.theme.StoneBackground
import com.mealmap.app.ui.theme.TextSecondary
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MealMapTheme {
                MealMapRootScaffold()
            }
        }
    }
}

private sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    data object Fridge : BottomTab("fridge", "Fridge", Icons.Outlined.Kitchen)
    data object Recipes : BottomTab("recipes", "Recipes", Icons.Outlined.RestaurantMenu)
    data object Schedule : BottomTab("schedule", "Schedule", Icons.Outlined.CalendarMonth)
    data object DriveHome : BottomTab("drive_home", "Drive Home", Icons.Outlined.ShoppingCart)
}

@Composable
private fun MealMapRootScaffold() {
    val navController = rememberNavController()
    val tabs = listOf(BottomTab.Fridge, BottomTab.Recipes, BottomTab.Schedule, BottomTab.DriveHome)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = StoneBackground,
        bottomBar = {
            NavigationBar(containerColor = PureWhiteSurface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SagePrimary,
                            selectedTextColor = SagePrimary,
                            indicatorColor = SagePrimaryContainer,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.Recipes.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(BottomTab.Fridge.route) { FridgeScreen() }
            composable(BottomTab.Recipes.route) { RecipesScreen() }
            composable(BottomTab.Schedule.route) { ScheduleScreen() }
            composable(BottomTab.DriveHome.route) { DriveHomeScreen() }
        }
    }
}
