package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SoftGoldGlow
import com.example.ui.theme.SpaceGroteskFont

@Composable
fun SplashAndMenuScreen(
    onEnterEmpire: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "splash_gold_pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_alpha"
    )
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_splash_mansion_1798143239810) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNavy)
            .testTag("splash_menu_screen")
    ) {
        // Full-bleed golden hour coastal mansion hero artwork
        AsyncImage(
            model = R.drawable.img_splash_mansion_1798143239810,
            contentDescription = "Sheru Bhai Cliffside Coastal Mansion at Golden Hour",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric obsidian-to-transparent cinematic vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianNavy.copy(alpha = 0.65f),
                            0.42f to ObsidianNavy.copy(alpha = 0.30f),
                            0.74f to ObsidianNavy.copy(alpha = 0.78f),
                            1.0f to ObsidianNavy.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 28.dp)
        ) {
            // Top signature badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ObsidianNavy.copy(alpha = 0.68f))
                    .border(1.dp, ChampagneGold.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                Text(
                    text = "∞ \$999,999,999,999+ EMPIRE",
                    color = ChampagneGold,
                    fontFamily = SpaceGroteskFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            }

            // Bottom anchored editorial title & action stack
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Text(
                    text = "SHERU BHAI",
                    color = IvoryWhite,
                    fontFamily = PlayfairDisplayFont,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "COASTAL METROPOLIS • OPEN WORLD 3D",
                    color = ChampagneGold,
                    fontFamily = SpaceGroteskFont,
                    fontSize = 11.sp,
                    letterSpacing = 2.2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(1.5.dp)
                        .alpha(glowAlpha)
                        .background(
                            Brush.horizontalGradient(
                                listOf(BurnishedGold.copy(alpha = 0.1f), SoftGoldGlow, BurnishedGold.copy(alpha = 0.1f))
                            )
                        )
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Customizable cliffside mansion, 10-car glass garage, rooftop helipad, private jet airport, and flanking AI bodyguards.",
                    color = PearlMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onEnterEmpire,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNavy),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("enter_empire_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "ENTER EMPIRE",
                        fontFamily = SpaceGroteskFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onOpenCredits,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_credits_btn")
                ) {
                    Text(
                        text = "CREDITS & ABOUT • MADE BY VANSH",
                        color = ChampagneGold,
                        fontFamily = SpaceGroteskFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Made by Vansh  •  v1.0 Edition Royale",
                    color = ChampagneGold.copy(alpha = 0.72f * glowAlpha),
                    fontFamily = SpaceGroteskFont,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}
