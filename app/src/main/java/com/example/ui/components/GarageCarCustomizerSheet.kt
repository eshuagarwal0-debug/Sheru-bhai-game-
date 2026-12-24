package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GarageFleet
import com.example.model.LuxuryCatalog
import com.example.model.SupercarCustomization
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SpaceGroteskFont

private val carTabs = listOf("Paint", "Rims", "Spoiler", "Interior")

@Composable
fun GarageCarCustomizerSheet(
    carId: Int,
    custom: SupercarCustomization,
    onSelectCar: (Int) -> Unit,
    onUpdateCustom: (Int, SupercarCustomization, String) -> Unit,
    onDriveCar: (Int) -> Unit,
    onHornTest: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val spec = GarageFleet.cars.getOrElse(carId) { GarageFleet.cars[0] }

    Surface(
        color = DeepCardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .border(1.dp, GlassStroke, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .testTag("garage_customizer_sheet")
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = spec.name,
                        color = ChampagneGold,
                        fontFamily = PlayfairDisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${spec.subtitle} • ${(spec.maxSpeed * 5.2f).toInt()} km/h",
                        color = PearlMuted,
                        fontFamily = SpaceGroteskFont,
                        fontSize = 11.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        onUpdateCustom(carId, custom.copy(headlightsOn = !custom.headlightsOn), if (!custom.headlightsOn) "Headlights On" else "Headlights Off")
                    }, modifier = Modifier.testTag("toggle_headlights_btn")) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = "Headlights",
                            tint = if (custom.headlightsOn) ChampagneGold else PearlMuted
                        )
                    }
                    IconButton(onClick = onHornTest, modifier = Modifier.testTag("horn_test_btn")) {
                        Icon(Icons.Rounded.Campaign, contentDescription = "Horn", tint = IvoryWhite)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_garage_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = IvoryWhite)
                    }
                }
            }

            // Fleet quick picker row (all 10 supercars)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                GarageFleet.cars.forEach { c ->
                    val sel = c.id == carId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) ChampagneGold.copy(alpha = 0.25f) else ElevatedNavy)
                            .border(1.dp, if (sel) ChampagneGold else GlassStroke, RoundedCornerShape(10.dp))
                            .clickable { onSelectCar(c.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("${c.id + 1}. ${c.name}", color = if (sel) ChampagneGold else IvoryWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Part Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                carTabs.forEachIndexed { idx, label ->
                    val sel = idx == activeTab
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (sel) ChampagneGold else ElevatedNavy)
                            .clickable { activeTab = idx }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(label, color = if (sel) ObsidianNavy else IvoryWhite, fontFamily = SpaceGroteskFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val opts = when (activeTab) {
                0 -> LuxuryCatalog.carPaints
                1 -> LuxuryCatalog.rimStyles
                2 -> LuxuryCatalog.spoilerStyles
                else -> LuxuryCatalog.interiorTrims
            }
            val selectedIdx = when (activeTab) {
                0 -> custom.paintIndex
                1 -> custom.rimIndex
                2 -> custom.spoilerIndex
                else -> custom.interiorIndex
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                opts.forEach { opt ->
                    val sel = opt.id == selectedIdx
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) ChampagneGold.copy(alpha = 0.16f) else ElevatedNavy)
                            .border(1.5.dp, if (sel) ChampagneGold else GlassStroke, RoundedCornerShape(14.dp))
                            .clickable {
                                val next = when (activeTab) {
                                    0 -> custom.copy(paintIndex = opt.id)
                                    1 -> custom.copy(rimIndex = opt.id)
                                    2 -> custom.copy(spoilerIndex = opt.id)
                                    else -> custom.copy(interiorIndex = opt.id)
                                }
                                onUpdateCustom(carId, next, "${spec.name}: ${opt.name}")
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(opt.hex))
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        ) {
                            if (sel) Icon(Icons.Rounded.Check, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        }
                        Text(opt.name, color = IvoryWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onDriveCar(carId); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNavy),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("drive_supercar_btn")
            ) {
                Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("DRIVE ${spec.name.uppercase()}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold)
            }
        }
    }
}
