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
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalAirport
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GarageFleet
import com.example.model.PlayerMode
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.SunsetAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleSwitchWheel(
    activeMode: PlayerMode,
    activeCarIndex: Int,
    onSelect: (action: String, carIdx: Int) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNavy.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .padding(16.dp)
            .testTag("vehicle_switch_wheel")
    ) {
        Surface(
            color = DeepCardSurface,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp,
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
                        Text(
                            text = "Vehicle & Travel Wheel",
                            color = ChampagneGold,
                            fontFamily = PlayfairDisplayFont,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Instant dispatch across your coastal empire",
                            color = PearlMuted,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_wheel_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = IvoryWhite)
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick Primary Hub & Aircraft Radial Pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WheelChip("On Foot", Icons.Rounded.DirectionsWalk, IvoryWhite, activeMode == PlayerMode.ON_FOOT) {
                        onSelect("FOOT", -1); onDismiss()
                    }
                    WheelChip("Helicopter", Icons.Rounded.RadioButtonChecked, CoastalTeal, activeMode == PlayerMode.FLYING_HELI) {
                        onSelect("HELI", -1); onDismiss()
                    }
                    WheelChip("Private Jet", Icons.Rounded.Flight, ChampagneGold, activeMode == PlayerMode.JET_CABIN || activeMode == PlayerMode.FLYING_JET) {
                        onSelect("JET", -1); onDismiss()
                    }
                    WheelChip("Mansion", Icons.Rounded.Home, SunsetAmber, false) {
                        onSelect("MANSION", -1); onDismiss()
                    }
                    WheelChip("Helipad", Icons.Rounded.RadioButtonChecked, CoastalTeal, false) {
                        onSelect("HELIPAD", -1); onDismiss()
                    }
                    WheelChip("Airport", Icons.Rounded.LocalAirport, EmeraldAccent, false) {
                        onSelect("AIRPORT", -1); onDismiss()
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "SHOWCASE GARAGE FLEET (10 SUPERCARS)",
                    color = ChampagneGold,
                    fontFamily = SpaceGroteskFont,
                    fontSize = 11.sp,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GarageFleet.cars.forEach { car ->
                        val selected = activeMode == PlayerMode.DRIVING_CAR && activeCarIndex == car.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) ChampagneGold.copy(alpha = 0.22f) else ElevatedNavy)
                                .border(1.dp, if (selected) ChampagneGold else GlassStroke, RoundedCornerShape(14.dp))
                                .clickable { onSelect("CAR", car.id); onDismiss() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("wheel_car_${car.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    Icons.Rounded.DirectionsCar,
                                    contentDescription = car.name,
                                    tint = if (selected) ChampagneGold else PearlMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(car.name, color = IvoryWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(car.subtitle, color = PearlMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else ElevatedNavy)
            .border(1.dp, if (selected) accent else GlassStroke, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Text(label, color = IvoryWhite, fontFamily = SpaceGroteskFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
