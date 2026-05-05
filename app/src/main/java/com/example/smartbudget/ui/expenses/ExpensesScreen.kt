package com.example.smartbudget.ui.expenses

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.ui.stats.StatsScreen
import com.example.smartbudget.ui.settings.SettingsScreen
import com.example.smartbudget.ui.settings.SettingsViewModel

// ── Palette ──────────────────────────────────────────────
private val Gold       = Color(0xFFF5A623)
private val Background = Color(0xFF0D0D0D)
private val CardBg     = Color(0x14FFFFFF)
private val CardBorder = Color(0x1FFFFFFF)
private val TextWhite  = Color.White
private val TextMuted  = Color(0xFF888888)
private val ErrorRed   = Color(0xFFFF5252)
private val GreenOk    = Color(0xFF4CAF50)

val CATEGORY_MAP = mapOf(
    1L  to Pair("🍔", "Alimentation"),
    2L  to Pair("🚌", "Transport"),
    3L  to Pair("🏠", "Logement"),
    4L  to Pair("💊", "Santé"),
    5L  to Pair("🎮", "Loisirs"),
    6L  to Pair("📚", "Études"),
    7L  to Pair("🛍️", "Shopping"),
    8L  to Pair("📱", "Abonnements"),
    9L  to Pair("✈️", "Voyage"),
    10L to Pair("🏋️", "Sport"),
    11L to Pair("🍽️", "Restaurant"),
    12L to Pair("📦", "Autre"),
)

@Composable
fun ExpensesScreen(
    viewModel: ExpensesViewModel,
    prenom: String,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit = {},
    settingsViewModel: SettingsViewModel
) {
    val state by viewModel.state

    ExpensesContent(
        state            = state,
        prenom           = prenom,
        onAddClick       = onAddClick,
        onPrevMonth      = { viewModel.setMonth(state.month - 1, state.year) },
        onNextMonth      = { viewModel.setMonth(state.month + 1, state.year) },
        onDeleteExpense  = { viewModel.deleteExpense(it) },
        onFilterCategory = { viewModel.setFilterCategory(it) },
        onSort           = { viewModel.setSort(it) },
        onEditExpense    = { onEditClick(it.id) },
        settingsViewModel = settingsViewModel
    )
}

@Composable
fun ExpensesContent(
    state: ExpensesState,
    prenom: String,
    onAddClick: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onFilterCategory: (Long?) -> Unit,
    onSort: (SortOption) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit = {},
    settingsViewModel: SettingsViewModel
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Dépenses", "Stats", "Paramètres")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111111))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedTab = index }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = when (index) {
                            0    -> Icons.Default.List
                            1    -> Icons.Default.BarChart
                            else -> Icons.Default.Settings
                        },
                        contentDescription = title,
                        tint = if (isSelected) Gold else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text       = title,
                        color      = if (isSelected) Gold else TextMuted,
                        fontSize   = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (isSelected) {
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(Gold)
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> DepensesTab(
                state            = state,
                prenom           = prenom,
                onAddClick       = onAddClick,
                onPrevMonth      = onPrevMonth,
                onNextMonth      = onNextMonth,
                onDeleteExpense  = onDeleteExpense,
                onFilterCategory = onFilterCategory,
                onSort           = onSort,
                onEditExpense    = onEditExpense
            )
            1 -> StatsScreen(
                state       = state,
                onPrevMonth = onPrevMonth,
                onNextMonth = onNextMonth
            )
            2 -> SettingsScreen(
                viewModel = settingsViewModel,
                state     = state
            )
        }
    }
}

