package com.ahaverty.assist

import android.content.Context
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TAU = 6.2831855f
private val Violet = Color(0xFF8B7CFF)
private val Blue = Color(0xFF4F7CFF)
private val Cyan = Color(0xFF7DF3FF)
private val Ink = Color(0xFF12152B)

/** Nova, the little robot: breathes at rest, widens its eyes with your voice, looks around while thinking, talks. */
@Composable
fun NovaBot(phase: Phase, level: Float, modifier: Modifier = Modifier, headOnly: Boolean = false) {
    val tr = rememberInfiniteTransition(label = "nova")
    val t by tr.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    val lv by animateFloatAsState(level, tween(90), label = "lv")
    Canvas(modifier) { drawNova(t, phase, lv, headOnly) }
}

private fun DrawScope.glow(center: Offset, radius: Float, color: Color, alpha: Float) {
    val a = alpha.coerceIn(0f, 1f)
    drawCircle(
        Brush.radialGradient(listOf(color.copy(alpha = a), color.copy(alpha = a * 0.35f), Color.Transparent), center = center, radius = radius),
        radius = radius, center = center, blendMode = BlendMode.Plus,
    )
}

private fun DrawScope.drawNova(t: Float, phase: Phase, level: Float, headOnly: Boolean) {
    val s = minOf(size.width, size.height)
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    val cx = ox + s / 2f
    val spin = t * TAU
    val bob = sin(spin) * s * 0.018f
    val active = phase != Phase.Idle
    val haloA = when (phase) {
        Phase.Listening -> 0.25f + level * 0.5f
        Phase.Thinking -> 0.28f + 0.12f * sin(spin * 2f)
        Phase.Speaking -> 0.3f + 0.12f * sin(spin * 3f)
        Phase.Idle -> 0.14f
    }.coerceIn(0f, 0.9f)
    val hc = Offset(cx, oy + s * 0.5f)
    glow(hc, s * 0.64f, Cyan, haloA)
    glow(hc, s * 0.46f, Violet, haloA * 0.6f)

    if (phase == Phase.Listening || phase == Phase.Speaking) {
        for (i in 0 until 3) {
            val q = (t * (if (phase == Phase.Speaking) 2f else 1f) + i / 3f) % 1f
            val a = (1f - q) * (if (phase == Phase.Listening) 0.25f + level * 0.4f else 0.25f)
            drawCircle(Cyan.copy(alpha = a.coerceIn(0f, 1f)), s * (0.3f + 0.3f * q), hc, style = Stroke(s * 0.008f))
        }
    }

    val hw = if (headOnly) s * 0.82f else s * 0.58f
    val hh = if (headOnly) s * 0.62f else s * 0.42f
    val left = cx - hw / 2f
    val top = oy + (if (headOnly) s * 0.22f else s * 0.2f) + bob
    val corner = CornerRadius(hh * 0.34f)

    if (!headOnly) {
        val gy = oy + s * 0.945f
        drawOval(
            Brush.radialGradient(listOf(Cyan.copy(alpha = 0.32f + 0.08f * sin(spin)), Color.Transparent), center = Offset(cx, gy + s * 0.02f), radius = s * 0.22f),
            Offset(cx - s * 0.22f, gy), Size(s * 0.44f, s * 0.04f),
        )
        val sw = s * 0.26f * (1f - 0.1f * sin(spin))
        drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - sw / 2f, gy + s * 0.004f), Size(sw, s * 0.03f))
    }

    val tipY = top - s * (if (headOnly) 0.12f else 0.1f)
    drawLine(Violet, Offset(cx, top), Offset(cx, tipY), strokeWidth = s * 0.025f, cap = StrokeCap.Round)
    val beat = when (phase) {
        Phase.Thinking -> 0.5f + 0.5f * sin(spin * 4f)
        Phase.Listening -> 0.6f + level * 0.4f
        else -> 0.75f
    }
    glow(Offset(cx, tipY), s * 0.14f, Cyan, beat * 0.8f)
    drawCircle(Cyan.copy(alpha = beat.coerceIn(0f, 1f)), s * (0.035f + 0.02f * beat), Offset(cx, tipY))
    drawCircle(Color.White.copy(alpha = 0.8f), s * 0.012f, Offset(cx - s * 0.01f, tipY - s * 0.01f))

    for (side in listOf(-1f, 1f)) {
        val ear = Offset(cx + side * (hw / 2f + hh * 0.02f), top + hh * 0.5f)
        drawCircle(Blue, hh * 0.13f, ear)
        drawCircle(Color.White.copy(alpha = 0.25f), hh * 0.04f, Offset(ear.x - side * hh * 0.02f, ear.y - hh * 0.05f))
    }

    for (i in 3 downTo 1) {
        drawRoundRect(
            Color.Black.copy(alpha = 0.05f),
            Offset(left - i * s * 0.008f, top + s * 0.03f - i * s * 0.004f),
            Size(hw + i * s * 0.016f, hh + i * s * 0.016f), CornerRadius(hh * 0.34f + i * s * 0.008f),
        )
    }
    drawRoundRect(Brush.verticalGradient(listOf(Violet, Blue), startY = top, endY = top + hh), Offset(left, top), Size(hw, hh), corner)
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)), startY = top + hh * 0.5f, endY = top + hh),
        Offset(left, top + hh * 0.5f), Size(hw, hh * 0.5f), CornerRadius(hh * 0.34f),
    )
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.38f), Color.Transparent), startY = top, endY = top + hh * 0.5f),
        Offset(left + hw * 0.06f, top + hh * 0.04f), Size(hw * 0.88f, hh * 0.42f), CornerRadius(hh * 0.3f),
    )
    drawRoundRect(Color.White.copy(alpha = 0.3f), Offset(left, top), Size(hw, hh), corner, style = Stroke(s * 0.01f))

    val plate = Offset(left + hw * 0.09f, top + hh * 0.13f)
    val plateSize = Size(hw * 0.82f, hh * 0.64f)
    drawRoundRect(Ink, plate, plateSize, CornerRadius(hh * 0.24f))
    drawRoundRect(Cyan.copy(alpha = 0.16f), plate, plateSize, CornerRadius(hh * 0.24f), style = Stroke(s * 0.008f))

    val eyeY = top + hh * 0.43f
    glow(Offset(cx, eyeY), hw * 0.55f, Cyan, 0.10f + level * 0.12f)
    val look = if (phase == Phase.Thinking) sin(spin * 2f) * hw * 0.06f else 0f
    val blinkPos = (t - 0.62f) / 0.05f
    val open = if (blinkPos in 0f..1f) 1f - sin(blinkPos * 3.1415927f) * 0.9f else 1f
    val grow = if (phase == Phase.Listening) 1f + level * 0.45f else 1f
    val ew = hw * 0.075f
    val eh = hh * 0.12f * open * grow
    for (side in listOf(-1f, 1f)) {
        val ex = cx + side * hw * 0.2f + look
        glow(Offset(ex, eyeY), ew * 5.5f, Cyan, 0.55f)
        drawRoundRect(Cyan, Offset(ex - ew, eyeY - eh), Size(ew * 2f, eh * 2f), CornerRadius(ew))
        drawCircle(Color.White.copy(alpha = 0.9f * open), ew * 0.3f, Offset(ex - ew * 0.3f, eyeY - eh * 0.45f))
    }

    val mouthY = top + hh * 0.66f
    when (phase) {
        Phase.Speaking -> {
            val w = hw * (0.12f + 0.12f * abs(sin(spin * 5f)))
            val h = hh * (0.04f + 0.07f * abs(sin(spin * 3f + 1f)))
            glow(Offset(cx, mouthY), w, Cyan, 0.4f)
            drawRoundRect(Cyan, Offset(cx - w / 2f, mouthY - h / 2f), Size(w, h), CornerRadius(h / 2f))
        }
        Phase.Listening -> {
            glow(Offset(cx, mouthY), hh * 0.18f, Cyan, 0.35f)
            drawCircle(Cyan.copy(alpha = 0.9f), hh * (0.035f + 0.05f * level), Offset(cx, mouthY))
        }
        else -> drawArc(
            Cyan.copy(alpha = 0.85f), 20f, 140f, false,
            Offset(cx - hw * 0.09f, mouthY - hh * 0.07f), Size(hw * 0.18f, hh * 0.12f),
            style = Stroke(s * 0.012f, cap = StrokeCap.Round),
        )
    }

    if (phase == Phase.Thinking) {
        for (i in 0 until 3) {
            val ang = spin * 1.5f + i * TAU / 3f
            val p = Offset(cx + cos(ang) * hw * 0.62f, top + hh * 0.5f + sin(ang) * hh * 0.66f)
            glow(p, s * 0.07f, Cyan, 0.9f)
            drawCircle(Color.White, s * 0.011f, p)
        }
    }

    if (!headOnly) {
        val bw = s * 0.34f
        val bh = s * 0.24f
        val by = top + hh + s * 0.03f
        val bodyCorner = CornerRadius(bh * 0.4f)
        drawRoundRect(Color.Black.copy(alpha = 0.08f), Offset(cx - bw / 2f - s * 0.006f, by + s * 0.015f), Size(bw + s * 0.012f, bh + s * 0.008f), bodyCorner)
        drawRoundRect(Brush.verticalGradient(listOf(Blue, Violet.copy(alpha = 0.85f)), startY = by, endY = by + bh), Offset(cx - bw / 2f, by), Size(bw, bh), bodyCorner)
        drawRoundRect(
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.3f), Color.Transparent), startY = by, endY = by + bh * 0.5f),
            Offset(cx - bw * 0.44f, by + bh * 0.05f), Size(bw * 0.88f, bh * 0.4f), CornerRadius(bh * 0.3f),
        )
        drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(cx - bw / 2f, by), Size(bw, bh), bodyCorner, style = Stroke(s * 0.008f))
        val core = 1f + 0.18f * sin(spin * (if (active) 3f else 1f))
        val coreC = Offset(cx, by + bh * 0.48f)
        glow(coreC, s * 0.16f * core, Cyan, 0.8f)
        drawCircle(Ink.copy(alpha = 0.55f), s * 0.06f, coreC)
        drawCircle(Cyan, s * 0.035f * core, coreC)
        drawArc(
            Cyan.copy(alpha = 0.9f), t * 360f * (if (active) 2f else 0.5f), 110f, false,
            Offset(coreC.x - s * 0.06f, coreC.y - s * 0.06f), Size(s * 0.12f, s * 0.12f),
            style = Stroke(s * 0.01f, cap = StrokeCap.Round),
        )
        for (side in listOf(-1f, 1f)) {
            val arm = Offset(cx + side * (bw / 2f + s * 0.05f), by + bh * 0.4f + sin(spin + side) * s * 0.015f)
            drawCircle(Violet, s * 0.042f, arm)
            drawCircle(Color.White.copy(alpha = 0.3f), s * 0.013f, Offset(arm.x - s * 0.012f, arm.y - s * 0.014f))
        }
    }
}

