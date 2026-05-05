package com.example.smartbudget.ui.setup

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.utils.Constants
import androidx.compose.foundation.border
import androidx.compose.material3.OutlinedTextFieldDefaults

// ── Design tokens ─────────────────────────────────────────────────────────
private val Gold        = Color(0xFFF5A623)
private val GoldDim     = Color(0xFFC8841A)
private val Background  = Color(0xFF0D0D0D)
private val CardBg      = Color(0x0DFFFFFF)
private val CardBorder  = Color(0x1AFFFFFF)
private val TextPrimary = Color.White
private val TextMuted   = Color(0x80FFFFFF)
private val ErrorRed    = Color(0xFFFF5252)

@Composable
fun SetupScreen(onFinish: () -> Unit) {

    val context = LocalContext.current

    var name     by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("MAD") }
    var budget   by remember { mutableStateOf("") }
    var error    by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val currencies = listOf("MAD", "EUR", "USD")

    fun saveData() {
        val budgetValue = budget.replace(",", ".").toDoubleOrNull()

        when {
            name.isBlank() -> {
                error = "Veuillez entrer votre prénom"
                return
            }
            budgetValue == null || budgetValue <= 0 -> {
                error = "Budget invalide"
                return
            }
        }

        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(Constants.KEY_NAME, name)
            .putString(Constants.KEY_CURRENCY, currency)
            .putFloat(Constants.KEY_BUDGET, budgetValue.toFloat())
            .putBoolean(Constants.KEY_FIRST_RUN, false)
            .apply()

        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x22F5A623), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width, 0f),
                    radius = size.width * 0.75f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x11F5A623), Color.Transparent),
                        center = Offset(0f, size.height),
                        radius = size.width * 0.6f
                    ),
                    center = Offset(0f, size.height),
                    radius = size.width * 0.6f
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Gold, GoldDim))),
                contentAlignment = Alignment.Center
            ) {
                Text("2", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            Spacer(Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(TextMuted))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Gold))
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Ton profil financier",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Personnalisez votre expérience SmartBudget",
                fontSize = 13.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                FieldLabel(icon = {
                    Icon(Icons.Rounded.AccountCircle, null, tint = Gold, modifier = Modifier.size(16.dp))
                }, label = "PRÉNOM")

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = "" },
                    placeholder = { Text("Votre prénom", color = TextMuted, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = styledTextFieldColors()
                )

                FieldLabel(icon = {
                    Icon(Icons.Rounded.CurrencyExchange, null, tint = Gold, modifier = Modifier.size(16.dp))
                }, label = "DEVISE")

                Box {
                    OutlinedTextField(
                        value = currency,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true },
                        readOnly = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = styledTextFieldColors(),
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown, null,
                                tint = Gold,
                                modifier = Modifier.clickable { expanded = true }
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color(0xFF1A1A1A))
                    ) {
                        currencies.forEach { cur ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        cur,
                                        color = if (cur == currency) Gold else TextPrimary,
                                        fontWeight = if (cur == currency) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { currency = cur; expanded = false }
                            )
                        }
                    }
                }

                FieldLabel(icon = {
                    Icon(Icons.Rounded.AttachMoney, null, tint = Gold, modifier = Modifier.size(16.dp))
                }, label = "BUDGET MENSUEL")

                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it; error = "" },
                    placeholder = { Text("Ex : 5000", color = TextMuted, fontSize = 14.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = styledTextFieldColors(),
                    trailingIcon = {
                        Text(
                            currency,
                            color = Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                )

                AnimatedVisibility(
                    visible = error.isNotEmpty(),
                    enter = fadeIn() + slideInVertically()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ErrorRed.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("⚠", color = ErrorRed, fontSize = 13.sp)
                        Text(error, color = ErrorRed, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(Gold, GoldDim)))
                    .clickable { saveData() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Commencer →",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Vos données restent sur votre appareil",
                fontSize = 11.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FieldLabel(icon: @Composable () -> Unit, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        icon()
        Text(label, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp)
    }
}

@Composable
private fun styledTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = Gold,
    unfocusedBorderColor    = Color(0x33FFFFFF),
    focusedTextColor        = Color.White,
    unfocusedTextColor      = Color.White,
    cursorColor             = Gold,
    focusedContainerColor   = Color(0x08FFFFFF),
    unfocusedContainerColor = Color(0x05FFFFFF)
)