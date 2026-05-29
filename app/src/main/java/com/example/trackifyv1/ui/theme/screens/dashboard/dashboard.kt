package com.example.trackifyv1.ui.theme.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.trackifyv1.models.SubscriptionViewModel
import com.example.trackifyv1.navigation.ROUTE_ADD_SUBSCRIPTION
import com.example.trackifyv1.ui.theme.screens.profile.ProfileScreen
import com.example.trackifyv1.ui.theme.screens.subscriptions.ViewSubscriptionsScreen

// SubTrack brand palette — Perez
val Cyan400    = Color(0xFF00C2D1)
val Navy900    = Color(0xFF060D1F)
val Navy800    = Color(0xFF0B1630)
val Electric   = Color(0xFF1A73E8)
val CardDark   = Color(0xFF111827)
val MutedBlue  = Color(0xFF6B7A99)
val BorderBlue = Color(0xFF1E2F55)
val AppGradient = Brush.verticalGradient(listOf(Navy900, Navy800, Navy900))
val categoryColors = listOf(
    Color(0xFF00C2D1), Color(0xFF1A73E8), Color(0xFF7C4DFF), Color(0xFF00E676),
    Color(0xFFFF6D00), Color(0xFFE91E63), Color(0xFF1DE9B6), Color(0xFFFFD600)
)

private data class NavItem(val label: String, val icon: ImageVector)
private val navItems = listOf(
    NavItem("Home", Icons.Default.Dashboard),
    NavItem("Subs", Icons.Default.List),
    NavItem("Profile", Icons.Default.Person)
)

@Composable
fun DashboardScreen(navController: NavController) {
    var tab by remember { mutableStateOf(0) }

    Box(Modifier.fillMaxSize().background(AppGradient)) {
        Box(Modifier.fillMaxSize().padding(bottom = 90.dp)) {
            when (tab) {
                0 -> DashboardTab(navController) { tab = 1 }
                1 -> ViewSubscriptionsScreen(navController)
                2 -> ProfileScreen(navController)
            }
        }

        // Bottom nav bar
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .fillMaxWidth().height(62.dp)
                .shadow(12.dp, RoundedCornerShape(31.dp))
                .clip(RoundedCornerShape(31.dp))
                .background(Color(0xFF0C1526))
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                NavPill(navItems[0], tab == 0, Modifier.weight(1f)) { tab = 0 }
                Box(Modifier.weight(1f), Alignment.Center) {
                    NavPill(navItems[1], tab == 1, Modifier.fillMaxWidth()) { tab = 1 }
                }
                NavPill(navItems[2], tab == 2, Modifier.weight(1f)) { tab = 2 }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { navController.navigate(ROUTE_ADD_SUBSCRIPTION) },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 44.dp),
            containerColor = Electric, contentColor = Color.White,
            shape = RoundedCornerShape(14.dp),
            elevation = FloatingActionButtonDefaults.elevation(10.dp)
        ) {
            Icon(Icons.Default.Add, "Add Subscription", Modifier.size(20.dp))
        }
    }
}

@Composable
private fun NavPill(item: NavItem, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(20.dp))
        .background(if (selected) Cyan400.copy(alpha = 0.12f) else Color.Transparent), Alignment.Center) {
        IconButton(onClick, Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(item.icon, item.label, tint = if (selected) Cyan400 else MutedBlue,
                    modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(2.dp))
                Text(item.label, color = if (selected) Cyan400 else MutedBlue, fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun DashboardTab(navController: NavController, onViewSubscriptions: () -> Unit) {
    val vm: SubscriptionViewModel = viewModel()
    val subs by vm.subscriptions.collectAsState()
    val total   = subs.sumOf { it.subscriptionAmount.toDoubleOrNull() ?: 0.0 }
    val counts  = subs.groupBy { it.category.ifBlank { "Uncategorized" } }.mapValues { it.value.size }
    val amounts = subs.groupBy { it.category.ifBlank { "Uncategorized" } }
        .mapValues { e -> e.value.sumOf { it.subscriptionAmount.toDoubleOrNull() ?: 0.0 } }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(56.dp)
                    .background(Brush.linearGradient(listOf(Electric, Cyan400)), RoundedCornerShape(14.dp)),
                Alignment.Center
            ) {
                Text("PT", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace)
            }
            Column {
                Text("SubTrack", color = Cyan400, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace)
                Text("by Perez", color = MutedBlue, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard(Modifier.weight(1f), "Subscriptions", "${subs.size}", Cyan400)
            SummaryCard(Modifier.weight(1f), "Monthly Spend", "KES %.2f".format(total), Electric)
        }

        SectionCard("Spend by Category") {
            if (counts.isEmpty()) {
                Text("No subscriptions yet.\nTap + to add your first one.",
                    color = MutedBlue, fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    counts.entries.forEachIndexed { i, (cat, count) ->
                        CategoryBar(cat, count, amounts[cat] ?: 0.0,
                            if (total > 0) ((amounts[cat] ?: 0.0) / total).toFloat() else 0f,
                            categoryColors[i % categoryColors.size])
                    }
                }
            }
        }

        if (counts.isNotEmpty()) {
            SectionCard("Category Share") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    counts.entries.forEachIndexed { i, (cat, count) ->
                        val color = categoryColors[i % categoryColors.size]
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
                            Text(cat, color = Color.White, fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("$count sub${if (count != 1) "s" else ""}", color = color,
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        SectionCard("Quick Actions") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { navController.navigate(ROUTE_ADD_SUBSCRIPTION) },
                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Electric)) {
                    Text("+ Add", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onViewSubscriptions, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp), border = ButtonDefaults.outlinedButtonBorder,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Navy900, contentColor = Cyan400)) {
                    Text("View All", fontFamily = FontFamily.Monospace)
                }
            }
        }

        Text("© 2026 Perez · SubTrack", fontSize = 11.sp, color = BorderBlue,
            fontFamily = FontFamily.Monospace, modifier = Modifier.fillMaxWidth().wrapContentWidth())
    }
}

@Composable
fun SummaryCard(modifier: Modifier = Modifier, label: String, value: String, accent: Color) {
    Box(modifier.background(CardDark.copy(alpha = 0.9f), RoundedCornerShape(12.dp)).padding(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = MutedBlue, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(value, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(CardDark.copy(alpha = 0.9f), RoundedCornerShape(12.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, color = Cyan400, fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace, fontSize = 14.sp)
        content()
    }
}

@Composable
fun CategoryBar(category: String, count: Int, amount: Double, fraction: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(category, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            Text("KES %.2f  ($count)".format(amount), color = color,
                fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(BorderBlue)) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight()
                .clip(RoundedCornerShape(3.dp)).background(color))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(rememberNavController())
}
