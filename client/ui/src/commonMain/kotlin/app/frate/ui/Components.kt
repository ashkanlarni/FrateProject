package app.frate.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.frate.Artwork
import app.frate.AxisView
import app.frate.PostView
import app.frate.snapScore
import kotlin.math.abs

fun formatScore(value: Float): String {
    val tenths = kotlin.math.round(value * 10f).toInt().coerceIn(0, 50)
    return "${tenths / 10}.${tenths % 10}"
}

fun formatDelta(value: Float): String {
    val body = formatScore(abs(value))
    return when {
        value > 0.05f -> "+$body"
        value < -0.05f -> "−$body"
        else -> body
    }
}

fun statusLine(post: PostView): String = when {
    post.mine && !post.groupVisible -> "${post.ratingCount} of ${app.frate.REVEAL_AT} ratings"
    !post.viewerHasRated -> "Rate to reveal the group"
    !post.groupVisible -> "Your scores are in. The group shows at ${app.frate.REVEAL_AT}."
    else -> "${post.ratingCount} ratings"
}

fun Modifier.inset(): Modifier = padding(horizontal = ScreenInset)

@Composable
fun Quiet(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.CenterStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier.clickable(interaction, null, enabled = enabled, onClick = onClick),
        contentAlignment = contentAlignment,
        content = content,
    )
}

@Composable
fun Ink(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LocalFrateColors.current.ink,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    align: TextAlign? = null,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color, textAlign = align ?: TextAlign.Unspecified),
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun LineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    onSend: (() -> Unit)? = null,
) {
    val colors = LocalFrateColors.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.ink),
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(imeAction = if (onSend != null) ImeAction.Send else ImeAction.Default),
        keyboardActions = KeyboardActions(onSend = { onSend?.invoke() }),
        decorationBox = { inner ->
            Column {
                Box(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    if (value.isEmpty()) Ink(placeholder, style, color = colors.mute)
                    inner()
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.line))
            }
        },
    )
}

@Composable
fun InkButton(text: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalFrateColors.current
    Quiet(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(48.dp).background(
            if (enabled) colors.ink else colors.line,
            RoundedCornerShape(14.dp),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Ink(text, FrateType.meta, color = if (enabled) colors.paper else colors.mute)
    }
}

@Composable
fun ArtworkView(
    artwork: Artwork,
    photos: Map<String, ImageBitmap>,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFrateColors.current
    Box(modifier.clipToBounds().semantics { contentDescription = "Photograph" }) {
        when (artwork) {
            is Artwork.Study -> Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(artwork.top))
                val split = size.height * artwork.horizon
                drawRect(
                    Color(artwork.bottom),
                    topLeft = Offset(0f, split),
                    size = Size(size.width, size.height - split),
                )
                val barWidth = size.width * 0.16f
                val barHeight = size.height * 0.26f
                drawRect(
                    Color(artwork.accent),
                    topLeft = Offset(size.width * 0.64f, split - barHeight),
                    size = Size(barWidth, barHeight),
                )
            }
            is Artwork.Upload -> {
                val bitmap = photos[artwork.id]
                if (bitmap != null) {
                    Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Box(Modifier.fillMaxSize().background(colors.paper2))
                }
            }
        }
    }
}

@Composable
fun AxisRing(axis: AxisView, groupVisible: Boolean, diameter: Dp, showSpread: Boolean) {
    val colors = LocalFrateColors.current
    val value = if (groupVisible) axis.average else axis.mine
    val emphasize = !groupVisible && value != null
    val color = if (emphasize) colors.accent else colors.ink
    Column(
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = when {
                value == null -> "${axis.label}, hidden"
                emphasize -> "${axis.label}, your score ${formatScore(value)}"
                else -> "${axis.label}, ${formatScore(value)}"
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
            RingArc(value = value, color = color, track = colors.line)
            if (value != null) Ink(formatScore(value), FrateType.number, color = color)
        }
        Spacer(Modifier.height(6.dp))
        Ink(axis.label, FrateType.small, color = colors.mute, align = TextAlign.Center, maxLines = 2)
        val low = axis.low
        val high = axis.high
        val mine = axis.mine
        if (showSpread && low != null && high != null && low != high) {
            Spacer(Modifier.height(2.dp))
            Ink("${formatScore(low)}–${formatScore(high)}", FrateType.small, color = colors.mute, align = TextAlign.Center)
        }
        if (showSpread && groupVisible && mine != null) {
            Spacer(Modifier.height(2.dp))
            Ink("You ${formatScore(mine)}", FrateType.small, color = colors.accent, align = TextAlign.Center)
        }
    }
}

