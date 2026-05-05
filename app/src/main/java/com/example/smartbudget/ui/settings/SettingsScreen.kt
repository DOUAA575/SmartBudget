package com.example.smartbudget.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartbudget.ui.expenses.ExpensesState
import com.example.smartbudget.ui.expenses.getMonthName

// ── Palette ──────────────────────────────────────────────
private val Gold       = Color(0xFFF5A623)
private val GoldSoft   = Color(0x33F5A623)
private val GoldBorder = Color(0x33F5A623)
private val Background = Color(0xFF0D0D0D)
private val CardBg     = Color(0x14FFFFFF)
private val CardBorder = Color(0x1FFFFFFF)
private val TextWhite  = Color.White
private val TextMuted  = Color(0xFF888888)
private val ErrorRed   = Color(0xFFFF5252)
private val ErrorSoft  = Color(0x22FF5252)

// ─────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    state:     ExpensesState
) {
    val context = LocalContext.current

    // collectAsStateWithLifecycle évite tout problème d'inférence de type
    val categories: List<CategoryPref> by viewModel.categories.collectAsStateWithLifecycle()
    val currency:   String             by viewModel.currency.collectAsStateWithLifecycle()
    val exportUri:  Uri?               by viewModel.exportUri.collectAsStateWithLifecycle()
    val exportError: String?           by viewModel.exportError.collectAsStateWithLifecycle()

    // Lance le partage natif quand le fichier est prêt
    LaunchedEffect(exportUri) {
        val uri = exportUri ?: return@LaunchedEffect
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Exporter les dépenses"))
        viewModel.clearExportUri()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── Titre ─────────────────────────────────────────
        Text(
            text          = "\u2699\uFE0F Paramètres",
            color         = TextWhite,
            fontSize      = 22.sp,
            fontWeight    = FontWeight.Bold,
            letterSpacing = (-0.3).sp
        )

        // ── Section : Catégories ──────────────────────────
        SettingsCard(icon = Icons.Default.Category, title = "Catégories visibles") {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                categories.forEachIndexed { index, cat ->
                    val isLast = index == categories.lastIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleCategory(cat.id) }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(cat.icon, fontSize = 18.sp)
                            Text(
                                text       = cat.name,
                                color      = if (cat.isVisible) TextWhite else TextMuted,
                                fontSize   = 14.sp,
                                fontWeight = if (cat.isVisible) FontWeight.Medium else FontWeight.Normal
                            )
                        }
                        Switch(
                            checked         = cat.isVisible,
                            onCheckedChange = { viewModel.toggleCategory(cat.id) },
                            colors          = SwitchDefaults.colors(
                                checkedThumbColor   = Color.Black,
                                checkedTrackColor   = Gold,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = Color(0x33FFFFFF)
                            )
                        )
                    }
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0x0DFFFFFF))
                        )
                    }
                }
            }
        }

        // ── Section : Devise ──────────────────────────────
        SettingsCard(icon = Icons.Default.CurrencyExchange, title = "Devise d'affichage") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SUPPORTED_CURRENCIES.forEach { cur ->
                    val isSelected = cur == currency
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) GoldSoft else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) Gold else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.setCurrency(cur) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = when (cur) {
                                    "MAD" -> "\uD83C\uDDF2\uD83C\uDDE6"
                                    "EUR" -> "\uD83C\uDDEA\uD83C\uDDFA"
                                    "USD" -> "\uD83C\uDDFA\uD83C\uDDF8"
                                    else  -> "\uD83D\uDCB1"
                                },
                                fontSize = 20.sp
                            )
                            Column {
                                Text(
                                    text       = cur,
                                    color      = if (isSelected) Gold else TextWhite,
                                    fontSize   = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = when (cur) {
                                        "MAD" -> "Dirham marocain"
                                        "EUR" -> "Euro"
                                        "USD" -> "Dollar américain"
                                        else  -> cur
                                    },
                                    color    = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick  = { viewModel.setCurrency(cur) },
                            colors   = RadioButtonDefaults.colors(
                                selectedColor   = Gold,
                                unselectedColor = TextMuted
                            )
                        )
                    }
                }
            }
        }

        // ── Section : Export CSV ──────────────────────────
        SettingsCard(icon = Icons.Default.FileUpload, title = "Exporter les données") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                Text(
                    text       = "Exportez vos dépenses au format CSV compatible Excel et Google Sheets.",
                    color      = TextMuted,
                    fontSize   = 12.sp,
                    lineHeight = 18.sp
                )

                ExportButton(
                    label    = "\uD83D\uDCC5  Exporter ${getMonthName(state.month)} ${state.year}",
                    subtitle = "${state.allExpenses.size} dépense(s) ce mois",
                    primary  = true,
                    onClick  = { viewModel.exportMonth(state.month, state.year) }
                )

                ExportButton(
                    label    = "\uD83D\uDCCA  Exporter tout l'historique",
                    subtitle = "Tous les mois, un tableau par mois",
                    primary  = false,
                    onClick  = { viewModel.exportAll() }
                )

                // Erreur d'export
                AnimatedVisibility(visible = exportError != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ErrorSoft)
                            .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector        = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint               = ErrorRed,
                            modifier           = Modifier.size(16.dp)
                        )
                        Text(
                            text     = exportError ?: "",
                            color    = ErrorRed,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Fermer",
                            tint               = ErrorRed,
                            modifier           = Modifier
                                .size(16.dp)
                                .clickable { viewModel.clearExportError() }
                        )
                    }
                }
            }
        }

        // ── Info app ──────────────────────────────────────
        Box(
            modifier         = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text       = "\uD83D\uDCB0 SmartBudget",
                    color      = TextMuted,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(text = "v1.0", color = Color(0x55FFFFFF), fontSize = 11.sp)
            }
        }
    }
}

// ── Carte générique ───────────────────────────────────────
@Composable
private fun SettingsCard(
    icon:    ImageVector,
    title:   String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(GoldSoft)
                    .border(1.dp, GoldBorder, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    tint               = Gold,
                    modifier           = Modifier.size(17.dp)
                )
            }
            Text(
                text       = title,
                color      = TextWhite,
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x1AFFFFFF))
        )
        content()
    }
}

// ── Bouton export ─────────────────────────────────────────
@Composable
private fun ExportButton(
    label:   String,
    subtitle: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (primary) GoldSoft else CardBg)
            .border(
                width = 1.dp,
                color = if (primary) Gold else CardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text       = label,
                color      = if (primary) Gold else TextWhite,
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text     = subtitle,
                color    = TextMuted,
                fontSize = 11.sp
            )
        }
        Icon(
            imageVector        = Icons.Default.ChevronRight,
            contentDescription = null,
            tint               = if (primary) Gold else TextMuted,
            modifier           = Modifier.size(18.dp)
        )
    }
}