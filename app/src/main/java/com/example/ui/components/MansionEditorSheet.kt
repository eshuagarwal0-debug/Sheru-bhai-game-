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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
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
import com.example.model.LuxuryCatalog
import com.example.model.MansionConfig
import com.example.model.SwatchOption
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.PearlMuted
import com.example.ui.theme.PlayfairDisplayFont
import com.example.ui.theme.SpaceGroteskFont

private val mansionTabs = listOf(
    "Facade", "Walls", "Flooring", "Furniture", "Lighting", "Pool", "Rooftop"
)

@Composable
fun MansionEditorSheet(
    config: MansionConfig,
    onUpdate: (MansionConfig, String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }

    val options: List<SwatchOption>
    val selectedIdx: Int
    when (activeTab) {
        0 -> { options = LuxuryCatalog.facades; selectedIdx = config.facadeIndex }
        1 -> { options = LuxuryCatalog.interiorWalls; selectedIdx = config.interiorWallIndex }
        2 -> { options = LuxuryCatalog.floorings; selectedIdx = config.flooringIndex }
        3 -> { options = LuxuryCatalog.furnitureSets; selectedIdx = config.furnitureIndex }
        4 -> { options = LuxuryCatalog.lightingMoods; selectedIdx = config.lightingIndex }
        5 -> { options = LuxuryCatalog.poolTints; selectedIdx = config.poolTintIndex }
        else -> { options = LuxuryCatalog.rooftopDecor; selectedIdx = config.rooftopIndex }
    }

    Surface(
        color = DeepCardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .border(1.dp, GlassStroke, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .testTag("mansion_editor_sheet")
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Mansion Hub Editor",
                        color = ChampagneGold,
                        fontFamily = PlayfairDisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real-time unlocks • ∞ Unlimited Balance",
                        color = EmeraldAccent,
                        fontFamily = SpaceGroteskFont,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_mansion_editor")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = IvoryWhite)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Horizontal category tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                mansionTabs.forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) ChampagneGold else ElevatedNavy)
                            .clickable { activeTab = idx }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("mansion_tab_$idx")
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
            }

            Spacer(Modifier.height(14.dp))

            // Horizontal swatch cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp)
            ) {
                options.forEach { opt ->
                    val selected = opt.id == selectedIdx
                    Surface(
                        color = if (selected) ChampagneGold.copy(alpha = 0.16f) else ElevatedNavy,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(1.5.dp, if (selected) ChampagneGold else GlassStroke, RoundedCornerShape(16.dp))
                            .clickable {
                                val next = when (activeTab) {
                                    0 -> config.copy(facadeIndex = opt.id)
                                    1 -> config.copy(interiorWallIndex = opt.id)
                                    2 -> config.copy(flooringIndex = opt.id)
                                    3 -> config.copy(furnitureIndex = opt.id)
                                    4 -> config.copy(lightingIndex = opt.id)
                                    5 -> config.copy(poolTintIndex = opt.id)
                                    else -> config.copy(rooftopIndex = opt.id)
                                }
                                onUpdate(next, "Unlocked ${opt.name} (${opt.priceDisplay})")
                            }
                            .testTag("mansion_opt_${activeTab}_${opt.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(opt.hex))
                                    .border(1.5.dp, Color(opt.secondaryHex), CircleShape)
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                }
                            }
                            Column {
                                Text(opt.name, color = IvoryWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (selected) "Applied" else "Instant • ${opt.priceDisplay}",
                                    color = if (selected) ChampagneGold else PearlMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
