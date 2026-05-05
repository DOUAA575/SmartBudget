package com.example.smartbudget.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.ui.expenses.ExpensesState
import com.example.smartbudget.ui.expenses.getMonthName

private val Gold        = Color(0xFFF5A623)
private val GoldSoft    = Color(0x33F5A623)
private val Background  = Color(0xFF0D0D0D)
private val CardBg      = Color(0x14FFFFFF)
private val CardBorder  = Color(0x1FFFFFFF)
private val GoldBorder  = Color(0x33F5A623)
private val CardDark    = Color(0xFF1A1200)
private val TextWhite   = Color.White
private val TextMuted   = Color(0xFF888888)
private val GreenUp     = Color(0xFF4CAF50)
private val RedDown     = Color(0xFFFF5252)

private val CAT_MAP = mapOf(
    1L  to Pair("\uD83C\uDF54", "Alimentation"),
    2L  to Pair("\uD83D\uDE8C", "Transport"),
    3L  to Pair("\uD83C\uDFE0", "Logement"),
    4L  to Pair("\uD83D\uDC8A", "Santé"),
    5L  to Pair("\uD83C\uDFAE", "Loisirs"),
    6L  to Pair("\uD83D\uDCDA", "Études"),
    7L  to Pair("\uD83D\uDED1", "Shopping"),
    8L  to Pair("\uD83D\uDCF1", "Abonnements"),
    9L  to Pair("\u2708\uFE0F", "Voyage"),
    10L to Pair("\uD83C\uDFCB\uFE0F", "Sport"),
    11L to Pair("\uD83C\uDF7D\uFE0F", "Restaurant"),
    12L to Pair("\uD83D\uDCE6", "Autre"),
)

@Composable
fun StatsScreen(
    state: ExpensesState,
    onPrevMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {}
) {
    val total      = state.totalMonth
    val prevTotal  = state.totalPrevMonth
    // ✅ Devise active depuis state
    val cur        = state.currency

    data class CatStat(
        val id: Long, val icon: String, val name: String,
        val amount: Double, val percent: Float
    )

    val grouped = state.allExpenses
        .groupBy { it.categoryId }
        .map { (catId, items) ->
            val sum = items.sumOf { it.amount }
            val pct = if (total > 0) (sum / total * 100).toFloat() else 0f
            CatStat(
                id      = catId,
                icon    = CAT_MAP[catId]?.first  ?: "\uD83D\uDCE6",
                name    = CAT_MAP[catId]?.second ?: "Autre",
                amount  = sum,
                percent = pct
            )
        }
        .sortedByDescending { it.amount }

    val diffPct = if (prevTotal > 0) ((total - prevTotal) / prevTotal * 100) else null

    val prevMonthNum  = if (state.month == 1) 12 else state.month - 1
    val prevMonthYear = if (state.month == 1) state.year - 1 else state.year

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text          = "\uD83D\uDCCA Statistiques",
            color         = TextWhite,
            fontSize      = 22.sp,
            fontWeight    = FontWeight.Bold,
            letterSpacing = (-0.3).sp
        )

        // ── Navigation mois ───────────────────────────────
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
            Icon(Icons.Default.ChevronLeft, null, tint = Gold,
                modifier = Modifier.size(26.dp).clickable { onPrevMonth() })
            Text("${getMonthName(state.month)} ${state.year}",
                color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Icon(Icons.Default.ChevronRight, null, tint = Gold,
                modifier = Modifier.size(26.dp).clickable { onNextMonth() })
        }

        // ── Carte Total ───────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark)
                .border(1.dp, GoldBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier              = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Total du mois", color = TextMuted, fontSize = 12.sp,
                        fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(4.dp))
                    // ✅ Devise dynamique
                    Text(
                        text       = String.format("%.2f %s", total, cur),
                        color      = Gold,
                        fontSize   = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GoldSoft)
                        .border(1.dp, GoldBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\uD83D\uDCB0", fontSize = 24.sp)
                }
            }
        }

        // ── Répartition / Top / Comparaison ──────────────
        if (grouped.isEmpty()) {
            EmptyCard("Aucune dépense ce mois")
        } else {
            // Répartition par catégorie
            StatCard(title = "\uD83D\uDDC2\uFE0F Répartition par catégorie") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    grouped.forEach { cat ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    Text(cat.icon, fontSize = 18.sp)
                                    Text(cat.name, color = TextWhite, fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    // ✅ Devise dynamique
                                    Text(
                                        String.format("%.2f %s", cat.amount, cur),
                                        color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GoldSoft)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(String.format("%.0f%%", cat.percent),
                                            color = Gold, fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth().height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0x22FFFFFF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(cat.percent / 100f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Gold)
                                )
                            }
                        }
                    }
                }
            }

            // Podium top 3
            StatCard(title = "\uD83C\uDFC6 Top catégories") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val medals = listOf("\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49")
                    grouped.take(3).forEachIndexed { idx, cat ->
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text(medals[idx], fontSize = 20.sp)
                                Text(cat.icon, fontSize = 18.sp)
                                Text(cat.name, color = TextWhite, fontSize = 14.sp,
                                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal)
                            }
                            // ✅ Devise dynamique
                            Text(
                                String.format("%.2f %s", cat.amount, cur),
                                color = if (idx == 0) Gold else TextMuted,
                                fontSize = 13.sp,
                                fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        if (idx < minOf(2, grouped.size - 1)) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp)
                                .background(Color(0x1AFFFFFF)))
                        }
                    }
                    if (grouped.size < 3) {
                        repeat(3 - grouped.size) { idx ->
                            val realIdx = grouped.size + idx
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text(medals[realIdx], fontSize = 20.sp)
                                Text("—", color = TextMuted, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Comparaison mois précédent
            StatCard(title = "\uD83D\uDCC5 Comparaison mensuelle") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("${getMonthName(prevMonthNum)} $prevMonthYear",
                            color = TextMuted, fontSize = 13.sp)
                        // ✅ Devise dynamique
                        Text(
                            if (prevTotal > 0) String.format("%.2f %s", prevTotal, cur)
                            else "Aucune donnée",
                            color = TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("${getMonthName(state.month)} ${state.year}",
                            color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        // ✅ Devise dynamique
                        Text(
                            String.format("%.2f %s", total, cur),
                            color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                    }

                    if (diffPct != null) {
                        val isUp   = diffPct > 0
                        val isEven = diffPct == 0.0
                        val badgeColor = when {
                            isEven -> TextMuted
                            isUp   -> RedDown
                            else   -> GreenUp
                        }
                        val sign  = if (isUp) "+" else ""
                        val label = when {
                            isEven -> "Identique au mois dernier"
                            isUp   -> "de plus que le mois dernier"
                            else   -> "de moins que le mois dernier"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(badgeColor.copy(alpha = 0.12f))
                                .border(1.dp, badgeColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isUp) Icons.Default.TrendingUp
                                else      Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint     = badgeColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text       = "$sign${String.format("%.1f", diffPct)}% $label",
                                color      = badgeColor,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardBg)
                                .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Pas de données pour le mois précédent",
                                color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x1AFFFFFF)))
        content()
    }
}

@Composable
private fun EmptyCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("\uD83D\uDCCA", fontSize = 32.sp)
            Text(message, color = TextMuted, fontSize = 13.sp)
        }
    }
}