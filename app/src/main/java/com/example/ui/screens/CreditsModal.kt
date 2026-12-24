package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SoftGoldGlow
import com.example.ui.theme.SpaceGroteskFont

@Composable
fun CreditsModal(
    onDismiss: () -> Unit
) {
    val shimmerAnim = rememberInfiniteTransition(label = "gold_shimmer")
    val shimmerPos by shimmerAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer_x"
    )
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_credits_jet_sunset_1798143222911) else null

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNavy.copy(alpha = 0.80f))
            .clickable(onClick = onDismiss)
            .padding(18.dp)
            .testTag("credits_modal")
    ) {
        Surface(
            color = DeepCardSurface,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(BurnishedGold, SoftGoldGlow, ChampagneGold, BurnishedGold)),
                    RoundedCornerShape(28.dp)
                )
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_credits_jet_sunset_1798143222911,
                        contentDescription = "Sheru Air One Private Jet at Sunset",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ObsidianNavy.copy(alpha = 0.12f), DeepCardSurface)
                                )
                            )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .testTag("close_credits_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Credits", tint = IvoryWhite)
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "SHERU BHAI",
                        color = IvoryWhite,
                        fontFamily = PlayfairDisplayFont,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "COASTAL LUXURY SIMULATOR",
                        color = ChampagneGold.copy(alpha = 0.85f),
                        fontFamily = SpaceGroteskFont,
                        fontSize = 11.sp,
                        letterSpacing = 2.2.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    // Animated Gold Accent Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BurnishedGold.copy(alpha = 0.25f),
                                        SoftGoldGlow.copy(alpha = 0.6f + shimmerPos * 0.4f),
                                        BurnishedGold.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "DESIGNED & CREATED BY",
                        color = PearlMuted,
                        fontFamily = SpaceGroteskFont,
                        fontSize = 10.sp,
                        letterSpacing = 1.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Made by Vansh",
                        color = ChampagneGold,
                        fontFamily = PlayfairDisplayFont,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    Surface(
                        color = ElevatedNavy,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GlassStroke, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            CreditLine("World & 3D Architecture", "Vansh")
                            CreditLine("10-Car Showroom & Physics", "Vansh")
                            CreditLine("VTOL Helicopter & Private Jet", "Vansh")
                            CreditLine("Flanking AI Bodyguards", "Vansh")
                            CreditLine("Edition", "Version 1.0 • Edition Royale")
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNavy),
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("credits_done_btn")
                    ) {
                        Text("RETURN", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun CreditLine(role: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(role, color = PearlMuted, fontSize = 12.sp)
        Text(value, color = IvoryWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