private fun tintOf(s: Satellite): Color = when (s.kind) {
    SatKind.LIGHT -> when (s.on) { true -> Color(0xFFFFC857); false -> Color(0xFF6B7280); null -> Color(0xFFFFD98A) }
    SatKind.TV -> if (s.on == false) Color(0xFF6B7280) else Color(0xFF4F9DFF)
    SatKind.AGENT -> Color(0xFFB48CFF)
    SatKind.CLIMATE -> Color(0xFFFF8A65)
    SatKind.LOCK -> Color(0xFF66D9A0)
    SatKind.SPEAKER -> Color(0xFFEC6FD1)
    SatKind.HOME -> Cyan
}

private fun iconOf(k: SatKind): ImageVector = when (k) {
    SatKind.LIGHT -> Icons.Filled.Lightbulb
    SatKind.TV -> Icons.Filled.Tv
    SatKind.AGENT -> Icons.Filled.SmartToy
    SatKind.CLIMATE -> Icons.Filled.Thermostat
    SatKind.LOCK -> Icons.Filled.Lock
    SatKind.SPEAKER -> Icons.Filled.Speaker
    SatKind.HOME -> Icons.Filled.Home
}

/** One planet: it rises from behind Nova, circles it (passing behind, then in front), and glows with what it does. */
@Composable
private fun Planet(sat: Satellite, angle: Float, front: Boolean) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 120f)) }
    val e = enter.value
    val a = angle + (sat.key.hashCode() and 0x3FF) / 1024f * TAU
    val depth = sin(a)
    val inFront = depth >= 0f && e > 0.6f
    if (inFront != front) return
    val x = cos(a) * 96f * e
    val y = sin(a) * 26f * e - 4f
    val near = (depth + 1f) / 2f
    val sc = (0.72f + 0.28f * near) * e.coerceIn(0f, 1.15f)
    val al = (0.55f + 0.45f * near) * e.coerceIn(0f, 1f)
    val tint = tintOf(sat)
    val pulse = 0.5f + 0.5f * sin(angle * 3f)
    val flicker = abs(sin(angle * 9f) * sin(angle * 4f))
    val glow = when {
        sat.kind == SatKind.LIGHT && sat.on == true -> 0.35f + 0.3f * pulse
        sat.kind == SatKind.TV && sat.on != false -> 0.3f + 0.3f * flicker
        sat.on == false -> 0.05f
        else -> 0.25f + 0.15f * pulse
    }
    Box(
        Modifier
            .offset { IntOffset(x.dp.roundToPx(), y.dp.roundToPx()) }
            .size(36.dp)
            .graphicsLayer { scaleX = sc; scaleY = sc; alpha = al },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val r = size.minDimension / 2f
            val c = Offset(r, r)
            drawCircle(
                Brush.radialGradient(listOf(tint.copy(alpha = glow), tint.copy(alpha = glow * 0.3f), Color.Transparent), center = c, radius = r * 2.6f),
                radius = r * 2.6f, center = c, blendMode = BlendMode.Plus,
            )
            drawCircle(
                Brush.radialGradient(listOf(lerp(tint, Color.White, 0.5f), tint, lerp(tint, Color.Black, 0.45f)), center = Offset(r * 0.65f, r * 0.6f), radius = r * 1.5f),
                radius = r * 0.92f, center = c,
            )
            drawCircle(
                Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)), center = Offset(r * 0.6f, r * 0.55f), radius = r * 1.6f),
                radius = r * 0.92f, center = c,
            )
            drawCircle(tint.copy(alpha = 0.6f), r * 0.92f, c, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.22f), r * 0.86f, c, style = Stroke(1.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.65f), r * 0.13f, Offset(r * 0.58f, r * 0.5f))
            if (sat.kind == SatKind.LIGHT && sat.on == true) {
                for (i in 0 until 8) {
                    val ang = i * TAU / 8f + angle * 0.5f
                    val r0 = r * 1.15f
                    val r1 = r * (1.35f + 0.25f * pulse)
                    drawLine(
                        tint.copy(alpha = 0.8f),
                        Offset(c.x + cos(ang) * r0, c.y + sin(ang) * r0),
                        Offset(c.x + cos(ang) * r1, c.y + sin(ang) * r1),
                        strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                    )
                }
            }
            if (sat.kind == SatKind.TV && sat.on != false) {
                drawCircle(Color.White.copy(alpha = 0.10f + 0.12f * flicker), r * 0.92f, c)
            }
        }
        Icon(iconOf(sat.kind), contentDescription = sat.label, tint = Color.White, modifier = Modifier.size(18.dp))
        if (front && sat.label.isNotBlank()) {
            Text(
                sat.label, fontSize = 9.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.wrapContentWidth(unbounded = true).offset(y = 28.dp),
            )
        }
    }
}

