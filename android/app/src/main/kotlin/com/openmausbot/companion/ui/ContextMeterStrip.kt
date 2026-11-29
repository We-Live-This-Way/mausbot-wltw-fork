package com.openmausbot.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openmausbot.companion.core.ContextMeterReading
import com.openmausbot.companion.core.ContextMeterTone

/** WLTW fork: test tag for the context meter strip. */
internal const val CONTEXT_METER_TAG = "context-meter"

private val METER_ORANGE = Color(0xFFFF9800)
private val METER_RED = Color(0xFFE53935)

/**
 * WLTW fork: a thin, full-width strip directly above the chat input —
 * `8% · 81k/1000k` and a fill bar. Always drawn; a figure the computer did not
 * report is a dash. Orange from 75%, red from 90%.
 */
@Composable
fun ContextMeterStrip(reading: ContextMeterReading, modifier: Modifier = Modifier) {
    val fill = when (reading.tone) {
        ContextMeterTone.NORMAL -> MaterialTheme.colorScheme.primary
        ContextMeterTone.WARNING -> METER_ORANGE
        ContextMeterTone.DANGER -> METER_RED
    }
    val ink = when (reading.tone) {
        ContextMeterTone.NORMAL -> secondaryTint
        else -> fill
    }
    val spoken = reading.percent?.let { "Context $it% used, ${reading.label}" } ?: "Context usage not reported yet"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .testTag(CONTEXT_METER_TAG)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = reading.label,
            style = TextStyle(fontSize = 11.sp, fontFeatureSettings = "tnum"),
            color = ink,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
        ) {
            if (reading.fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(reading.fraction)
                        .background(fill),
                )
            }
        }
    }
}
