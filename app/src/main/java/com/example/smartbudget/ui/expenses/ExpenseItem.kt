package com.example.smartbudget.ui.expenses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartbudget.data.local.entity.ExpenseEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpenseItem(
    expense: ExpenseEntity,
    categoryName: String,
    categoryIcon: String,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val Gold       = Color(0xFFF5A623)
    val CardBg     = Color(0x14FFFFFF)
    val CardBorder = Color(0x1FFFFFFF)
    val TextWhite  = Color.White
    val TextMuted  = Color(0xFF888888)
    val ErrorRed   = Color(0xFFFF5252)

    // ✅ Devise propre à cette dépense (stockée dans la DB au moment de la saisie)
    val cur = expense.currency

    var showConfirm by remember { mutableStateOf(false) }

    // ── Dialog confirmation suppression ──────────────────
    if (showConfirm) {
        Dialog(
            onDismissRequest = { showConfirm = false },
            properties       = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1A1200))
                    .border(1.dp, Color(0x33F5A623), RoundedCornerShape(24.dp))
                    .padding(28.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0x1FFF5252))
                            .border(1.dp, Color(0x33FF5252), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector        = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint               = ErrorRed,
                            modifier           = Modifier.size(32.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text       = "Supprimer cette dépense ?",
                        color      = TextWhite,
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x0DFFFFFF))
                            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(categoryIcon, fontSize = 20.sp)
                                Column {
                                    Text(
                                        categoryName,
                                        color      = TextWhite,
                                        fontSize   = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (!expense.note.isNullOrBlank()) {
                                        Text(
                                            expense.note,
                                            color    = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                            // ✅ Devise de la dépense
                            Text(
                                text       = String.format("%.2f %s", expense.amount, cur),
                                color      = Gold,
                                fontSize   = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text     = "Cette action est irréversible.",
                        color    = TextMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick  = { showConfirm = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape    = RoundedCornerShape(12.dp),
                            border   = BorderStroke(1.dp, Color(0x33FFFFFF)),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                        ) {
                            Text("Annuler", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onDelete(); showConfirm = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint     = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Supprimer", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // ── Card dépense ──────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {

            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icône catégorie
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1200))
                        .border(1.dp, Color(0x33F5A623), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(categoryIcon, fontSize = 20.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    // Catégorie + montant
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = categoryName,
                            color      = TextWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 14.sp
                        )
                        // ✅ Affiche la devise propre à cette dépense
                        Text(
                            text       = String.format("%.2f %s", expense.amount, cur),
                            color      = Gold,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    // Date + badge méthode paiement
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text     = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
                                .format(Date(expense.date)),
                            color    = TextMuted,
                            fontSize = 12.sp
                        )
                        if (!expense.paymentMethod.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x1AF5A623))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text       = expense.paymentMethod,
                                    color      = Gold,
                                    fontSize   = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Note
                    if (!expense.note.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text     = "📝 ${expense.note}",
                            color    = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x1AFFFFFF))
            )
            Spacer(Modifier.height(10.dp))

            // ── Boutons Modifier / Supprimer ──────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick        = onEdit,
                    modifier       = Modifier.weight(1f).height(38.dp),
                    shape          = RoundedCornerShape(10.dp),
                    border         = BorderStroke(1.dp, Color(0x33F5A623)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors         = ButtonDefaults.outlinedButtonColors(contentColor = Gold)
                ) {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = "Modifier",
                        tint     = Gold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Modifier", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick        = { showConfirm = true },
                    modifier       = Modifier.weight(1f).height(38.dp),
                    shape          = RoundedCornerShape(10.dp),
                    border         = BorderStroke(1.dp, Color(0x33FF5252)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors         = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Supprimer",
                        tint     = ErrorRed,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Supprimer", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}