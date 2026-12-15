package app.frate.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.frate.PostView

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostScreen(store: FrateStore, id: String) {
    val colors = LocalFrateColors.current
    val post = store.post(id)
    val haptic = LocalHapticFeedback.current
    val initial = post.axes.mapNotNull { axis -> axis.mine?.let { axis.key to it } }.toMap()
    var draft by remember(post.id, post.viewerHasRated) { mutableStateOf(initial) }
    var note by remember(post.id) { mutableStateOf("") }
    var noteAxis by remember(post.id) { mutableStateOf<String?>(null) }
    var details by remember(post.id) { mutableStateOf(false) }
    val ready = post.axes.all { draft[it.key] != null }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Quiet({ store.back() }, modifier = Modifier.inset().padding(top = 18.dp, bottom = 12.dp)) {
            Ink("Back", FrateType.meta)
        }
        ArtworkView(post.artwork, store.photos, Modifier.fillMaxWidth().aspectRatio(4f / 5f))
        Column(Modifier.inset().padding(top = 18.dp, bottom = 36.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Quiet({ store.open(Screen.Profile(post.authorId)) }) { Ink(post.authorName, FrateType.body) }
                Ink(post.createdLabel, FrateType.meta, color = colors.mute)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Ink(post.category.title.uppercase(), FrateType.label, color = colors.mute)
                if (post.promptId != null) Ink("THIS WEEK", FrateType.label, color = colors.accent)
            }
            if (post.caption.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Ink(post.caption, FrateType.caption)
            }
            if (post.focusAxisLabel != null) {
                Spacer(Modifier.height(8.dp))
                Ink("Asking about ${post.focusAxisLabel}", FrateType.meta, color = colors.mute)
            }
            Spacer(Modifier.height(22.dp))
            RingRow(post, diameter = 64.dp, showSpread = true)
            Spacer(Modifier.height(12.dp))
            Ink(statusLine(post), FrateType.meta, color = colors.mute)
            if (!post.mine) {
                Spacer(Modifier.height(28.dp))
                post.axes.forEach { axis ->
                    AxisSlider(axis.label, draft[axis.key]) { score -> draft = draft + (axis.key to score) }
                    Spacer(Modifier.height(18.dp))
                }
                InkButton(
                    text = if (post.viewerHasRated) "Update" else "Submit",
                    enabled = ready,
                    onClick = {
                        val scores = post.axes.mapNotNull { axis -> draft[axis.key]?.let { axis.key to it } }.toMap()
                        if (scores.size == post.axes.size) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            store.rate(post.id, scores)
                        }
                    },
                )
            }
            val exposure = post.exifLine
            if (exposure != null) {
                Spacer(Modifier.height(22.dp))
                Quiet({ details = !details }) {
                    Ink(if (details) exposure else "Details", FrateType.meta, color = colors.mute)
                }
            }
            val earlierId = post.revisionOf
            if (earlierId != null) {
                val earlier = store.post(earlierId)
                Spacer(Modifier.height(28.dp))
                Quiet({ store.open(Screen.Post(earlier.id)) }) { Ink("Earlier version", FrateType.body) }
                Spacer(Modifier.height(10.dp))
                if (post.groupVisible && earlier.groupVisible) {
                    Compare(post, earlier)
                } else {
                    Ink("The comparison stays closed until both versions can be seen.", FrateType.meta, color = colors.mute)
                }
            }
            Spacer(Modifier.height(32.dp))
            Ink("NOTES", FrateType.label, color = colors.mute)
            Spacer(Modifier.height(12.dp))
            if (!post.canNote) {
                Ink("Notes open after you rate.", FrateType.meta, color = colors.mute)
            } else {
                post.comments.forEach { comment ->
                    Ink(comment.authorName, FrateType.meta)
                    val axisLabel = comment.axisLabel
                    if (axisLabel != null) {
                        Spacer(Modifier.height(2.dp))
                        Ink(axisLabel, FrateType.small, color = colors.accent)
                    }
                    Spacer(Modifier.height(4.dp))
                    Ink(comment.body, FrateType.caption)
                    Spacer(Modifier.height(16.dp))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Quiet({ noteAxis = null }) {
                        Ink("Note", FrateType.meta, color = if (noteAxis == null) colors.ink else colors.mute)
                    }
                    post.axes.forEach { axis ->
                        Quiet({ noteAxis = axis.key }) {
                            Ink(axis.label, FrateType.meta, color = if (noteAxis == axis.key) colors.accent else colors.mute)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LineField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "A note on the work",
                    style = FrateType.body,
                    singleLine = false,
                    onSend = {
                        if (note.isNotBlank()) {
                            store.comment(post.id, note, noteAxis)
                            note = ""
                        }
                    },
                )
                Spacer(Modifier.height(12.dp))
                Quiet(
                    onClick = {
                        if (note.isNotBlank()) {
                            store.comment(post.id, note, noteAxis)
                            note = ""
                        }
                    },
                    enabled = note.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Ink("Send", FrateType.meta, color = if (note.isNotBlank()) colors.ink else colors.mute, align = TextAlign.End)
                }
            }
        }
    }
}

@Composable
private fun Compare(current: PostView, earlier: PostView) {
    val colors = LocalFrateColors.current
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Spacer(Modifier.weight(1.4f))
        Ink("This", FrateType.small, Modifier.weight(1f), color = colors.mute, align = TextAlign.End)
        Ink("Earlier", FrateType.small, Modifier.weight(1f), color = colors.mute, align = TextAlign.End)
    }
    current.axes.forEach { axis ->
        val other = earlier.axes.find { it.key == axis.key }?.average
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            Ink(axis.label, FrateType.meta, Modifier.weight(1.4f))
            Ink(axis.average?.let { formatScore(it) } ?: "—", FrateType.meta, Modifier.weight(1f), align = TextAlign.End)
            Ink(other?.let { formatScore(it) } ?: "—", FrateType.meta, Modifier.weight(1f), align = TextAlign.End)
        }
    }
}
