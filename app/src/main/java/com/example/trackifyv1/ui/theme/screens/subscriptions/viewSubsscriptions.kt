package com.example.trackifyv1.ui.theme.screens.subscriptions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.trackifyv1.models.SubscriptionModel
import com.example.trackifyv1.models.SubscriptionViewModel
import com.example.trackifyv1.navigation.ROUTE_ADD_SUBSCRIPTION

private val Cyan400    = Color(0xFF00C2D1)
private val Navy900    = Color(0xFF060D1F)
private val Navy800    = Color(0xFF0B1630)
private val Electric   = Color(0xFF1A73E8)
private val CardDark   = Color(0xFF111827)
private val MutedBlue  = Color(0xFF6B7A99)
private val BorderBlue = Color(0xFF1E2F55)
private val categoryColors = listOf(
    Color(0xFF00C2D1), Color(0xFF1A73E8), Color(0xFF7C4DFF), Color(0xFF00E676),
    Color(0xFFFF6D00), Color(0xFFE91E63), Color(0xFF1DE9B6), Color(0xFFFFD600)
)

private fun categoryColor(category: String): Color {
    val index = subscriptionCategories.indexOf(category).takeIf { it >= 0 } ?: (category.hashCode() and 0x7FFFFFFF)
    return categoryColors[index % categoryColors.size]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewSubscriptionsScreen(navController: NavController) {
    val viewModel: SubscriptionViewModel = viewModel()
    val subscriptions by viewModel.subscriptions.collectAsState()

    Scaffold(
        modifier = Modifier.statusBarsPadding(),
        topBar = {
            TopAppBar(
                title = { Text("My Subscriptions", color = Cyan400, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Cyan400) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(ROUTE_ADD_SUBSCRIPTION) },
                containerColor = Electric, contentColor = Color.White) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Navy900, Navy800, Navy900)))
                .padding(padding)
        ) {
            if (subscriptions.isEmpty()) {
                Column(Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("📭", fontSize = 48.sp)
                    Text("No subscriptions yet", color = MutedBlue, fontFamily = FontFamily.Monospace, fontSize = 15.sp)
                    Text("Tap + to add your first one", color = BorderBlue, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(items = subscriptions, key = { it.id }) { sub ->
                        SubscriptionCard(
                            subscription = sub,
                            onDelete = { viewModel.deleteSubscription(sub.id) },
                            onUpdate = { updatedSub -> viewModel.updateSubscription(updatedSub) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionCard(subscription: SubscriptionModel, onDelete: () -> Unit, onUpdate: (SubscriptionModel) -> Unit) {
    val chipColor = categoryColor(subscription.category.ifBlank { "Other" })
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(subscription.subscriptionName.ifBlank { "Unnamed" }, color = Cyan400,
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    modifier = Modifier.weight(1f))
                Row {
                    IconButton(onClick = { showEditDialog = true }, Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, "Edit", tint = Cyan400, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showDeleteDialog = true }, Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (subscription.category.isNotBlank()) {
                Box(Modifier.clip(RoundedCornerShape(20.dp)).background(chipColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)) {
                    Text(subscription.category, color = chipColor, fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = BorderBlue.copy(alpha = 0.5f), thickness = 0.5.dp)
            DetailRow("Amount", "KES ${subscription.subscriptionAmount}")
            DetailRow("Start Date", subscription.subscriptionDate.ifBlank { "—" })
            DetailRow("Expiry", subscription.expiryDate.ifBlank { "—" })
            DetailRow("Reminder", subscription.reminderDate.ifBlank { "—" })
        }
    }

    if (showEditDialog) {
        var editName by remember { mutableStateOf(subscription.subscriptionName) }
        var editAmount by remember { mutableStateOf(subscription.subscriptionAmount) }
        var editCategory by remember { mutableStateOf(subscription.category) }
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Cyan400, unfocusedBorderColor = BorderBlue,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            cursorColor = Cyan400, focusedLabelColor = Cyan400, unfocusedLabelColor = MutedBlue)

        AlertDialog(onDismissRequest = { showEditDialog = false }, containerColor = CardDark, titleContentColor = Cyan400,
            title = { Text("Edit Subscription", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Name") },
                        singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editAmount, onValueChange = { editAmount = it }, label = { Text("Amount (KES)") },
                        singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editCategory, onValueChange = { editCategory = it }, label = { Text("Category") },
                        singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onUpdate(subscription.copy(subscriptionName = editName, subscriptionAmount = editAmount, category = editCategory)); showEditDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Electric), shape = RoundedCornerShape(8.dp)) {
                    Text("Save", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditDialog = false }, border = ButtonDefaults.outlinedButtonBorder,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Navy900, contentColor = Cyan400),
                    shape = RoundedCornerShape(8.dp)) {
                    Text("Cancel", fontFamily = FontFamily.Monospace)
                }
            })
    }

    if (showDeleteDialog) {
        AlertDialog(onDismissRequest = { showDeleteDialog = false }, containerColor = CardDark, titleContentColor = Cyan400,
            title = { Text("Delete Subscription?", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete \"${subscription.subscriptionName}\"?",
                color = MutedBlue, fontFamily = FontFamily.Monospace) },
            confirmButton = {
                Button(onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)), shape = RoundedCornerShape(8.dp)) {
                    Text("Delete", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }, border = ButtonDefaults.outlinedButtonBorder,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Navy900, contentColor = Cyan400),
                    shape = RoundedCornerShape(8.dp)) {
                    Text("Cancel", fontFamily = FontFamily.Monospace)
                }
            })
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MutedBlue, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        Text(value, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ViewSubscriptionsScreenPreview() {
    ViewSubscriptionsScreen(rememberNavController())
}
