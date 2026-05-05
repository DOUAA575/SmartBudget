package com.example.smartbudget.ui.welcome

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.R
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {

    val shimmer = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by shimmer.animateFloat(
        initialValue = -1f, targetValue = 2f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = LinearEasing),
            RepeatMode.Restart
        ), label = "shimmerX"
    )

    val Gold        = Color(0xFFF5A623)
    val GoldDark    = Color(0xFFE8900A)
    val Background  = Color(0xFF0D0D0D)
    val Surface     = Color(0xFF1A1200)
    val CardBg      = Color(0x0DFFFFFF)
    val CardBorder  = Color(0x14FFFFFF)
    val TextPrimary = Color.White
    val TextMuted   = Color(0x66FFFFFF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Radial glow behind logo zone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55F5A623), Color.Transparent),
                            center = Offset(size.width * 0.6f, 0f),
                            radius = size.width * 0.9f
                        )
                    )
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(top = 64.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x26F5A623))
                    .border(1.dp, Color(0x4DF5A623), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "GESTION FINANCIÈRE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = Gold
                )
            }

            Spacer(Modifier.height(32.dp))

            // Logo with glow
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0x55F5A623), Color.Transparent)
                                )
                            )
                        }
                )
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Surface)
                        .border(1.5.dp, Color(0x99F5A623), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_smartbudget),
                        contentDescription = "SmartBudget Logo",
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Brand name
            Row {
                Text(
                    text = "Smart",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "Budget",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Gold,
                    letterSpacing = (-1).sp
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "BIENVENUE DANS SMARTBUDGET",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.8.sp,
                color = TextMuted
            )

            Spacer(Modifier.height(36.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("30k+", "Utilisateurs", 1f),
                    Triple("99%",  "Offline",       1f),
                    Triple("7",    "Catégories",    1f)
                ).forEach { (num, label, _) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardBg)
                            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(num,  fontSize = 20.sp, fontWeight = FontWeight.Bold,  color = Gold)
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                                color = TextMuted, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Quote card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    listOf(
                        Pair("Suivez vos dépenses", "en quelques secondes"),
                        Pair("Analysez votre budget", "par mois et catégorie"),
                        Pair("Gardez le contrôle", "de votre argent, partout")
                    ).forEach { (bold, rest) ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Gold)
                            )
                            Text(
                                buildAnnotatedString {
                                    pushStyle(
                                        androidx.compose.ui.text.SpanStyle(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    append(bold)
                                    pop()
                                    pushStyle(
                                        androidx.compose.ui.text.SpanStyle(
                                            color = Color(0xBFFFFFFF)
                                        )
                                    )
                                    append(" $rest")
                                    pop()
                                },
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))

            // CTA Button with shimmer
            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(GoldDark, Gold, GoldDark),
                                startX = shimmerX * 600f,
                                endX = shimmerX * 600f + 600f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Commencer →",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D0D0D),
                        letterSpacing = 0.3.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))


        }
    }
}