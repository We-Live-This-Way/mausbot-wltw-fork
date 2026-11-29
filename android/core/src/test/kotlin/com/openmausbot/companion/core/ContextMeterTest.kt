package com.openmausbot.companion.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContextMeterTest {
    private fun task(threadId: String, tokens: Double?, window: Double?) = BotTask(
        threadId = threadId,
        title = "t",
        createdAt = 0.0,
        usage = TaskUsage(context = TaskContextUsage(tokens = tokens, window = window)),
    )

    private fun message(id: String, role: Message.Role, kind: Message.Kind) =
        Message(id = id, role = role, kind = kind, at = 0.0)

    @Test
    fun readsTheOpenThreadsOwnReportAndFormatsIt() {
        val tasks = listOf(task("a", 10_000.0, 100_000.0), task("b", 81_000.0, 1_000_000.0))
        val reading = ContextMeter.reading(tasks, "b", emptyList())
        assertEquals(8, reading.percent)
        assertEquals("8% · 81k/1000k", reading.label)
        assertEquals(ContextMeterTone.NORMAL, reading.tone)
    }

    @Test
    fun turnsOrangeAt75AndRedAt90() {
        assertEquals(ContextMeterTone.NORMAL, ContextMeterReading(74_000, 100_000).tone)
        assertEquals(ContextMeterTone.WARNING, ContextMeterReading(75_000, 100_000).tone)
        assertEquals(ContextMeterTone.WARNING, ContextMeterReading(89_000, 100_000).tone)
        assertEquals(ContextMeterTone.DANGER, ContextMeterReading(90_000, 100_000).tone)
        assertEquals(1f, ContextMeterReading(150_000, 100_000).fraction)
    }

    @Test
    fun missingFiguresAreDashesNeverZeros() {
        assertEquals("—% · —/—", ContextMeter.reading(null, "a", emptyList()).label)
        assertEquals("—% · —/—", ContextMeter.reading(listOf(task("x", 5.0, 9.0)), "a", emptyList()).label)
        assertEquals("—% · —/—", ContextMeter.reading(listOf(BotTask("a", "t", 0.0)), "a", emptyList()).label)
        assertEquals("—% · —/—", ContextMeter.reading(listOf(task("a", 0.0, 1_000_000.0)), "a", emptyList()).label)
        val noWindow = ContextMeter.reading(listOf(task("a", 63_484.0, null)), "a", emptyList())
        assertNull(noWindow.percent)
        assertEquals("—% · 63k/—", noWindow.label)
        assertEquals(0f, noWindow.fraction)
    }

    @Test
    fun aCompactionAfterTheLastReplyHidesTheStaleReading() {
        val tasks = listOf(task("a", 500_000.0, 1_000_000.0))
        val reply = message("1", Message.Role.BOT, Message.Kind.TEXT)
        val compaction = message("2", Message.Role.BOT, Message.Kind.COMPACTION)
        assertEquals(ContextMeterReading.EMPTY, ContextMeter.reading(tasks, "a", listOf(reply, compaction)))
        assertEquals(50, ContextMeter.reading(tasks, "a", listOf(compaction, reply)).percent)
    }

    @Test
    fun formatsThousands() {
        assertEquals("640", ContextMeter.formatK(640))
        assertEquals("63k", ContextMeter.formatK(63_484))
        assertEquals("1049k", ContextMeter.formatK(1_048_576))
    }

    @Test
    fun decodesTheUsageTheComputerSendsOnEachTask() {
        // The shape OpenMausBot 0.1.177 serves on /api/bots → tasks[].usage (figures invented).
        val json = """
            {"threadId":"t1","title":"Main","createdAt":1,
             "usage":{"input":7337609,"output":70032,"cachedInput":233216,"costUsd":null,"turns":3,
                      "lastTurn":{"input":306664,"output":601,"costUsd":null},
                      "context":{"tokens":63484,"window":1048576}}}
        """.trimIndent()
        val decoded = CompanionJson.decodeFromString(BotTask.serializer(), json)
        val reading = ContextMeter.reading(listOf(decoded), "t1", emptyList())
        assertEquals("6% · 63k/1049k", reading.label)
        val bare = CompanionJson.decodeFromString(BotTask.serializer(), """{"threadId":"t2","title":"x","createdAt":1}""")
        assertNull(bare.usage)
    }
}
