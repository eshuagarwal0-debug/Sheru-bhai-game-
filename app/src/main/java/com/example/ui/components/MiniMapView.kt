package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HudSnapshot
import com.example.model.MarkerType
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.SunsetAmber

@Composable
fun MiniMapView(
    snapshot: HudSnapshot,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.testTag("mini_map")
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(DeepCardSurface)
                .border(1.5.dp, ChampagneGold.copy(alpha = 0.65f), CircleShape)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val r = size.minDimension / 2f
                val cx = r
                val cy = r
                val mapRange = if (snapshot.altitudeM > 14) 280f else 155f
                val scale = (r - 10f) / mapRange

                // Coastline ocean zone (West of x = -48)
                val oceanRightX = cx + (-48f - snapshot.playerX) * scale
                if (oceanRightX > 0f) {
                    drawRect(
                        color = CoastalTeal.copy(alpha = 0.22f),
                        topLeft = Offset(0f, 0f),
                        size = androidx.compose.ui.geometry.Size(oceanRightX.coerceAtMost(size.width), size.height)
                    )
                }

                // Highway vertical strip (x = 55)
                val hwyX = cx + (55f - snapshot.playerX) * scale
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(hwyX, 0f),
                    end = Offset(hwyX, size.height),
                    strokeWidth = 3f
                )

                // Radar sweep rings
                drawCircle(ChampagneGold.copy(alpha = 0.14f), r * 0.45f, Offset(cx, cy), style = Stroke(1f))
                drawCircle(ChampagneGold.copy(alpha = 0.22f), r * 0.80f, Offset(cx, cy), style = Stroke(1f))

                // Landmarks & Entities
                for (m in snapshot.markers) {
                    val mx = cx + (m.x - snapshot.playerX) * scale
                    val my = cy + (m.z - snapshot.playerZ) * scale
                    val dx = mx - cx
                    val dy = my - cy
                    val dist = kotlin.math.hypot(dx, dy)
                    val maxD = r - 7f
                    val drawX = if (dist > maxD && dist > 0f) cx + dx * (maxD / dist) else mx
                    val drawY = if (dist > maxD && dist > 0f) cy + dy * (maxD / dist) else my

                    when (m.type) {
                        MarkerType.MANSION -> drawCircle(ChampagneGold, 4.5f, Offset(drawX, drawY))
                        MarkerType.GARAGE -> drawCircle(SunsetAmber, 4.2f, Offset(drawX, drawY))
                        MarkerType.HELIPAD -> drawCircle(CoastalTeal, 4.8f, Offset(drawX, drawY), style = Stroke(2f))
                        MarkerType.AIRPORT -> drawCircle(EmeraldAccent, 5.2f, Offset(drawX, drawY))
                        MarkerType.RUNWAY -> drawCircle(Color.White.copy(alpha = 0.7f), 3.0f, Offset(drawX, drawY))
                        MarkerType.SUPERCAR -> drawCircle(CrimsonAccent, 3.2f, Offset(drawX, drawY))
                        MarkerType.HELI -> drawCircle(CoastalTeal, 3.8f, Offset(drawX, drawY))
                        MarkerType.JET -> drawCircle(IvoryWhite, 4.2f, Offset(drawX, drawY))
                        MarkerType.GUARD -> drawCircle(Color(0xFF7FA8FF), 2.8f, Offset(drawX, drawY))
                    }
                }

                // Player chevron arrow oriented with heading
                rotate(degrees = 180f - snapshot.headingDeg, pivot = Offset(cx, cy)) {
                    val path = Path().apply {
                        moveTo(cx, cy - 8f)
                        lineTo(cx + 5.5f, cy + 5.5f)
                        lineTo(cx, cy + 2.5f)
                        lineTo(cx - 5.5f, cy + 5.5f)
                        close()
                    }
                    drawPath(path, color = ChampagneGold)
                }
            }
            Text(
                text = "N",
                color = ChampagneGold,
                fontFamily = SpaceGroteskFont,
                fontSize = 9.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            )
        }
        Text(
            text = snapshot.zoneName,
            color = IvoryWhite.copy(alpha = 0.90f),
            fontFamily = SpaceGroteskFont,
            fontSize = 9.sp,
            modifier = Modifier
                .padding(top = 4.dp)
                .clip(CircleShape)
                .background(ObsidianNavy.copy(alpha = 0.72f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
