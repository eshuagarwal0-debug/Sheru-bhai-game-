package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BodyguardConfig
import com.example.model.GraphicsPreset
import com.example.model.LuxuryCatalog
import com.example.model.TimeOfDayMode
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SpaceGroteskFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndGuardsSheet(
    preset: GraphicsPreset,
    timeMode: TimeOfDayMode,
    guardConfig: BodyguardConfig,
    isMuted: Boolean,
    fps: Int,
    onSetPreset: (GraphicsPreset) -> Unit,
    onSetTimeMode: (TimeOfDayMode) -> Unit,
    onSetGuardConfig: (BodyguardConfig) -> Unit,
    onToggleMute: () -> Unit,
    onOpenCredits: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNavy.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .padding(16.dp)
            .testTag("settings_guards_sheet")
    ) {
        Surface(
            color = DeepCardSurface,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .border(1.dp, GlassStroke, RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Empire Settings", color = ChampagneGold, fontFamily = PlayfairDisplayFont, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Graphics, Lighting & Security Detail • $fps FPS", color = PearlMuted, fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = IvoryWhite)
                    }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("GRAPHICS PRESET")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GraphicsPreset.entries.forEach { p ->
                        SelectPill(p.label, preset == p) { onSetPreset(p) }
                    }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("DAY-NIGHT LIGHTING")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeOfDayMode.entries.forEach { tm ->
                        SelectPill(tm.label, timeMode == tm) { onSetTimeMode(tm) }
                    }
                }

                Spacer(Modifier.height(14.dp))
                SectionLabel("TWO AI BODYGUARDS • SUIT & FORMATION")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryCatalog.guardSuits.forEach { suit ->
                        val sel = guardConfig.suitIndex == suit.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) ChampagneGold.copy(alpha = 0.2f) else ElevatedNavy)
                                .border(1.dp, if (sel) ChampagneGold else GlassStroke, CircleShape)
                                .clickable { onSetGuardConfig(guardConfig.copy(suitIndex = suit.id)) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(Modifier.size(14.dp).clip(CircleShape).background(Color(suit.hex)).border(1.dp, Color(suit.secondaryHex), CircleShape))
                            Text(suit.name, color = IvoryWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guard Salute Idle Animation", color = IvoryWhite, fontSize = 13.sp)
                    Switch(
                        checked = guardConfig.saluteEnabled,
                        onCheckedChange = { onSetGuardConfig(guardConfig.copy(saluteEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = ChampagneGold, checkedThumbColor = ObsidianNavy)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Text("Engines, Rotors & UI Audio", color = IvoryWhite, fontSize = 13.sp)
                    }
                    Switch(
                        checked = !isMuted,
                        onCheckedChange = { onToggleMute() },
                        colors = SwitchDefaults.colors(checkedTrackColor = ChampagneGold, checkedThumbColor = ObsidianNavy)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onDismiss(); onOpenCredits() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedNavy, contentColor = ChampagneGold),
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp).border(1.dp, GlassStroke, CircleShape).testTag("open_credits_from_settings")
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("CREDITS & ABOUT • MADE BY VANSH", fontFamily = SpaceGroteskFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = ChampagneGold,
        fontFamily = SpaceGroteskFont,
        fontSize = 11.sp,
        letterSpacing = 1.0.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SelectPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) ChampagneGold else ElevatedNavy)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = if (selected) ObsidianNavy else IvoryWhite,
            fontFamily = SpaceGroteskFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
