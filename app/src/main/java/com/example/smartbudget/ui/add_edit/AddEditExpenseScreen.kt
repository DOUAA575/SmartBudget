package com.example.smartbudget.ui.add_edit

import android.app.DatePickerDialog
import android.view.ContextThemeWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*
import com.example.smartbudget.R

// ─── Data ────────────────────────────────────────────────
private data class Category(val id: Long, val name: String, val icon: String)
private data class PaymentMethod(val key: String, val label: String, val icon: ImageVector)

private val ALL_CATEGORIES = listOf(
    Category(1,  "Alimentation",  "\uD83C\uDF54"),
    Category(2,  "Transport",     "\uD83D\uDE8C"),
    Category(3,  "Logement",      "\uD83C\uDFE0"),
    Category(4,  "Santé",         "\uD83D\uDC8A"),
    Category(5,  "Loisirs",       "\uD83C\uDFAE"),
    Category(6,  "Études",        "\uD83D\uDCDA"),
    Category(7,  "Shopping",      "\uD83D\uDED1"),
    Category(8,  "Abonnements",   "\uD83D\uDCF1"),
    Category(9,  "Voyage",        "\u2708\uFE0F"),
    Category(10, "Sport",         "\uD83C\uDFCB\uFE0F"),
    Category(11, "Restaurant",    "\uD83C\uDF7D\uFE0F"),
    Category(12, "Autre",         "\uD83D\uDCE6"),
)

private val PAYMENT_METHODS = listOf(
    PaymentMethod("Espèces",  "Espèces",  Icons.Default.Money),
    PaymentMethod("Carte",    "Carte",    Icons.Default.CreditCard),
    PaymentMethod("Virement", "Virement", Icons.Default.SwapHoriz),
)

// ─── Theme colors ─────────────────────────────────────────
private val Gold       = Color(0xFFF5A623)
private val Background = Color(0xFF0D0D0D)
private val Surface    = Color(0xFF1A1400)
private val CardBg     = Color(0x14FFFFFF)
private val CardBorder = Color(0x1FFFFFFF)
private val TextWhite  = Color.White
private val TextMuted  = Color(0xFF888888)
private val ErrorRed   = Color(0xFFFF5252)

