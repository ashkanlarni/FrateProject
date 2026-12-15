package app.frate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import app.frate.Artwork
import app.frate.AxisView
import app.frate.Category
import app.frate.Draft
import app.frate.Exif
import app.frate.PostView

private val studies = listOf(
    Artwork.Study(0xFF1E2430, 0xFFC46A45, 0.62f, 0xFF0E1218),
    Artwork.Study(0xFFE7E1D6, 0xFFB7C3C9, 0.72f, 0xFF1A1916),
    Artwork.Study(0xFF7A2E24, 0xFF1A1916, 0.78f, 0xFFE6D7C3),
    Artwork.Study(0xFFD5D8DC, 0xFF8E9794, 0.55f, 0xFFF4F1EC),
    Artwork.Study(0xFF0E1218, 0xFF243044, 0.70f, 0xFFD7B15E),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UploadScreen(store: FrateStore) {
    val colors = LocalFrateColors.current
    val prompt = store.prompt()
    val me = store.profile(store.viewerId())
    var caption by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.Photography) }
    var focus by remember { mutableStateOf<String?>(null) }
    var inPrompt by remember { mutableStateOf(false) }
    var study by remember { mutableStateOf<Artwork.Study?>(null) }
    var uploadId by remember { mutableStateOf<String?>(null) }
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var exposure by remember { mutableStateOf(false) }
    var focal by remember { mutableStateOf("") }
    var aperture by remember { mutableStateOf("") }
    var shutter by remember { mutableStateOf("") }
    var iso by remember { mutableStateOf("") }
    val artwork: Artwork? = when {
        bitmap != null && uploadId != null -> Artwork.Upload(uploadId!!)
        study != null -> study
        else -> null
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
        Ink("New", FrateType.title, Modifier.inset().padding(top = 28.dp))
        Spacer(Modifier.height(18.dp))
        if (artwork == null) {
            Quiet(
                onClick = {
                    val picked = store.pickPhoto() ?: return@Quiet
                    uploadId = store.newImageId()
                    bitmap = picked
                    study = null
                },
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f).background(colors.paper2),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Ink("Choose a photo", FrateType.body, color = colors.mute)
            }
        } else {
            Quiet(
                onClick = {
                    val picked = store.pickPhoto() ?: return@Quiet
                    uploadId = store.newImageId()
                    bitmap = picked
                    study = null
                },
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f),
            ) {
                val photos = if (bitmap != null && uploadId != null) mapOf(uploadId!! to bitmap!!) else emptyMap()
                ArtworkView(artwork, photos, Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.inset(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            studies.forEach { item ->
                Quiet(
                    onClick = {
                        study = item
                        bitmap = null
                        uploadId = null
                    },
                    modifier = Modifier.size(48.dp).border(1.dp, if (study == item) colors.ink else colors.line),
                ) {
                    ArtworkView(item, emptyMap(), Modifier.fillMaxSize())
                }
            }
        }
        Column(Modifier.inset().padding(top = 28.dp)) {
            Ink("CATEGORY", FrateType.label, color = colors.mute)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Category.entries.forEach { item ->
                    Quiet(onClick = {
                        category = item
                        if (focus != null && item.axes.none { it.key == focus }) focus = null
                        if (item != Category.Photography) exposure = false
                    }) {
                        Ink(item.title, FrateType.body, color = if (category == item) colors.ink else colors.mute)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Ink("ASK ABOUT", FrateType.label, color = colors.mute)
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                category.axes.forEach { axis ->
                    Quiet(onClick = { focus = if (focus == axis.key) null else axis.key }) {
                        Ink(axis.label, FrateType.body, color = if (focus == axis.key) colors.accent else colors.mute)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Ink("CAPTION", FrateType.label, color = colors.mute)
            Spacer(Modifier.height(12.dp))
            LineField(caption, { caption = it }, "What should they look at?", FrateType.body, singleLine = false)
            Spacer(Modifier.height(20.dp))
            Quiet(onClick = { inPrompt = !inPrompt }) {
                Ink(
                    if (inPrompt) "Added to ${prompt.title}" else "Add to ${prompt.title}",
                    FrateType.body,
                    color = if (inPrompt) colors.accent else colors.mute,
                )
            }
            if (category == Category.Photography) {
                Spacer(Modifier.height(16.dp))
                Quiet(onClick = { exposure = !exposure }) {
                    Ink(if (exposure) "Hide exposure" else "Add exposure", FrateType.body, color = colors.mute)
                }
                if (exposure) {
                    Spacer(Modifier.height(12.dp))
                    LineField(focal, { focal = it }, "50mm", FrateType.body)
                    Spacer(Modifier.height(10.dp))
                    LineField(aperture, { aperture = it }, "f/2", FrateType.body)
                    Spacer(Modifier.height(10.dp))
                    LineField(shutter, { shutter = it }, "1/200", FrateType.body)
                    Spacer(Modifier.height(10.dp))
                    LineField(iso, { iso = it }, "ISO 400", FrateType.body)
                }
            }
            if (artwork != null) {
                Spacer(Modifier.height(32.dp))
                Ink("PREVIEW", FrateType.label, color = colors.mute)
                Spacer(Modifier.height(16.dp))
            }
        }
        if (artwork != null) {
            PostCard(
                post = preview(me.person.name, me.person.id, caption, category, focus, artwork, inPrompt, prompt.id),
                photos = if (bitmap != null && uploadId != null) mapOf(uploadId!! to bitmap!!) else emptyMap(),
                onOpen = null,
                onAuthor = {},
            )
            Spacer(Modifier.height(24.dp))
            InkButton(
                text = "Post",
                enabled = true,
                onClick = {
                    store.publish(
                        Draft(
                            caption = caption,
                            category = category,
                            focusAxis = focus,
                            artwork = artwork,
                            exif = Exif(focal, aperture, shutter, iso),
                            inPrompt = inPrompt,
                        ),
                        bitmap,
                    )
                },
                modifier = Modifier.inset(),
            )
        }
    }
}

private fun preview(
    name: String,
    authorId: String,
    caption: String,
    category: Category,
    focus: String?,
    artwork: Artwork,
    inPrompt: Boolean,
    promptId: String,
): PostView {
    return PostView(
        id = "preview",
        authorId = authorId,
        authorName = name,
        mine = true,
        caption = caption.trim(),
        category = category,
        focusAxisLabel = focus?.let { key -> category.axes.find { it.key == key }?.label },
        artwork = artwork,
        exifLine = null,
        revisionOf = null,
        promptId = if (inPrompt) promptId else null,
        createdLabel = "Now",
        order = 0,
        ratingCount = 0,
        viewerHasRated = false,
        groupVisible = false,
        canNote = false,
        axes = category.axes.map { AxisView(it.key, it.label, null, null, null, null) },
        comments = emptyList(),
    )
}
