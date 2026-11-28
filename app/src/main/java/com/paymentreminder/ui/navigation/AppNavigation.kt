package com.paymentreminder.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.paymentreminder.ui.components.GlassBackground
import com.paymentreminder.ui.components.LocalNavBarInset
import com.paymentreminder.ui.components.glass
import com.paymentreminder.ui.screens.addpayment.AddPaymentScreen
import com.paymentreminder.ui.screens.dashboard.DashboardScreen
import com.paymentreminder.ui.screens.editpayment.EditPaymentScreen
import com.paymentreminder.ui.screens.payments.PaymentListScreen
import com.paymentreminder.ui.screens.settings.SettingsScreen
import com.paymentreminder.ui.theme.LocalAppColors
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Payments : Screen("payments")
    data object AddPayment : Screen("add_payment")
    data object Settings : Screen("settings")
    data object EditPayment : Screen("edit_payment/{paymentId}") {
        fun createRoute(paymentId: Long) = "edit_payment/$paymentId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BottomNavItem(Screen.Payments, "Payments", Icons.Filled.Receipt, Icons.Outlined.Receipt),
    BottomNavItem(Screen.Settings, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showNavBar = currentDestination?.route in bottomNavItems.map { it.screen.route }

    // Screen content is the blur source, so cards that scroll under the floating bar
    // show through it, blurred.
    val hazeState = rememberHazeState()
    val appColors = LocalAppColors.current
    val barStyle = remember(appColors) {
        HazeBlurStyle {
            blurRadius(24.dp)
            backgroundColor(appColors.backdropBottom)
            colorEffects(listOf(HazeColorEffect.tint(appColors.glassBar)))
            noiseFactor(0.08f)
        }
    }

    GlassBackground(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        ) {
            composable(Screen.Dashboard.route) {
                TabContent { DashboardScreen() }
            }

            composable(Screen.Payments.route) {
                TabContent {
                    PaymentListScreen(
                        onAddPayment = { navController.navigate(Screen.AddPayment.route) },
                        onEditPayment = { id -> navController.navigate(Screen.EditPayment.createRoute(id)) }
                    )
                }
            }

            composable(Screen.AddPayment.route) {
                AddPaymentScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditPayment.route,
                arguments = listOf(navArgument("paymentId") { type = NavType.LongType })
            ) {
                EditPaymentScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                TabContent { SettingsScreen() }
            }
        }

        AnimatedVisibility(
            visible = showNavBar,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(CircleShape)
                    .hazeBlur(HazeInput.Sources(hazeState), style = barStyle)
                    .glass(shape = CircleShape)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == item.screen.route
                    } == true
                    GlassNavItem(
                        item = item,
                        selected = selected,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    }
}

/** Tab screens leave room at the bottom for the floating navigation bar. */
@Composable
private fun TabContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNavBarInset provides 88.dp, content = content)
}

@Composable
private fun GlassNavItem(
    item: BottomNavItem,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val pillAlpha by animateFloatAsState(if (selected) 1f else 0f, label = "navPill")
    val contentColor by animateColorAsState(
        if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "navColor"
    )
    Column(
        modifier = modifier
            .clip(CircleShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true)
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(28.dp)
                .width(52.dp)
                .clip(CircleShape)
                .background(primary.copy(alpha = 0.16f * pillAlpha)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor
        )
    }
}
