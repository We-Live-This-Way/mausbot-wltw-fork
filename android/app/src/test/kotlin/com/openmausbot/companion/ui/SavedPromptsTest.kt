package com.openmausbot.companion.ui

import com.openmausbot.companion.core.QuickReply
import kotlin.test.Test
import kotlin.test.assertEquals

/** WLTW fork: the / menu's saved-prompt filter. */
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
}
