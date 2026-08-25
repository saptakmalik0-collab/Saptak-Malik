package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceBorder

enum class ScreenNav(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Default.Home),
    TRY_ON("try_on", "Try-On", Icons.Default.Checkroom),
    THREE_D("three_d", "3D View", Icons.Default.RotateRight),
    STYLIST("stylist", "Stylist", Icons.Default.AutoAwesome),
    HISTORY("history", "History", Icons.Default.History),
    PREMIUM("premium", "Premium", Icons.Default.Diamond),
    PROFILE("profile", "Profile", Icons.Default.Person),
    ADMIN("admin", "Admin", Icons.Default.AdminPanelSettings),
    AUTH("auth", "Sign In", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrialAiTopBar(
    user: UserProfile,
    onNavigatePremium: () -> Unit,
    onNavigateAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Glowing Monogram Icon
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(NeonViolet, CyberCyan)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Checkroom,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TRIAL AI",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp
                )
            }
        },
        navigationIcon = {
            if (user.role == UserRole.ADMIN) {
                IconButton(
                    onClick = onNavigateAdmin,
                    modifier = Modifier.testTag("topbar_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Dashboard",
                        tint = LuxuryGold
                    )
                }
            }
        },
        actions = {
            // Credits / Premium Pill Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (user.isPremium) Color(0xFF2E1A5E) else ObsidianSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (user.isPremium) LuxuryGold else NeonViolet.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clickable { onNavigatePremium() }
                    .testTag("topbar_credits_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.isPremium) {
                        Text(
                            text = "✨ PREMIUM",
                            color = LuxuryGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Free: ${user.freeGenerationsRemaining}/5",
                            color = if (user.freeGenerationsRemaining > 0) CyberCyan else ElectricPink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = ObsidianBg
        ),
        modifier = modifier
    )
}

@Composable
fun TrialAiBottomNavigationBar(
    currentRoute: String,
    onNavigate: (ScreenNav) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        ScreenNav.HOME,
        ScreenNav.TRY_ON,
        ScreenNav.THREE_D,
        ScreenNav.STYLIST,
        ScreenNav.HISTORY,
        ScreenNav.PREMIUM,
        ScreenNav.PROFILE
    )

    NavigationBar(
        containerColor = ObsidianSurface,
        tonalElevation = 8.dp,
        modifier = modifier
            .navigationBarsPadding()
            .testTag("trial_ai_bottom_nav")
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (item == ScreenNav.PREMIUM) LuxuryGold else CyberCyan,
                    selectedTextColor = if (item == ScreenNav.PREMIUM) LuxuryGold else CyberCyan,
                    indicatorColor = if (item == ScreenNav.PREMIUM) Color(0xFF78350F) else NeonViolet.copy(alpha = 0.35f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_${item.route}")
            )
        }
    }
}