@Composable
fun AddEditExpenseScreen(
    viewModel:  AddEditExpenseViewModel,
    isEditMode: Boolean = false,
    onSave:     () -> Unit
) {
    val context = LocalContext.current

    // ── Lecture des prefs au lancement ────────────────────
    // En mode création, on recharge la devise + catégories visibles courantes.
    // En mode édition, loadExpense() écrase la devise avec celle de la dépense originale.
    LaunchedEffect(Unit) { viewModel.refreshPrefs() }

    // ── Devise et catégories visibles ─────────────────────
    val currency          by viewModel.currency.collectAsState()
    val visibleIds        by viewModel.visibleCategoryIds.collectAsState()
    val visibleCategories  = remember(visibleIds) {
        ALL_CATEGORIES.filter { it.id in visibleIds }
    }

    // ── State local des champs ────────────────────────────
    var amount       by remember { mutableStateOf("") }
    var amountError  by remember { mutableStateOf<String?>(null) }
    var note         by remember { mutableStateOf("") }
    var selectedCat  by remember { mutableStateOf(ALL_CATEGORIES[0]) }
    var expandedCat  by remember { mutableStateOf(false) }
    var selectedPay  by remember { mutableStateOf(PAYMENT_METHODS[0]) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var dateError    by remember { mutableStateOf<String?>(null) }

    // Si la catégorie sélectionnée devient invisible, on rebascule sur la première visible
    LaunchedEffect(visibleIds) {
        if (visibleCategories.isNotEmpty() && selectedCat.id !in visibleIds) {
            selectedCat = visibleCategories.first()
            viewModel.selectedCategoryId = selectedCat.id
        }
    }

    // ── Pré-remplissage en mode édition ──────────────────
    val loadedExpense by viewModel.loadedExpense.collectAsState()
    LaunchedEffect(loadedExpense) {
        val e = loadedExpense ?: return@LaunchedEffect
        amount       = e.amount.toString()
        note         = e.note ?: ""
        selectedDate = e.date
        selectedCat  = ALL_CATEGORIES.find { it.id == e.categoryId } ?: ALL_CATEGORIES[0]
        selectedPay  = PAYMENT_METHODS.find { it.key == e.paymentMethod } ?: PAYMENT_METHODS[0]
        viewModel.selectedCategoryId = selectedCat.id
        viewModel.paymentMethod      = selectedPay.key
        // La devise est déjà mise à jour dans loadExpense() du ViewModel
    }

    // ── Date picker ───────────────────────────────────────
    val calendar = Calendar.getInstance()
    val themedContext = ContextThemeWrapper(context, R.style.GoldDatePickerTheme)
    val datePickerDialog = DatePickerDialog(
        themedContext,
        { _, year, month, day ->
            calendar.set(year, month, day)
            selectedDate   = calendar.timeInMillis
            viewModel.date = calendar.timeInMillis
            dateError      = null
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // ── Validation ────────────────────────────────────────
    fun validate(): Boolean {
        var ok = true
        val parsed = amount.toDoubleOrNull()
        amountError = when {
            amount.isBlank() -> "Le montant est requis".also { ok = false }
            parsed == null   -> "Montant invalide".also { ok = false }
            parsed <= 0      -> "Le montant doit être positif".also { ok = false }
            else             -> null
        }
        dateError = if (selectedDate == null) "Veuillez choisir une date".also { ok = false } else null
        return ok
    }

    // ── UI ────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 56.dp, bottom = 32.dp)
    ) {

        // Header
        Text(
            text          = if (isEditMode) "Modifier la dépense" else "Nouvelle dépense",
            color         = TextWhite,
            fontSize      = 26.sp,
            fontWeight    = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
        Text(
            text     = if (isEditMode) "Modifiez les informations ci-dessous"
            else            "Remplissez les informations ci-dessous",
            color    = TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
        )

        // ── Montant ──────────────────────────────────────
        SectionLabel("Montant")
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value         = amount,
            onValueChange = { amount = it; amountError = null },
            placeholder   = { Text("0.00", color = TextMuted) },
            // ✅ Devise dynamique — reflète la devise de la dépense (création = actuelle, édition = originale)
            suffix        = { Text(currency, color = Gold, fontWeight = FontWeight.SemiBold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError       = amountError != null,
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            colors        = fieldColors(),
            shape         = RoundedCornerShape(14.dp)
        )
        AnimatedVisibility(amountError != null) {
            Text(amountError ?: "", color = ErrorRed, fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }

        Spacer(Modifier.height(20.dp))

        // ── Catégorie ─────────────────────────────────────
        SectionLabel("Catégorie")
        Spacer(Modifier.height(6.dp))
        Box {
            SelectField(
                value   = "${selectedCat.icon}  ${selectedCat.name}",
                onClick = { expandedCat = true }
            )
            DropdownMenu(
                expanded         = expandedCat,
                onDismissRequest = { expandedCat = false },
                modifier         = Modifier.background(Surface).widthIn(min = 260.dp)
            ) {
                // ✅ Seules les catégories visibles dans les paramètres
                visibleCategories.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(cat.icon, fontSize = 18.sp)
                                Text(cat.name, color = TextWhite, fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            selectedCat                  = cat
                            viewModel.selectedCategoryId = cat.id
                            expandedCat                  = false
                        },
                        colors = MenuDefaults.itemColors(textColor = TextWhite)
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Date ──────────────────────────────────────────
        SectionLabel("Date de la dépense")
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CardBg)
                .border(
                    1.dp,
                    if (dateError != null) ErrorRed else CardBorder,
                    RoundedCornerShape(14.dp)
                )
                .clickable { datePickerDialog.show() }
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector        = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint               = if (selectedDate != null) Gold else TextMuted,
                    modifier           = Modifier.size(20.dp)
                )
                Text(
                    text       = if (selectedDate != null)
                        SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(Date(selectedDate!!))
                    else
                        "Sélectionner une date",
                    color      = if (selectedDate != null) TextWhite else TextMuted,
                    fontSize   = 14.sp,
                    fontWeight = if (selectedDate != null) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
        AnimatedVisibility(dateError != null) {
            Text(dateError ?: "", color = ErrorRed, fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }

        Spacer(Modifier.height(20.dp))

        // ── Méthode de paiement ───────────────────────────
        SectionLabel("Méthode de paiement")
        Spacer(Modifier.height(10.dp))
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PAYMENT_METHODS.forEach { method ->
                val isSelected = method.key == selectedPay.key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) Gold.copy(alpha = 0.15f) else CardBg)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Gold else CardBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            selectedPay             = method
                            viewModel.paymentMethod = method.key
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector        = method.icon,
                            contentDescription = method.label,
                            tint               = if (isSelected) Gold else TextMuted,
                            modifier           = Modifier.size(22.dp)
                        )
                        Text(
                            text       = method.label,
                            fontSize   = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color      = if (isSelected) Gold else TextMuted
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Note ──────────────────────────────────────────
        SectionLabel("Note  (optionnel)")
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value         = note,
            onValueChange = { note = it },
            placeholder   = { Text("Ajouter une description...", color = TextMuted) },
            minLines      = 3,
            modifier      = Modifier.fillMaxWidth(),
            colors        = fieldColors(),
            shape         = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(36.dp))

        // ── Bouton Enregistrer / Modifier ─────────────────
        Button(
            onClick = {
                if (validate()) {
                    viewModel.amount        = amount
                    viewModel.note          = note
                    viewModel.paymentMethod = selectedPay.key
                    viewModel.date          = selectedDate!!
                    viewModel.saveExpense(onSave)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape  = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold)
        ) {
            Icon(
                imageVector        = Icons.Default.Check,
                contentDescription = null,
                tint               = Color.Black,
                modifier           = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text       = if (isEditMode) "Modifier la dépense" else "Enregistrer la dépense",
                color      = Color.Black,
                fontSize   = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── Composables utilitaires ──────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text          = text,
        color         = TextMuted,
        fontSize      = 12.sp,
        fontWeight    = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun SelectField(value: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(value, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Icon(
                imageVector        = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint               = TextMuted,
                modifier           = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = Gold,
    unfocusedBorderColor    = CardBorder,
    errorBorderColor        = ErrorRed,
    focusedLabelColor       = Gold,
    unfocusedLabelColor     = TextMuted,
    cursorColor             = Gold,
    focusedTextColor        = TextWhite,
    unfocusedTextColor      = TextWhite,
    unfocusedContainerColor = CardBg,
    focusedContainerColor   = CardBg,
)