@Composable
private fun RingArc(value: Float?, color: Color, track: Color) {
    val target = if (value != null && value > 0f) value / 5f else 0f
    val sweep by animateFloatAsState(target, tween(360))
    Canvas(Modifier.fillMaxSize().padding(2.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawArc(color = track, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
        if (value != null && sweep > 0f) {
            drawArc(color = color, startAngle = -90f, sweepAngle = 360f * sweep, useCenter = false, style = stroke)
        }
    }
}

@Composable
fun AxisSlider(label: String, value: Float?, onChange: (Float) -> Unit) {
    val colors = LocalFrateColors.current
    val haptic = LocalHapticFeedback.current
    var live by remember { mutableStateOf<Float?>(null) }
    val shown = live ?: value
    val commit = rememberUpdatedState<(Float) -> Unit> { raw ->
        live = null
        onChange(snapScore(raw))
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    val move = rememberUpdatedState<(Float) -> Unit> { live = it }
    val cancel = rememberUpdatedState<() -> Unit> { live = null }
    Column(
        Modifier.fillMaxWidth().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                var dragging: Boolean? = null
                fun at(x: Float) = (x / size.width.coerceAtLeast(1).toFloat() * 5f).coerceIn(0f, 5f)
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        if (dragging != false) commit.value(at(change.position.x)) else cancel.value()
                        break
                    }
                    if (dragging == null) {
                        val dx = change.position.x - down.position.x
                        val dy = change.position.y - down.position.y
                        if (abs(dx) > 6f || abs(dy) > 6f) dragging = abs(dx) > abs(dy)
                    }
                    if (dragging == true) {
                        change.consume()
                        move.value(at(change.position.x))
                    } else if (dragging == false) {
                        cancel.value()
                        break
                    }
                }
            }
        },
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Ink(label, FrateType.body)
            Ink(shown?.let { formatScore(it) } ?: "—", FrateType.number, color = if (shown == null) colors.mute else colors.ink)
        }
        Spacer(Modifier.height(10.dp))
        Canvas(Modifier.fillMaxWidth().height(20.dp)) {
            val y = size.height / 2f
            drawLine(colors.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
            if (shown != null) {
                val x = size.width * (shown / 5f)
                drawCircle(colors.ink, radius = 6.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}

@Composable
fun PostCard(
    post: PostView,
    photos: Map<String, ImageBitmap>,
    onOpen: (() -> Unit)?,
    onAuthor: () -> Unit,
) {
    val colors = LocalFrateColors.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.inset().fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Quiet(onAuthor) { Ink(post.authorName, FrateType.body) }
            Ink(post.createdLabel, FrateType.meta, color = colors.mute)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.inset(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Ink(post.category.title.uppercase(), FrateType.label, color = colors.mute)
            if (post.promptId != null) Ink("THIS WEEK", FrateType.label, color = colors.accent)
        }
        Spacer(Modifier.height(10.dp))
        val frame = Modifier.fillMaxWidth().aspectRatio(4f / 5f)
        if (onOpen != null) {
            Quiet(onOpen, modifier = frame) {
                ArtworkView(post.artwork, photos, Modifier.fillMaxSize())
            }
        } else {
            ArtworkView(post.artwork, photos, frame)
        }
        if (post.focusAxisLabel != null) {
            Spacer(Modifier.height(12.dp))
            Ink("Asking about ${post.focusAxisLabel}", FrateType.meta, Modifier.inset(), color = colors.mute)
        }
        Spacer(Modifier.height(14.dp))
        RingRow(post, diameter = 52.dp, showSpread = false, modifier = Modifier.inset())
        if (post.caption.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Ink(post.caption, FrateType.caption, Modifier.inset(), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun RingRow(post: PostView, diameter: Dp, showSpread: Boolean, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        post.axes.forEach { axis ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                AxisRing(axis, post.groupVisible, diameter, showSpread)
            }
        }
    }
}

@Composable
fun BottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    val colors = LocalFrateColors.current
    val items = listOf(Screen.Feed to "Feed", Screen.Search to "Search", Screen.Upload to "Post", Screen.You to "You")
    Column(Modifier.fillMaxWidth().background(colors.paper).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.line))
        Row(
            Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (screen, label) ->
                val selected = current == screen
                Quiet(onClick = { onSelect(screen) }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(4.dp).background(if (selected) colors.ink else Color.Transparent, RoundedCornerShape(2.dp)))
                        Spacer(Modifier.height(6.dp))
                        Ink(label, FrateType.meta, color = if (selected) colors.ink else colors.mute)
                    }
                }
            }
        }
    }
}