/** The robot's stage at the top of the panel: appears with a pop when the panel opens, stays while there is something to show. */
@Composable
fun NovaStage(phase: Phase, level: Float, showWhenEmpty: Boolean, hidden: Boolean, modifier: Modifier = Modifier) {
    val sats by NovaFx.satellites.collectAsState()
    var intro by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }
    LaunchedEffect(tick) {
        intro = true
        delay(2200)
        intro = false
    }
    val visible = !hidden && (intro || showWhenEmpty || phase != Phase.Idle || sats.isNotEmpty())
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + expandVertically(tween(320)),
        exit = fadeOut(tween(260)) + shrinkVertically(tween(320)),
    ) {
        NovaStageContent(phase, level, sats, modifier)
    }
}

@Composable
private fun NovaStageContent(phase: Phase, level: Float, sats: List<Satellite>, modifier: Modifier) {
    val tr = rememberInfiniteTransition(label = "orbit")
    val angle by tr.animateFloat(0f, TAU, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "angle")
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 170f)) }
    val ping = remember { Animatable(1f) }
    LaunchedEffect(sats.size) {
        if (sats.isNotEmpty()) {
            ping.snapTo(0f)
            ping.animateTo(1f, tween(800))
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { NovaFx.demo() },
        contentAlignment = Alignment.Center,
    ) {
        sats.forEach { s -> key(s.key) { Planet(s, angle, front = false) } }
        Canvas(Modifier.matchParentSize()) {
            if (sats.isNotEmpty()) {
                drawOval(
                    Cyan.copy(alpha = 0.10f),
                    Offset(center.x - 96.dp.toPx(), center.y - 30.dp.toPx()),
                    Size(192.dp.toPx(), 52.dp.toPx()),
                    style = Stroke(1.dp.toPx()),
                )
            }
            val p = ping.value
            if (p < 1f) {
                drawCircle(Cyan.copy(alpha = 0.5f * (1f - p)), radius = (40f + 70f * p).dp.toPx(), center = center, style = Stroke(2.dp.toPx()))
            }
        }
        NovaBot(
            phase, level,
            Modifier.size(112.dp).graphicsLayer {
                scaleX = pop.value; scaleY = pop.value; alpha = pop.value.coerceIn(0f, 1f)
            },
        )
        sats.forEach { s -> key(s.key) { Planet(s, angle, front = true) } }
    }
}

