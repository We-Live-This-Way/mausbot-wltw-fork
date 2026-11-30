package com.openmausbot.companion.ui

import com.openmausbot.companion.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.openmausbot.companion.core.QuickReply
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The slash-command HUD and the predictive chips — the port of
 * `ios/App/Composer/CommandSkillHUDView.swift` and
 * `ios/App/Composer/PredictiveActionChipsView.swift`.
 *
 * What each control *does* is [SlashCommands] and [PredictiveChips]; this file
 * only draws them, and draws them as Material rather than as SwiftUI. The iOS
 * HUD is a gradient over `.ultraThinMaterial` with a hairline stroke and a
 * per-command SF Symbol; Android has neither the blur (see `Chrome.kt`) nor
 * honest counterparts for `arrow.triangle.pull` or `steeringwheel` in the core
 * icon set. Inventing a glyph for a command is worse than not drawing one — a
 * wrench beside `/diff` tells the reader something untrue — so the cards carry a
 * coloured rail instead, in the same five accents the iOS cards outline
 * themselves with, and the chips are Material assist chips.
 */
@Composable
fun CommandSkillHud(
    commands: List<SlashCommand>,
    draft: String,
    onSelect: (SlashCommand) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    savedPrompts: List<QuickReply> = emptyList(),
    onInsertSavedPrompt: (QuickReply) -> Unit = {},
    onNewSavedPrompt: (() -> Unit)? = null,
    onEditSavedPrompt: (QuickReply) -> Unit = {},
    onDeleteSavedPrompt: (QuickReply) -> Unit = {},
) {
    val visible = remember(commands, draft) { SlashCommands.matching(commands, draft) }
    val prompts = remember(savedPrompts, draft) { SavedPrompts.matching(savedPrompts, draft) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .chromeSheet(cornerRadius = HUD_RADIUS)
            .clip(RoundedCornerShape(HUD_RADIUS))
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.mobile_slash_commands_e7bb82f3),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = secondaryTint,
                modifier = Modifier.weight(1f),
            )
            TouchTarget(onClick = onClose, contentDescription = stringResource(R.string.mobile_close_slash_commands_5ff49abb)) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = secondaryTint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Five cards at most, so a scrolling Row rather than a LazyRow: the lazy
        // machinery would cost more than it saves at this size.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visible.forEach { command ->
                CommandCard(command = command, onSelect = { onSelect(command) })
            }
        }

        // WLTW fork: the person's own saved prompts. A tap puts the words in
        // the message box to edit or send — it never sends on its own.
        if (onNewSavedPrompt != null || prompts.isNotEmpty()) {
            Text(
                text = stringResource(R.string.wltw_saved_prompts_header),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = secondaryTint,
                modifier = Modifier.padding(start = 14.dp, top = 4.dp),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = SAVED_PROMPTS_MAX_HEIGHT)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                prompts.forEach { prompt ->
                    SavedPromptRow(
                        prompt = prompt,
                        onSelect = { onInsertSavedPrompt(prompt) },
                        onEdit = { onEditSavedPrompt(prompt) },
                        onDelete = { onDeleteSavedPrompt(prompt) },
                    )
                }
                if (onNewSavedPrompt != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onNewSavedPrompt)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.wltw_new_saved_prompt),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPromptRow(
    prompt: QuickReply,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val actionsLabel = stringResource(R.string.wltw_saved_prompt_actions)
    val editLabel = stringResource(R.string.mobile_edit_5301648d)
    val deleteLabel = stringResource(R.string.mobile_delete_f6fdbe48)
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .combinedClickable(
                    role = Role.Button,
                    onClick = onSelect,
                    onLongClickLabel = actionsLabel,
                    onLongClick = { menuOpen = true },
                )
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(editLabel) {
                            onEdit()
                            true
                        },
                        CustomAccessibilityAction(deleteLabel) {
                            onDelete()
                            true
                        },
                    )
                }
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(quickReplyGlyph(prompt.icon), fontSize = 14.sp, color = secondaryTint)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = prompt.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = prompt.prompt,
                    fontSize = 11.sp,
                    color = secondaryTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TouchTarget(
                onClick = { menuOpen = true },
                size = 40.dp,
                contentDescription = actionsLabel,
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = null,
                    tint = secondaryTint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(editLabel) },
                onClick = {
                    menuOpen = false
                    onEdit()
                },
            )
            DropdownMenuItem(
                text = { Text(deleteLabel) },
                onClick = {
                    menuOpen = false
                    onDelete()
                },
            )
        }
    }
}