@Composable
fun DepensesTab(
    state: ExpensesState,
    prenom: String,
    onAddClick: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onFilterCategory: (Long?) -> Unit,
    onSort: (SortOption) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit
) {
    var expandedCat  by remember { mutableStateOf(false) }
    var expandedSort by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))

            Text(
                "Bonjour $prenom 👋",
                color = TextWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
            Text(
                "Voici vos dépenses du mois",
                color = TextMuted, fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 20.dp)
            )

            // ── Navigation mois ───────────────────────────
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    Icons.Default.ChevronLeft, null,
                    tint = Gold,
                    modifier = Modifier.size(24.dp).clickable { onPrevMonth() }
                )
                Text(
                    "${getMonthName(state.month)} ${state.year}",
                    color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp
                )
                Icon(
                    Icons.Default.ChevronRight, null,
                    tint = Gold,
                    modifier = Modifier.size(24.dp).clickable { onNextMonth() }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Carte Total + Budget ──────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1A1200))
                    .border(1.dp, Color(0x33F5A623), RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        "Total du mois",
                        color = TextMuted, fontSize = 12.sp,
                        fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = String.format("%.2f %s", state.totalMonth, state.currency),
                        color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold
                    )

                    // ✅ Barre de progression budget (si budget défini)
                    if (state.budget > 0) {
                        Spacer(Modifier.height(12.dp))

                        val rawProgress = (state.totalMonth / state.budget).coerceIn(0.0, 1.0).toFloat()
                        val animatedProgress by animateFloatAsState(
                            targetValue = rawProgress,
                            animationSpec = tween(durationMillis = 600),
                            label = "budget_progress"
                        )
                        val isOver      = state.totalMonth > state.budget
                        val barColor    = if (isOver) ErrorRed else if (rawProgress > 0.8f) Color(0xFFFFB300) else GreenOk
                        val remaining   = state.budget - state.totalMonth
                        val pct         = (rawProgress * 100).toInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isOver) "⚠ Budget dépassé" else "Budget mensuel",
                                color = if (isOver) ErrorRed else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (isOver)
                                    "+${String.format("%.0f", -remaining)} ${state.currency}"
                                else
                                    "reste ${String.format("%.0f", remaining)} ${state.currency}",
                                color = if (isOver) ErrorRed else TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        // Rail
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0x22FFFFFF))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(barColor)
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0", color = TextMuted, fontSize = 10.sp)
                            Text(
                                "$pct% utilisé",
                                color = barColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                String.format("%.0f %s", state.budget, state.currency),
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Filtres ───────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                Box {
                    FilterChip(
                        label = state.filterCategoryId?.let {
                            CATEGORY_MAP[it]?.second ?: "Catégorie"
                        } ?: "Toutes",
                        icon     = Icons.Default.FilterList,
                        isActive = state.filterCategoryId != null,
                        onClick  = { expandedCat = true }
                    )
                    DropdownMenu(
                        expanded         = expandedCat,
                        onDismissRequest = { expandedCat = false },
                        modifier         = Modifier.background(Color(0xFF1A1400))
                    ) {
                        DropdownMenuItem(
                            text    = { Text("Toutes les catégories", color = TextWhite) },
                            onClick = { onFilterCategory(null); expandedCat = false }
                        )
                        CATEGORY_MAP.entries.forEach { (id, pair) ->
                            DropdownMenuItem(
                                text = {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(pair.first, fontSize = 16.sp)
                                        Text(pair.second, color = TextWhite)
                                    }
                                },
                                onClick = { onFilterCategory(id); expandedCat = false }
                            )
                        }
                    }
                }

                Box {
                    FilterChip(
                        label = when (state.sortOption) {
                            SortOption.DATE_DESC   -> "Date (récent)"
                            SortOption.DATE_ASC    -> "Date (ancien)"
                            SortOption.AMOUNT_DESC -> "Montant (max)"
                            SortOption.AMOUNT_ASC  -> "Montant (min)"
                        },
                        icon     = Icons.Default.Sort,
                        isActive = state.sortOption != SortOption.DATE_DESC,
                        onClick  = { expandedSort = true }
                    )
                    DropdownMenu(
                        expanded         = expandedSort,
                        onDismissRequest = { expandedSort = false },
                        modifier         = Modifier.background(Color(0xFF1A1400))
                    ) {
                        listOf(
                            SortOption.DATE_DESC   to "Date : récent en premier",
                            SortOption.DATE_ASC    to "Date : ancien en premier",
                            SortOption.AMOUNT_DESC to "Montant : élevé en premier",
                            SortOption.AMOUNT_ASC  to "Montant : faible en premier"
                        ).forEach { (opt, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        label,
                                        color = if (state.sortOption == opt) Gold else TextWhite
                                    )
                                },
                                onClick = { onSort(opt); expandedSort = false }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Liste dépenses ────────────────────────────
            if (state.filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💸", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Aucune dépense ce mois", color = TextMuted, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding      = PaddingValues(bottom = 88.dp)
                ) {
                    items(
                        items = state.filteredExpenses,
                        key   = { it.id }
                    ) { expense ->
                        ExpenseItem(
                            expense      = expense,
                            categoryName = CATEGORY_MAP[expense.categoryId]?.second ?: "Autre",
                            categoryIcon = CATEGORY_MAP[expense.categoryId]?.first  ?: "📦",
                            onDelete     = { onDeleteExpense(expense) },
                            onEdit       = { onEditExpense(expense) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick        = onAddClick,
            containerColor = Gold,
            modifier       = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Ajouter", tint = Color.Black)
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isActive) Color(0x33F5A623) else CardBg)
            .border(1.dp, if (isActive) Gold else CardBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = if (isActive) Gold else TextMuted, modifier = Modifier.size(14.dp))
            Text(label, color = if (isActive) Gold else TextWhite, fontSize = 13.sp)
            Icon(Icons.Default.KeyboardArrowDown, null,
                tint = if (isActive) Gold else TextMuted, modifier = Modifier.size(14.dp))
        }
    }
}

fun getMonthName(month: Int): String = listOf(
    "Janvier","Février","Mars","Avril","Mai","Juin",
    "Juillet","Août","Septembre","Octobre","Novembre","Décembre"
)[month - 1]