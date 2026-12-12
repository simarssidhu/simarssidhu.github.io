package com.mealmap.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mealmap.app.data.local.ScheduleBlockEntity
import com.mealmap.app.ui.theme.AmberDealContainer
import com.mealmap.app.ui.theme.AmberDealHighlight
import com.mealmap.app.ui.theme.ErrorRed
import com.mealmap.app.ui.theme.PureWhiteSurface
import com.mealmap.app.ui.theme.SagePrimary
import com.mealmap.app.ui.theme.SagePrimaryContainer
import com.mealmap.app.ui.theme.StoneBackground
import com.mealmap.app.ui.theme.StoneBorder
import com.mealmap.app.ui.theme.TextPrimary
import com.mealmap.app.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val START_HOUR = 7
private const val END_HOUR = 22
private val HOUR_HEIGHT_DP = 56.dp

@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE MMM d") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground)
    ) {
        // Real-date header with < Today > navigation + 1D / 3D / 7D switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.shiftDays(-state.span.days.toLong()) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                }
                TextButton(onClick = viewModel::jumpToToday) {
                    Text(
                        text = state.anchorDate.format(dateFmt),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                IconButton(onClick = { viewModel.shiftDays(state.span.days.toLong()) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CalendarSpan.entries.forEach { sp ->
                    FilterChip(
                        selected = state.span == sp,
                        onClick = { viewModel.setSpan(sp) },
                        label = { Text(sp.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SagePrimaryContainer,
                            selectedLabelColor = SagePrimary
                        )
                    )
                }
            }
        }

        // My Cookbook Tray (tap-to-place)
        Column(modifier = Modifier.padding(bottom = 8.dp)) {
            Text(
                text = state.armedRecipeForPlacement?.let {
                    "Tap any time slot to place: ${it.title}"
                } ?: "My Cookbook (tap a dish, then tap a slot)",
                style = MaterialTheme.typography.labelMedium,
                color = if (state.armedRecipeForPlacement != null) SagePrimary else TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.cookbook, key = { it.id }) { recipe ->
                    val armed = state.armedRecipeForPlacement?.id == recipe.id
                    FilterChip(
                        selected = armed,
                        onClick = { viewModel.armRecipeForPlacement(recipe) },
                        label = {
                            Text(
                                text = "${recipe.title} (${recipe.totalMins}m)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SagePrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        HorizontalDivider(color = StoneBorder)

        // Day column headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhiteSurface)
                .padding(start = 52.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
        ) {
            state.visibleDates.forEach { date ->
                Text(
                    text = date.format(dateFmt),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Medium,
                    color = if (date == LocalDate.now()) SagePrimary else TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        HorizontalDivider(color = StoneBorder)

        // Teams-style 7 AM - 10 PM scrollable grid
        Row(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(end = 8.dp)
        ) {
            // Hour gutter
            Column(modifier = Modifier.width(52.dp)) {
                (START_HOUR..END_HOUR).forEach { hour ->
                    Box(
                        modifier = Modifier
                            .height(HOUR_HEIGHT_DP)
                            .padding(end = 6.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        val label = when {
                            hour == 12 -> "12 PM"
                            hour > 12 -> "${hour - 12} PM"
                            else -> "$hour AM"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Day columns
            state.visibleDates.forEach { date ->
                val dayBlocks = state.blocks.filter { it.scheduledDate == date.toString() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(HOUR_HEIGHT_DP * (END_HOUR - START_HOUR + 1))
                        .border(0.5.dp, StoneBorder)
                ) {
                    Column {
                        (START_HOUR..END_HOUR).forEach { hour ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(HOUR_HEIGHT_DP)
                                    .border(0.5.dp, StoneBorder.copy(alpha = 0.5f))
                                    .clickable {
                                        state.armedRecipeForPlacement?.let { armed ->
                                            viewModel.placeRecipeAtSlot(armed, date, hour.toDouble())
                                        }
                                    }
                            )
                        }
                    }

                    dayBlocks.forEach { block ->
                        val offsetHours = (block.startHour - START_HOUR).coerceAtLeast(0.0)
                        val blockHeight = if (block.isLeftover || block.durationMins == 0) {
                            34.dp
                        } else {
                            (HOUR_HEIGHT_DP * (block.durationMins / 60f)).coerceAtLeast(36.dp)
                        }
                        val bgColor = when {
                            block.isCooked -> StoneBorder
                            block.isLeftover -> AmberDealContainer
                            else -> SagePrimaryContainer
                        }
                        val accentColor = when {
                            block.isCooked -> TextSecondary
                            block.isLeftover -> AmberDealHighlight
                            else -> SagePrimary
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            border = BorderStroke(1.dp, accentColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp)
                                .offset(y = HOUR_HEIGHT_DP * offsetHours.toFloat())
                                .height(blockHeight)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.selectBlock(block) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                                Text(
                                    text = (if (block.isLeftover) "Leftovers: " else "") + block.recipeTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                block.mealTag?.let { tag ->
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    state.selectedBlock?.let { block ->
        ScheduleBlockActionSheet(
            block = block,
            onDismiss = { viewModel.selectBlock(null) },
            onMarkCooked = { viewModel.markCooked(block) },
            onLeftoversNextDay = { viewModel.duplicateAsLeftoversNextDay(block) },
            onUpdateTimeAndTag = { hr, tag -> viewModel.updateBlockTimeAndTag(block, hr, tag) },
            onDelete = { viewModel.deleteBlock(block) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleBlockActionSheet(
    block: ScheduleBlockEntity,
    onDismiss: () -> Unit,
    onMarkCooked: () -> Unit,
    onLeftoversNextDay: () -> Unit,
    onUpdateTimeAndTag: (Double, String?) -> Unit,
    onDelete: () -> Unit
) {
    var selectedHour by remember { mutableDoubleStateOf(block.startHour) }
    var selectedTag by remember { mutableStateOf(block.mealTag) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PureWhiteSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = block.recipeTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "${block.scheduledDate} • ${block.durationMins} mins" +
                    if (block.isLeftover) " • Leftover" else "",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onMarkCooked,
                    enabled = !block.isCooked,
                    colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (block.isCooked) "Cooked" else "Mark Cooked")
                }

                OutlinedButton(
                    onClick = onLeftoversNextDay,
                    border = BorderStroke(1.dp, AmberDealHighlight),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Leftovers Next Day", color = AmberDealHighlight)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Meal Tag", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Breakfast", "Lunch", "Dinner", "Snack", null).forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag ?: "None") }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Start Hour", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((START_HOUR..END_HOUR).toList()) { hr ->
                    FilterChip(
                        selected = selectedHour.toInt() == hr,
                        onClick = { selectedHour = hr.toDouble() },
                        label = { Text("${hr}:00") }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed)
                    Spacer(Modifier.width(4.dp))
                    Text("Delete", color = ErrorRed)
                }
                Button(
                    onClick = { onUpdateTimeAndTag(selectedHour, selectedTag) },
                    colors = ButtonDefaults.buttonColors(containerColor = SagePrimary)
                ) {
                    Text("Save Changes")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
