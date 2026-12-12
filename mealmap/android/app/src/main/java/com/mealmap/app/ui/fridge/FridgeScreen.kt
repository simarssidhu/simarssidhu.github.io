package com.mealmap.app.ui.fridge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mealmap.app.data.local.FridgeItemEntity
import com.mealmap.app.ui.theme.PureWhiteSurface
import com.mealmap.app.ui.theme.SagePrimary
import com.mealmap.app.ui.theme.SagePrimaryContainer
import com.mealmap.app.ui.theme.StoneBackground
import com.mealmap.app.ui.theme.StoneBorder
import com.mealmap.app.ui.theme.TextPrimary
import com.mealmap.app.ui.theme.TextSecondary

private val FRIDGE_CATEGORIES = listOf(
    "All", "Produce", "Dairy & Eggs", "Meat & Fish", "Pantry & Grains", "Condiments"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(viewModel: FridgeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showQuickAdd by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = StoneBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQuickAdd = true },
                containerColor = SagePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Add Item")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Fridge & Pantry",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                placeholder = { Text("Search ingredients...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FRIDGE_CATEGORIES) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SagePrimaryContainer,
                            selectedLabelColor = SagePrimary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "In stock only (${state.filteredItems.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Switch(
                    checked = state.stockedOnly,
                    onCheckedChange = viewModel::toggleStockedOnly,
                    colors = SwitchDefaults.colors(checkedTrackColor = SagePrimary)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.filteredItems, key = { it.ingredientId }) { item ->
                    FridgeItemCard(
                        item = item,
                        onDecrement = { viewModel.stepQuantity(item, -1) },
                        onIncrement = { viewModel.stepQuantity(item, +1) }
                    )
                }
            }
        }
    }

    if (showQuickAdd) {
        QuickAddFridgeSheet(
            onDismiss = { showQuickAdd = false },
            onAdd = { name, cat, unit, qty ->
                viewModel.quickAddItem(name, cat, unit, qty)
                showQuickAdd = false
            }
        )
    }
}

@Composable
private fun FridgeItemCard(
    item: FridgeItemEntity,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, StoneBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.ingredientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = TextSecondary)
            }

            Text(
                text = "${formatQty(item.quantity)} ${item.baseUnit}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (item.quantity > 0.0) SagePrimary else TextSecondary,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            IconButton(onClick = onIncrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Increase", tint = SagePrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddFridgeSheet(
    onDismiss: () -> Unit,
    onAdd: (name: String, category: String, baseUnit: String, quantity: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Produce") }
    var baseUnit by remember { mutableStateOf("g") }
    var qtyText by remember { mutableStateOf("200") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PureWhiteSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Quick Add to Fridge",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ingredient name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text("Unit", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("g", "ml", "each").forEach { unit ->
                    FilterChip(
                        selected = baseUnit == unit,
                        onClick = { baseUnit = unit },
                        label = { Text(unit) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FRIDGE_CATEGORIES.drop(1)) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it },
                label = { Text("Quantity ($baseUnit)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onAdd(name, category, baseUnit, qtyText.toDoubleOrNull() ?: 0.0)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Fridge")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun formatQty(q: Double): String =
    if (q == q.toLong().toDouble()) q.toLong().toString() else "%.1f".format(q)