/** WLTW fork: which saved prompts the / menu lists for a draft, and how the list is edited. */
object SavedPrompts {
    /** Like [SlashCommands.matching]: what follows the `/` filters title and text; a lone `/` lists all. */
    fun matching(prompts: List<QuickReply>, draft: String): List<QuickReply> {
        if (!draft.startsWith("/") || draft.length <= 1) return prompts
        val query = draft.drop(1).lowercase()
        return prompts.filter { it.title.lowercase().contains(query) || it.prompt.lowercase().contains(query) }
    }

    /** Drop the prompt with this id. An unknown id leaves the list unchanged. */
    fun remove(prompts: List<QuickReply>, id: String): List<QuickReply> =
        prompts.filterNot { it.id == id }

    /**
     * Replace the prompt that shares [updated]'s id, keeping its place in the
     * list. An unknown id leaves the list unchanged.
     */
    fun replace(prompts: List<QuickReply>, updated: QuickReply): List<QuickReply> {
        if (prompts.none { it.id == updated.id }) return prompts
        return prompts.map { if (it.id == updated.id) updated else it }
    }
}

private val SAVED_PROMPTS_MAX_HEIGHT = 220.dp

@Composable
private fun CommandCard(command: SlashCommand, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .width(COMMAND_CARD_WIDTH)
            .heightIn(min = COMMAND_CARD_HEIGHT)
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button, onClick = onSelect),
    ) {
        // The rail is the card's only ornament, and it is decoration: the title
        // beside it already says which command this is.
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accent(command.id)),
        )
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = command.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = localizedSlashCommandDescription(command.id),
                fontSize = 11.sp,
                color = secondaryTint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun localizedSlashCommandDescription(id: SlashCommandId): String = when (id) {
    SlashCommandId.COMPUTER -> stringResource(R.string.mobile_slash_computer_description)
    SlashCommandId.TASKS -> stringResource(R.string.mobile_slash_threads_description)
    SlashCommandId.DIFF -> stringResource(R.string.mobile_slash_diff_description)
    SlashCommandId.RETRY -> stringResource(R.string.mobile_slash_retry_description)
    SlashCommandId.STEER -> stringResource(R.string.mobile_slash_steer_description)
}

/**
 * Four standing prompts under an empty composer, each sent on the tap.
 *
 * `AssistChip` rather than a hand-rolled capsule: it is the Material control for
 * exactly this — a suggested action beside a text field — and it carries the
 * `Role.Button` semantics and the 48 dp touch expansion that a 32 dp pill drawn
 * by hand would not.
 *
 * [chips] carries no default. These are the reader's own quick replies, which the
 * composer always passes; a default of [PredictiveChips.ALL] would let a future
 * call site render the four factory ones instead — silently, and always wrongly.
 */
@Composable
fun PredictiveChipsRow(
    chips: List<PredictiveChip>,
    onSelect: (PredictiveChip) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        chips.forEach { chip ->
            AssistChip(
                onClick = { onSelect(chip) },
                label = { Text(chip.title, fontSize = 13.sp) },
                leadingIcon = chip.icon?.let { icon ->
                    { Text(quickReplyGlyph(icon), fontSize = 13.sp) }
                },
                border = AssistChipDefaults.assistChipBorder(enabled = true),
            )
        }
        Spacer(Modifier.width(4.dp))
    }
}

/**
 * Small platform-neutral marks for the icon choices stored with a reply.
 *
 * One table, drawn by the composer's chips and offered by `QuickRepliesEditor`:
 * a mark someone picks in Settings is the mark that appears above the composer
 * because it is literally the same branch, not a copy that agrees today.
 */
internal fun quickReplyGlyph(icon: String): String = when (icon) {
    "next" -> "→"
    "diff" -> "±"
    "tests" -> "✓"
    "explain" -> "?"
    "build" -> "⌁"
    "bug" -> "!"
    "document" -> "▤"
    "terminal" -> ">_"
    "send" -> "↑"
    "search" -> "⌕"
    "history" -> "↶"
    "list" -> "☷"
    else -> "•"
}

private val HUD_RADIUS = 16.dp
private val COMMAND_CARD_WIDTH = 168.dp
private val COMMAND_CARD_HEIGHT = 62.dp

/** The five accents `CommandSkillHUDView` outlines its cards with. */
private fun accent(id: SlashCommandId): Color = when (id) {
    SlashCommandId.COMPUTER -> Color(0xFF38BDF8)
    SlashCommandId.TASKS -> Color(0xFFA855F7)
    SlashCommandId.DIFF -> Color(0xFF22C55E)
    SlashCommandId.RETRY -> Color(0xFFEAB308)
    SlashCommandId.STEER -> Color(0xFFF97316)
}
