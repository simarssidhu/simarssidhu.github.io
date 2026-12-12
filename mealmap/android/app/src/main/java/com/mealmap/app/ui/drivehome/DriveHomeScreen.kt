package com.mealmap.app.ui.drivehome

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mealmap.app.data.remote.BasketLineItemDto
import com.mealmap.app.data.remote.StoreBasketSummaryDto
import com.mealmap.app.ui.theme.AmberDealContainer
import com.mealmap.app.ui.theme.AmberDealHighlight
import com.mealmap.app.ui.theme.PureWhiteSurface
import com.mealmap.app.ui.theme.SagePrimary
import com.mealmap.app.ui.theme.SagePrimaryContainer
import com.mealmap.app.ui.theme.StoneBackground
import com.mealmap.app.ui.theme.StoneBorder
import com.mealmap.app.ui.theme.TextPrimary
import com.mealmap.app.ui.theme.TextSecondary

@Composable
fun DriveHomeScreen(viewModel: DriveHomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showInstacartSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Drive Home Grocery Run",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(Modifier.height(8.dp))

        // Date scope filter
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateScopeFilter.entries.forEach { scope ->
                FilterChip(
                    selected = state.dateScope == scope,
                    onClick = { viewModel.setDateScope(scope) },
                    label = { Text(scope.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SagePrimaryContainer,
                        selectedLabelColor = SagePrimary
                    )
                )
            }
        }

        state.restockMessage?.let { msg ->
            Spacer(Modifier.height(6.dp))
            Text(text = msg, color = SagePrimary, fontWeight = FontWeight.SemiBold)
        }

        val opt = state.optimization
        if (opt == null || opt.pooledMealsCount == 0) {
            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, StoneBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No uncooked meals planned in this window. Add meals on the Schedule tab to optimize your grocery run.",
                    color = TextSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
            return
        }

        Text(
            text = "Pooled ${opt.pooledMealsCount} meals (${opt.leftoverMealsSkipped} leftovers skipped)",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Ranked Canadian store cards
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(opt.singleStoreRankings, key = { it.storeId }) { store ->
                val isSelected = !state.useTwoStoreSplit && state.selectedStoreId == store.storeId
                StoreRankCard(
                    store = store,
                    selected = isSelected,
                    onClick = { viewModel.selectSingleStore(store.storeId) }
                )
            }
        }

        // Smart 2-Store Split toggle card
        opt.twoStoreSplit?.let { split ->
            Spacer(Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (state.useTwoStoreSplit) SagePrimaryContainer else PureWhiteSurface
                ),
                border = BorderStroke(1.dp, if (split.recommended) SagePrimary else StoneBorder),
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
                            text = "Smart 2-Store Split (Save $${"%.2f".format(split.netSavingsCad)} CAD)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = split.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = state.useTwoStoreSplit,
                        onCheckedChange = viewModel::toggleTwoStoreSplit,
                        colors = SwitchDefaults.colors(checkedTrackColor = SagePrimary)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Interactive aisle checkoff list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(
                state.activeItems,
                key = { DriveHomeViewModel.itemKey(it) }
            ) { item ->
                val checked = DriveHomeViewModel.itemKey(item) in state.checkedItemKeys
                GroceryCheckoffRow(
                    item = item,
                    checked = checked,
                    onToggle = { viewModel.toggleItemChecked(item) }
                )
            }
        }

        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = viewModel::restockCheckedItems,
                enabled = state.checkedItemKeys.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                modifier = Modifier.weight(1f)
            ) {
                Text("Restock Fridge (${state.checkedItemKeys.size})")
            }

            OutlinedButton(
                onClick = { showInstacartSheet = true },
                border = BorderStroke(1.dp, SagePrimary),
                modifier = Modifier.weight(1f)
            ) {
                Text("Instacart Canada", color = SagePrimary)
            }
        }
    }

    if (showInstacartSheet) {
        InstacartPreviewSheet(
            stores = state.activeStores,
            onDismiss = { showInstacartSheet = false }
        )
    }
}

@Composable
private fun StoreRankCard(
    store: StoreBasketSummaryDto,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) SagePrimaryContainer else PureWhiteSurface
        ),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) SagePrimary else StoneBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = store.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "+${store.detourMins} min detour",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$${"%.2f".format(store.totalCad)} CAD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SagePrimary
            )
            if (store.flyerSavingsCad > 0.0) {
                Spacer(Modifier.height(4.dp))
                Badge(containerColor = AmberDealContainer, contentColor = AmberDealHighlight) {
                    Text(
                        text = "Flipp Save $${"%.2f".format(store.flyerSavingsCad)}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GroceryCheckoffRow(
    item: BasketLineItemDto,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, StoneBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = SagePrimary)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.packs}x ${item.productName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "${item.storeName} • Need ${item.missingQty.toInt()} ${item.baseUnit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${"%.2f".format(item.lineTotalCad)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (item.isFlyerDeal) {
                    Text(
                        text = "Flipp -$${"%.2f".format(item.flyerSavingsCad)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberDealHighlight
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstacartPreviewSheet(
    stores: List<StoreBasketSummaryDto>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PureWhiteSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Order via Instacart Canada",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            stores.forEach { store ->
                Text(
                    text = "${store.name} (${store.postalCode}) — $${"%.2f".format(store.totalCad)} CAD",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SagePrimary
                )
                store.items.forEach { item ->
                    Text(
                        text = "• ${item.packs}x ${item.productName} ($${"%.2f".format(item.lineTotalCad)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = StoneBorder)
                Spacer(Modifier.height(8.dp))
            }

            val firstChain = stores.firstOrNull()?.chainCode ?: "freshco"
            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.instacart.ca/store/$firstChain")
                    )
                    context.startActivity(intent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Instacart Canada")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