/** The robot's head and tiny planets, for the tab tucked into the screen edge. */
@Composable
private fun NovaMini() {
    val st by App.convo.state.collectAsState()
    val sats by NovaFx.satellites.collectAsState()
    val tr = rememberInfiniteTransition(label = "mini")
    val angle by tr.animateFloat(0f, TAU, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "a")
    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        NovaBot(st.phase, st.level, Modifier.size(32.dp), headOnly = true)
        sats.forEach { s ->
            val a = angle + (s.key.hashCode() and 0x3FF) / 1024f * TAU
            Box(
                Modifier
                    .offset { IntOffset((cos(a) * 16.dp.toPx()).roundToInt(), (sin(a) * 16.dp.toPx()).roundToInt()) }
                    .size(8.dp)
                    .background(tintOf(s), CircleShape),
            )
        }
    }
}

fun novaMini(context: Context): View = ComposeView(context).apply {
    setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
    setContent { NovaMini() }
}

/** Lets Compose live in a window added straight to the WindowManager (the edge tab), outside any activity. */
class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val registry = LifecycleRegistry(this)
    private val controller = SavedStateRegistryController.create(this)
    override val viewModelStore = ViewModelStore()
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry

    init {
        controller.performRestore(null)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun attachTo(v: View) {
        v.setViewTreeLifecycleOwner(this)
        v.setViewTreeSavedStateRegistryOwner(this)
        v.setViewTreeViewModelStoreOwner(this)
    }

    fun destroy() {
        registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        viewModelStore.clear()
    }
}
