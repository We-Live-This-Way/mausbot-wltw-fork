package com.openmausbot.companion.core

import kotlin.math.roundToInt

/**
 * WLTW fork: the reading behind the thin context meter above the composer.
 *
 * Mirrors the desktop's own rules (`src/lib/usage.ts` `contextShare` and
 * `src/lib/context-warning.ts` `compactedSinceReading`): the numbers are the
 * engine's report for this thread, a non-positive or missing figure is no
 * figure, and a reading taken before the conversation was compacted says
 * nothing about its size now. Nothing here estimates: a missing number stays
 * missing and the meter shows a dash for it.
 */
data class ContextMeterReading(
    /** Tokens the window held on the latest model call, or null when unknown. */
    val tokens: Long?,
    /** The window's size, or null when unknown. */
    val window: Long?,
) {
    /** Whole percent of the window used; null unless both figures are known. */
    val percent: Int?
        get() = if (tokens != null && window != null && window > 0) {
            ((tokens.toDouble() / window.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)
        } else {
            null
        }

    /** 0..1 for the bar; 0 when the share is unknown. */
    val fraction: Float
        get() = percent?.let { (it / 100f).coerceIn(0f, 1f) } ?: 0f

    val tone: ContextMeterTone
        get() = when (val p = percent) {
            null -> ContextMeterTone.NORMAL
            else -> when {
                p >= ContextMeter.DANGER_PERCENT -> ContextMeterTone.DANGER
                p >= ContextMeter.WARNING_PERCENT -> ContextMeterTone.WARNING
                else -> ContextMeterTone.NORMAL
            }
        }

    /** `8% · 81k/1000k`, with `—` standing in for any figure that is missing. */
    val label: String
        get() {
            val share = percent?.let { "$it%" } ?: "${ContextMeter.DASH}%"
            val used = tokens?.let(ContextMeter::formatK) ?: ContextMeter.DASH
            val size = window?.let(ContextMeter::formatK) ?: ContextMeter.DASH
            return "$share · $used/$size"
        }

    companion object {
        val EMPTY = ContextMeterReading(tokens = null, window = null)
    }
}

enum class ContextMeterTone { NORMAL, WARNING, DANGER }

object ContextMeter {
    const val WARNING_PERCENT = 75
    const val DANGER_PERCENT = 90
    const val DASH = "—"

    /** Thousands, rounded, the way the meter writes them: 81234 → `81k`, 1048576 → `1049k`, 640 → `640`. */
    fun formatK(value: Long): String =
        if (value < 1000) value.toString() else "${(value / 1000.0).roundToInt()}k"

    /**
     * The reading for [threadId] among [tasks], or [ContextMeterReading.EMPTY]
     * when the thread is not listed, carries no usage, or was compacted after
     * its last reading ([messages] is that thread's transcript).
     */
    fun reading(tasks: List<BotTask>?, threadId: String?, messages: List<Message>): ContextMeterReading {
        val task = tasks?.firstOrNull { it.threadId == threadId } ?: return ContextMeterReading.EMPTY
        if (compactedSinceReading(messages)) return ContextMeterReading.EMPTY
        val context = task.usage?.context ?: return ContextMeterReading.EMPTY
        val tokens = context.tokens.positiveLong()
        // A window with no token count would read as 0% — a number nobody measured.
        if (tokens == null) return ContextMeterReading.EMPTY
        return ContextMeterReading(tokens = tokens, window = context.window.positiveLong())
    }

    /** The desktop's rule: a compaction newer than the newest bot reply means the reading predates it. */
    fun compactedSinceReading(messages: List<Message>): Boolean {
        val compaction = messages.indexOfLast { it.kind == Message.Kind.COMPACTION }
        if (compaction < 0) return false
        val reply = messages.indexOfLast { it.role == Message.Role.BOT && it.kind == Message.Kind.TEXT }
        return compaction > reply
    }

    private fun Double?.positiveLong(): Long? =
        this?.takeIf { it.isFinite() && it > 0 }?.let { kotlin.math.round(it).toLong() }
}
