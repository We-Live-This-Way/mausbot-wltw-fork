package com.openmausbot.companion.ui

import com.openmausbot.companion.core.QuickReply
import kotlin.test.Test
import kotlin.test.assertEquals

/** WLTW fork: the / menu's saved-prompt filter, and edits that persist through the store. */
class SavedPromptsTest {
    private val prompts = listOf(
        QuickReply("a", "Morning check-in", "Give me today's plan", "list"),
        QuickReply("b", "Deploy", "Ship the staging build", "send"),
    )

    @Test
    fun aLoneSlashListsEveryPrompt() {
        assertEquals(prompts, SavedPrompts.matching(prompts, "/"))
    }

    @Test
    fun whatFollowsTheSlashFiltersTitleAndText() {
        assertEquals(listOf(prompts[0]), SavedPrompts.matching(prompts, "/morn"))
        assertEquals(listOf(prompts[1]), SavedPrompts.matching(prompts, "/STAGING"))
        assertEquals(emptyList(), SavedPrompts.matching(prompts, "/zzz"))
    }

    @Test
    fun removingAPromptDropsItAndTheStoreRoundTrips() {
        val left = SavedPrompts.remove(prompts, "a")
        assertEquals(listOf(prompts[1]), left)
        assertEquals(left, QuickReply.decode(QuickReply.encode(left)))
    }

    @Test
    fun removingAnUnknownIdLeavesTheListUnchanged() {
        assertEquals(prompts, SavedPrompts.remove(prompts, "missing"))
    }

    @Test
    fun replacingAPromptKeepsItsPlaceAndTheStoreRoundTrips() {
        val updated = prompts[0].copy(title = "Evening check-in", prompt = "Wrap up today's work")
        val next = SavedPrompts.replace(prompts, updated)
        assertEquals(listOf(updated, prompts[1]), next)
        assertEquals(next, QuickReply.decode(QuickReply.encode(next)))
    }

    @Test
    fun replacingAnUnknownIdLeavesTheListUnchanged() {
        val stranger = QuickReply("z", "Other", "Other text", "list")
        assertEquals(prompts, SavedPrompts.replace(prompts, stranger))
    }
}
