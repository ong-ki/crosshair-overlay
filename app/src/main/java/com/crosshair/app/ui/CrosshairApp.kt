package com.crosshair.app.ui

import android.Manifest
import android.graphics.Paint
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crosshair.app.CrosshairRenderer
import com.crosshair.app.CrosshairSettings
import com.crosshair.app.CrosshairStyle
import com.crosshair.app.MainActivity
import com.crosshair.app.OverlayService
import com.crosshair.app.SettingsStore
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val Bg = Color(0xFF0E0F11)
private val Card = Color(0xFF17191C)
private val Accent = Color(0xFF4CFF7A)
private val Danger = Color(0xFFFF5A5F)
private val Muted = Color(0xFF8A8F98)

private val scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.Black,
    background = Bg,
    surface = Card,
    surfaceVariant = Color(0xFF22252A),
    onSurface = Color.White,
    onSurfaceVariant = Muted,
    outline = Color(0xFF2E3238),
)

private val swatches = listOf(
    0xFF4CFF7A, 0xFFFF3B3B, 0xFF00E5FF, 0xFFFFEB3B,
    0xFFFF00FF, 0xFFFFFFFF, 0xFFFF9100,
).map { it.toInt() }

private val GlassFill = Color.White.copy(alpha = 0.08f)
private val GlassEdge = Color.White.copy(alpha = 0.18f)
private val Purple = Color(0xFF8C7CFF)
private val OffGradient = listOf(Color(0xFF7B5CFF), Color(0xFF4A7DFF))
private val OnGradient = listOf(Color(0xFF1FB5A8), Color(0xFF3DDC84))

/** Soft purple glow behind, then a thin white highlight line along the top-left edge. */
private fun Modifier.glassEdges(radius: Float, glow: Boolean = true): Modifier = drawWithContent {
    drawContent()
    val r = radius * density
    drawRoundRect(
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
            start = Offset.Zero, end = Offset(size.width * 0.35f, size.height * 0.6f),
        ),
        topLeft = Offset(0.75f * density, 0.75f * density),
        size = Size(size.width - 1.5f * density, size.height - 1.5f * density),
        cornerRadius = CornerRadius(r),
        style = Stroke(1f * density),
    )
}.let { if (glow) it.purpleGlow(radius) else it }

private fun Modifier.purpleGlow(radius: Float): Modifier = this.then(
    Modifier.drawWithContent {
        listOf(14f, 9f, 4f).forEach { spread ->
            val sp = spread * density
            drawRoundRect(
                Purple.copy(alpha = 0.05f),
                topLeft = Offset(-sp, -sp + 4f * density),
                size = Size(size.width + 2 * sp, size.height + 2 * sp),
                cornerRadius = CornerRadius((radius + spread) * density),
            )
        }
        drawContent()
    },
)

private const val TWO_PI = (2 * Math.PI).toFloat()
private const val DRIFT_PERIOD_MS = 30_000f
private const val DRIFT_STEP_MS = 25L // plus the wait for the next vsync: ~30 steps/s

private val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
private val LocalHaze = staticCompositionLocalOf<HazeState?> { null }

/** Real backdrop blur on API 31+ (Haze), gradient fill fallback below. */
@Composable
private fun Modifier.backdrop(tint: Color = Color.White.copy(alpha = 0.06f)): Modifier {
    val haze = LocalHaze.current
    return if (supportsBlur && haze != null) {
        hazeEffect(haze, HazeStyle(backgroundColor = Bg, tint = HazeTint(tint), blurRadius = 32.dp, noiseFactor = 0f))
    } else {
        background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))))
    }
}

/** Fades the left/right edges of horizontally scrolling content. */
private fun Modifier.fadeEdges(): Modifier = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithCache {
    val f = (16f * density / size.width).coerceIn(0f, 0.5f)
    val fade = Brush.horizontalGradient(0f to Color.Transparent, f to Color.Black, 1f - f to Color.Black, 1f to Color.Transparent)
    onDrawWithContent {
        drawContent()
        drawRect(fade, blendMode = BlendMode.DstIn)
    }
}

/**
 * Inner shadow on the bottom-right, 1dp diagonal border (white 60% → 5%) and a top highlight line.
 * Redrawn whenever the backdrop blur behind it changes, so brushes and strokes are cached per size.
 */
private fun Modifier.glassRim(radius: Float, edge: Brush? = null, innerShadow: Boolean = true): Modifier = drawWithCache {
    val r = radius * density
    val sw = 1f * density
    val corner = CornerRadius(r)
    val end = Offset(size.width, size.height)
    val shade = Brush.linearGradient(0.55f to Color.Transparent, 1f to Color.Black, start = Offset.Zero, end = end)
    val shadeStrokes = if (innerShadow) listOf(14f, 9f, 5f).map { Stroke(it * density) } else emptyList()
    val rim = edge ?: Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.60f), 0.45f to Color.White.copy(alpha = 0.12f), 1f to Color.White.copy(alpha = 0.04f),
        start = Offset.Zero, end = end,
    )
    val rimStroke = Stroke(sw)
    val highlight = Color.White.copy(alpha = 0.30f)
    onDrawWithContent {
        drawContent()
        shadeStrokes.forEach { drawRoundRect(shade, cornerRadius = corner, style = it, alpha = 0.14f) }
        drawRoundRect(
            rim,
            topLeft = Offset(sw / 2, sw / 2),
            size = Size(size.width - sw, size.height - sw),
            cornerRadius = corner,
            style = rimStroke,
        )
        drawLine(highlight, Offset(r, sw * 1.5f), Offset(size.width - r, sw * 1.5f), strokeWidth = sw)
    }
}

/**
 * Glass card: soft 24dp shadow, backdrop blur (white 8% tint), gradient rim and top highlight.
 * The trailing layer keeps the card's content from being re-recorded each time the blur behind it updates.
 */
@Composable
private fun Modifier.glass(radius: Float = 20f): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    return (if (supportsBlur) shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black) else purpleGlow(radius))
        .clip(shape)
        .backdrop()
        .glassRim(radius)
        .graphicsLayer()
}

/**
 * Vivid mesh gradient (6 large blurred orbs) plus sharp-edged shapes, drifting on a 30s loop.
 * Everything here is the haze source, so the shapes show the glass blur clearly.
 */
@Composable
private fun OrbBackground(haze: HazeState, content: @Composable () -> Unit) {
    // Drift runs only while the screen is STARTED (stops in onStop, e.g. app backgrounded with the overlay on).
    // The phase is read only in draw lambdas, so frames redraw without recomposing. Every step re-blurs the
    // background and all glass cards, so step at ~30fps rather than every vsync; the drift is too slow to tell.
    val phase = remember { mutableFloatStateOf(0f) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            // Stay static when the user has turned system animations off.
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return@repeatOnLifecycle
            var last = withFrameMillis { it }
            while (true) {
                delay(DRIFT_STEP_MS)
                withFrameMillis { now -> // write at frame start so the redraw gets a full frame budget
                    phase.floatValue = (phase.floatValue + (now - last) * TWO_PI / DRIFT_PERIOD_MS) % TWO_PI
                    last = now
                }
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Bg)) {
        // Oversized canvas so the blur's edge falloff sits off-screen (no cut line at the bars).
        val bleed = 160.dp
        Box(Modifier.fillMaxSize().hazeSource(haze)) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .layout { m, c ->
                        val e = bleed.roundToPx()
                        val p = m.measure(Constraints.fixed(c.maxWidth + 2 * e, c.maxHeight + 2 * e))
                        layout(c.maxWidth, c.maxHeight) { p.place(-e, -e) }
                    }
                    .then(if (supportsBlur) Modifier.blur(60.dp, BlurredEdgeTreatment.Unbounded) else Modifier),
            ) {
                val t = phase.floatValue
                val d = density
                val e = bleed.toPx()
                val vw = size.width - 2 * e
                val vh = size.height - 2 * e
                val orbs = listOf(
                    Triple(Offset(0.15f + 0.10f * cos(t), 0.12f + 0.06f * sin(t)), 170f, Color(0xFFFF2BD6)),
                    Triple(Offset(0.90f + 0.08f * sin(t), 0.25f + 0.07f * cos(t)), 170f, Color(0xFF2E5BFF)),
                    Triple(Offset(0.10f + 0.08f * sin(t + 1f), 0.50f + 0.07f * cos(t + 1f)), 160f, Color(0xFF14E0C8)),
                    Triple(Offset(0.85f + 0.09f * cos(t + 2f), 0.62f + 0.06f * sin(t + 2f)), 160f, Color(0xFFFFB020)),
                    Triple(Offset(0.25f + 0.10f * cos(t + 3f), 0.85f + 0.05f * sin(t + 3f)), 170f, Color(0xFF7B3DFF)),
                    Triple(Offset(0.80f + 0.08f * sin(t + 4f), 0.98f + 0.04f * cos(t + 4f)), 160f, Color(0xFFFF2BD6)),
                )
                orbs.forEach { (p, rDp, base) ->
                    val c = base.copy(alpha = 0.70f)
                    val center = Offset(e + p.x * vw, e + p.y * vh)
                    val r = rDp * d
                    if (supportsBlur) drawCircle(c, r, center)
                    else drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), center, r * 1.3f), r * 1.3f, center)
                }
            }
            // Sharp shapes that sit partly under the cards.
            Canvas(Modifier.fillMaxSize()) {
                val t = phase.floatValue
                val d = density
                val w = size.width
                val h = size.height
                fun at(x: Float, y: Float, ph: Float, amp: Float = 10f) =
                    Offset(x * w + amp * d * cos(t + ph), y * h + amp * d * sin(t + ph))
                // Rings.
                drawCircle(Color(0xFF14E0C8).copy(alpha = 0.85f), 46f * d, at(0.92f, 0.30f, 0f), style = Stroke(10f * d))
                drawCircle(Color(0xFFFFB020).copy(alpha = 0.85f), 34f * d, at(0.06f, 0.62f, 2f), style = Stroke(8f * d))
                drawCircle(Color.White.copy(alpha = 0.55f), 60f * d, at(0.70f, 0.80f, 4f, 14f), style = Stroke(3f * d))
                // Rounded bars.
                listOf(
                    Triple(at(0.18f, 0.40f, 1f), -24f, Color(0xFFFF2BD6)),
                    Triple(at(0.78f, 0.52f, 3f), 32f, Color(0xFF2E5BFF)),
                    Triple(at(0.35f, 0.92f, 5f), -12f, Color(0xFF14E0C8)),
                ).forEach { (c, deg, col) ->
                    rotate(deg + 6f * sin(t), c) {
                        drawLine(col.copy(alpha = 0.9f), c - Offset(70f * d, 0f), c + Offset(70f * d, 0f), 16f * d, StrokeCap.Round)
                    }
                }
                // Small dots.
                listOf(
                    Triple(at(0.50f, 0.36f, 0.5f, 16f), 9f, Color(0xFFFFB020)),
                    Triple(at(0.08f, 0.24f, 1.5f, 14f), 7f, Color.White),
                    Triple(at(0.62f, 0.66f, 2.5f, 16f), 11f, Color(0xFFFF2BD6)),
                    Triple(at(0.94f, 0.74f, 3.5f, 12f), 6f, Color(0xFF14E0C8)),
                    Triple(at(0.28f, 0.74f, 4.5f, 14f), 8f, Color(0xFF2E5BFF)),
                ).forEach { (c, r, col) -> drawCircle(col.copy(alpha = 0.9f), r * d, c) }
            }
        }
        content()
    }
}

private val Gap = 16.dp
private val RowH = 40.dp
private val SliderH = 48.dp

@Composable
fun CrosshairApp(activity: MainActivity) {
    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            val settings by SettingsStore.state.collectAsStateWithLifecycle()
            val running by OverlayService.running.collectAsStateWithLifecycle()

            var overlayOk by remember { mutableStateOf(activity.hasOverlayPermission()) }
            var notifOk by remember { mutableStateOf(activity.hasNotificationPermission()) }
            var notifAsked by rememberSaveable { mutableStateOf(false) }
            var notifBlocked by rememberSaveable { mutableStateOf(false) }
            var startAfterPermission by remember { mutableStateOf(false) }

            LifecycleResumeEffect(Unit) {
                overlayOk = activity.hasOverlayPermission()
                notifOk = activity.hasNotificationPermission()
                onPauseOrDispose { }
            }

            val notifLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                notifOk = granted
                notifAsked = true
                if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
                ) notifBlocked = true
                if (startAfterPermission) {
                    startAfterPermission = false
                    OverlayService.start(activity)
                }
            }

            fun requestNotif() {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
                if (notifBlocked) activity.openNotificationSettings()
                else notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }

            fun toggle() {
                when {
                    running -> OverlayService.stop(activity)
                    !overlayOk -> activity.openOverlaySettings()
                    !notifOk && !notifAsked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                        startAfterPermission = true
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    else -> OverlayService.start(activity)
                }
            }

            val s = settings
            val onChange: (CrosshairSettings) -> Unit = { SettingsStore.set(it) }

            val permissions: @Composable () -> Unit = {
                if (!overlayOk || !notifOk) {
                    PermissionCard(overlayOk, notifOk, notifBlocked, activity::openOverlaySettings, ::requestNotif)
                }
            }
            val toggleButton: @Composable () -> Unit = {
                ToggleButton(running = running, needsPermission = !overlayOk, onClick = ::toggle)
            }

            val haze = remember { HazeState() }
            Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
            OrbBackground(haze) { CompositionLocalProvider(LocalHaze provides haze) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (maxWidth > maxHeight) {
                    // Landscape: preview + Start on the left, settings split across two columns.
                    Row(
                        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(Gap),
                    ) {
                        Column(Modifier.weight(0.8f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Gap)) {
                            if (s != null) {
                                Preview(s, Modifier.fillMaxWidth().weight(1f))
                                PresetsRow(s, onChange)
                            }
                            permissions()
                            toggleButton()
                        }
                        if (s != null) {
                            PaneColumn(Modifier.weight(1f)) { LooksSettings(s, onChange) }
                            PaneColumn(Modifier.weight(1f)) { ShapeSettings(s, onChange) }
                        }
                    }
                } else {
                    // Portrait: preview at top, settings scroll; Start lives in the pinned bottom bar.
                    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = BarH + navBottom + Gap),
                        verticalArrangement = Arrangement.spacedBy(Gap),
                    ) {
                        if (s != null) {
                            Preview(s, Modifier.fillMaxWidth().height(140.dp))
                            PresetsRow(s, onChange)
                        }
                        permissions()
                        if (s != null) {
                            SettingsCard { LooksSettings(s, onChange) }
                            SettingsCard { ShapeSettings(s, onChange) }
                        }
                    }
                }
            }
            } }
            }
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (maxWidth <= maxHeight) {
                    BottomBar(haze, Modifier.align(Alignment.BottomCenter)) { toggleButton() }
                }
            }
            }
        }
    }
}

private val BarH = 80.dp

/** Pinned bottom bar with glass blur over the scrolling content; respects the nav bar inset. */
@Composable
private fun BottomBar(haze: HazeState, modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .then(
                if (supportsBlur) Modifier.hazeEffect(
                    haze,
                    HazeStyle(backgroundColor = Bg, tint = HazeTint(Bg.copy(alpha = 0.35f)), blurRadius = 24.dp, noiseFactor = 0f),
                ) else Modifier.background(Bg.copy(alpha = 0.85f)),
            )
            .drawWithContent {
                drawContent()
                drawLine(Color.White.copy(alpha = 0.18f), Offset.Zero, Offset(size.width, 0f), strokeWidth = density)
            }
            .navigationBarsPadding()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(12.dp),
    ) { content() }
}

/** Landscape settings column; scrolls only if the screen is too short. */
@Composable
private fun PaneColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxHeight()) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 4.dp)) {
            SettingsCard(content)
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .glass()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

@Composable
private fun PermissionCard(
    overlayOk: Boolean,
    notifOk: Boolean,
    notifBlocked: Boolean,
    onOverlay: () -> Unit,
    onNotif: () -> Unit,
) {
    SettingsCard {
        if (!overlayOk) PermissionRow("Display over other apps", "Required", "Grant", onOverlay)
        if (!notifOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PermissionRow("Notifications", "Optional", if (notifBlocked) "Settings" else "Allow", onNotif)
        }
    }
}

@Composable
private fun PermissionRow(title: String, desc: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = RowH), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = scheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(desc, color = Muted, fontSize = 12.sp)
        }
        OutlinedButton(
            onClick = onClick,
            border = BorderStroke(1.dp, Accent),
            modifier = Modifier.heightIn(min = RowH),
        ) { Text(action, color = Accent) }
    }
}

@Composable
private fun ToggleButton(running: Boolean, needsPermission: Boolean, onClick: () -> Unit) {
    val c0 by animateColorAsState(if (running) OnGradient[0] else OffGradient[0], label = "t0")
    val c1 by animateColorAsState(if (running) OnGradient[1] else OffGradient[1], label = "t1")
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(18.dp, shape, ambientColor = c1, spotColor = c0)
            .clip(shape)
            .backdrop()
            // Purple-blue (teal-green when running) tint at 35%.
            .background(Brush.horizontalGradient(listOf(c0.copy(alpha = 0.35f), c1.copy(alpha = 0.35f))))
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)))
            // Glowing bright edge.
            .glassRim(28f, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), c1.copy(alpha = 0.9f), Color.White.copy(alpha = 0.5f))), innerShadow = false)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (running) "STOP" else "START", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    running -> "  · overlay active"
                    needsPermission -> "  · permission needed"
                    else -> ""
                },
                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp,
            )
        }
    }
}

/** Style, color, position, reset — one compact card. */
@Composable
private fun LooksSettings(s: CrosshairSettings, onChange: (CrosshairSettings) -> Unit) {
    // Style chips: one scrollable row with faded edges.
    Row(
        Modifier.fillMaxWidth().fadeEdges().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CrosshairStyle.entries.forEach { st ->
            val sel = s.style == st
            FilterChip(
                modifier = if (sel) Modifier.shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = Purple, spotColor = Purple) else Modifier,
                selected = sel,
                onClick = { onChange(s.copy(style = st)) },
                label = { Text(st.label, fontSize = 13.sp, maxLines = 1, softWrap = false) },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (sel) Color.White.copy(alpha = 0.8f) else GlassEdge),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White.copy(alpha = 0.12f),
                    labelColor = Color.White,
                    selectedContainerColor = Purple.copy(alpha = 0.35f),
                    selectedLabelColor = Color.White,
                ),
            )
        }
    }

    // 7 preset swatches + custom picker = 8 in one row.
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val custom = s.color !in swatches
    Row(Modifier.fillMaxWidth()) {
        (swatches + listOf<Int?>(null)).forEach { c ->
            val selected = if (c == null) custom else c == s.color
            Box(
                Modifier
                    .weight(1f)
                    .height(RowH)
                    .clip(CircleShape)
                    .clickable { if (c == null) showPicker = true else onChange(s.copy(color = c)) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .drawBehind {
                                drawCircle(Brush.radialGradient(listOf(Purple.copy(alpha = 0.6f), Color.Transparent)), size.minDimension * 0.75f)
                            }
                            .border(2.dp, Color.White, CircleShape),
                    )
                }
                Box(
                    Modifier
                        .size(if (selected) 30.dp else 32.dp)
                        .clip(CircleShape)
                        .background(
                            if (c == null) Brush.sweepGradient((0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) })
                            else Brush.linearGradient(listOf(Color(c), Color(c))),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (c == null) Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            }
        }
    }
    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Done", color = Accent) } },
            title = { Text("Custom color") },
            text = { Column { ColorPicker(s.color) { onChange(s.copy(color = it)) } } },
            containerColor = Card,
        )
    }

    // Offsets, then Center / Defaults pills underneath.
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Stepper("X", s.offsetX) { onChange(s.copy(offsetX = it)) }
        Spacer(Modifier.width(6.dp))
        Stepper("Y", s.offsetY) { onChange(s.copy(offsetY = it)) }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        GlassPill("Center", Accent) { onChange(s.copy(offsetX = 0, offsetY = 0)) }
        GlassPill("Defaults", Color.White.copy(alpha = 0.8f)) { onChange(CrosshairSettings()) }
    }
}

@Composable
private fun GlassPill(text: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f))))
            .glassRim(18f, innerShadow = false)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false) }
}

/** Size, thickness, opacity, clarity. */
@Composable
private fun ShapeSettings(s: CrosshairSettings, onChange: (CrosshairSettings) -> Unit) {
    val labelWidth = sliderLabelWidth()
    SliderRow("Size", labelWidth, "${s.size.roundToInt()}dp", s.size, CrosshairSettings.SIZE_MIN..CrosshairSettings.SIZE_MAX) {
        onChange(s.copy(size = it))
    }
    SliderRow("Thickness", labelWidth, "%.1f".format(s.thickness), s.thickness, CrosshairSettings.THICK_MIN..CrosshairSettings.THICK_MAX) {
        onChange(s.copy(thickness = (it * 2).roundToInt() / 2f))
    }
    SliderRow("Opacity", labelWidth, "${(s.opacity * 100).roundToInt()}%", s.opacity, CrosshairSettings.OPACITY_MIN..1f) {
        onChange(s.copy(opacity = it))
    }
    SliderRow("Clarity", labelWidth, "${(s.glassClarity * 100).roundToInt()}%", s.glassClarity, 0f..1f) {
        onChange(s.copy(glassClarity = it))
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && s.opacity > CrosshairSettings.MAX_PASS_THROUGH_ALPHA) {
        Text("Capped at 80% so touches reach the game.", color = Muted, fontSize = 11.sp)
    }
}

/** Faux game scene: dusk sky, horizon, building silhouettes and a faint perspective grid. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.gameScene() {
    val d = density
    val w = size.width
    val h = size.height
    val horizon = h * 0.58f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1C2433), Color(0xFF2A2F3A)), endY = horizon), size = Size(w, horizon))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF15181E), Color(0xFF08090C)), startY = horizon, endY = h), Offset(0f, horizon), Size(w, h - horizon))
    // Silhouettes.
    val blocks = listOf(0.00f to 0.30f, 0.08f to 0.45f, 0.17f to 0.22f, 0.70f to 0.38f, 0.80f to 0.55f, 0.90f to 0.28f)
    blocks.forEach { (x, bh) ->
        val top = horizon - bh * horizon
        drawRect(Color(0xFF12151B), Offset(x * w, top), Size(w * 0.09f, horizon - top))
    }
    val grid = Color.White.copy(alpha = 0.06f)
    // Horizontal grid lines, denser toward the horizon.
    var y = horizon
    var step = 4f * d
    while (y < h) { drawLine(grid, Offset(0f, y), Offset(w, y), d); y += step; step *= 1.45f }
    // Perspective lines converging at the centre of the horizon.
    for (i in -8..8) {
        drawLine(grid, Offset(w / 2f, horizon), Offset(w / 2f + i * w * 0.14f, h), d)
    }
    // Faint vertical grid in the sky.
    var x = 0f
    while (x < w) { drawLine(Color.White.copy(alpha = 0.03f), Offset(x, 0f), Offset(x, horizon), d); x += 24f * d }
    drawLine(Color.White.copy(alpha = 0.10f), Offset(0f, horizon), Offset(w, horizon), d)
}

@Composable
private fun Preview(s: CrosshairSettings, modifier: Modifier) {
    val density = LocalDensity.current.density
    val paint = remember { Paint() }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier
            .shadow(20.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .glassRim(20f, innerShadow = false),
    ) {
        // The scene is static: its own layer means slider drags only re-record the crosshair.
        Canvas(Modifier.fillMaxSize().graphicsLayer()) { gameScene() }
        Canvas(Modifier.fillMaxSize()) {
            // Shown 1.6x larger than on screen so details are visible.
            scale(1.6f) {
                drawIntoCanvas {
                    CrosshairRenderer.draw(
                        it.nativeCanvas, size.width / 2f, size.height / 2f, s, density, s.effectiveOpacity, paint,
                    )
                }
            }
        }
        Text("Preview", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, modifier = Modifier.padding(10.dp))
    }
}

/** Five quick presets: tap applies, long-press saves the current crosshair into that slot. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PresetsRow(s: CrosshairSettings, onChange: (CrosshairSettings) -> Unit) {
    val presets by SettingsStore.presets.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val paint = remember { Paint() }
    Column(Modifier.fillMaxWidth().glass().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Quick presets", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("hold to save", color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEachIndexed { i, p ->
                val sel = p == s
                val shape = RoundedCornerShape(14.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(52.dp)
                        .then(if (sel) Modifier.shadow(10.dp, shape, ambientColor = Purple, spotColor = Purple) else Modifier)
                        .clip(shape)
                        .background(if (sel) Purple.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.25f))
                        .border(1.dp, if (sel) Color.White.copy(alpha = 0.8f) else GlassEdge, shape)
                        .combinedClickable(
                            onClick = { onChange(p) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                SettingsStore.savePreset(i, s)
                            },
                        ),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        // Fit the crosshair into the slot.
                        val k = (size.minDimension * 0.7f / (p.size * density)).coerceAtMost(1f)
                        scale(k) {
                            drawIntoCanvas {
                                CrosshairRenderer.draw(it.nativeCanvas, size.width / 2f, size.height / 2f, p, density, p.effectiveOpacity, paint)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SliderLabelSize = 14.sp

/** Shared label column: 84dp, or wider when a large system font needs it, so labels never clip and sliders stay aligned. */
@Composable
private fun sliderLabelWidth(): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = LocalTextStyle.current.copy(fontSize = SliderLabelSize)
    return remember(measurer, density, style) {
        val widest = listOf("Size", "Thickness", "Opacity", "Clarity").maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }
        maxOf(84.dp, with(density) { widest.toDp() } + 8.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SliderRow(
    label: String,
    labelWidth: Dp,
    value: String,
    v: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    val span = (range.endInclusive - range.start).takeIf { it != 0f } ?: 1f
    Row(Modifier.fillMaxWidth().height(SliderH), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = SliderLabelSize, maxLines = 1, softWrap = false, modifier = Modifier.width(labelWidth))
        Slider(
            value = v.coerceIn(range),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.weight(1f).height(SliderH),
            thumb = {
                Box(Modifier.size(20.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White))
            },
            track = { state ->
                val frac = ((state.value - range.start) / span).coerceIn(0f, 1f)
                Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                    val cr = CornerRadius(size.height / 2f)
                    drawRoundRect(Color.White.copy(alpha = 0.12f), cornerRadius = cr)
                    drawRoundRect(Purple, size = Size(size.width * frac, size.height), cornerRadius = cr)
                }
            },
        )
        Text(value, color = Color.White, fontSize = 13.sp, maxLines = 1, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
    }
}

@Composable
private fun Stepper(label: String, value: Int, onChange: (Int) -> Unit) {
    val max = CrosshairSettings.OFFSET_MAX
    Row(Modifier.height(RowH), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.width(14.dp))
        StepButton("−") { onChange((value - 1).coerceAtLeast(-max)) }
        Text("$value", color = Color.White, fontSize = 12.sp, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
        StepButton("+") { onChange((value + 1).coerceAtMost(max)) }
    }
}

@Composable
private fun StepButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = GlassFill, contentColor = Color.White),
        border = BorderStroke(1.dp, GlassEdge),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(40.dp),
    ) { Text(text, fontSize = 18.sp) }
}

@Composable
private fun ColorPicker(color: Int, onChange: (Int) -> Unit) {
    // Keep HSV locally so hue survives when saturation/value hit 0.
    var hsv by remember { mutableStateOf(toHsv(color)) }
    LaunchedEffect(color) {
        if (android.graphics.Color.HSVToColor(hsv) != (color or 0xFF000000.toInt())) hsv = toHsv(color)
    }
    fun emit(h: Float, sat: Float, v: Float) {
        val arr = floatArrayOf(h, sat, v)
        hsv = arr
        onChange(android.graphics.Color.HSVToColor(arr))
    }

    val (h, sat, v) = Triple(hsv[0], hsv[1], hsv[2])
    GradientSlider("Hue", h, 0f..360f, Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) })) {
        emit(it, sat, v)
    }
    GradientSlider("Saturation", sat, 0f..1f, Brush.horizontalGradient(listOf(Color.hsv(h, 0f, v), Color.hsv(h, 1f, v)))) {
        emit(h, it, v)
    }
    GradientSlider("Brightness", v, 0f..1f, Brush.horizontalGradient(listOf(Color.Black, Color.hsv(h, sat, 1f)))) {
        emit(h, sat, it)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(20.dp).clip(RoundedCornerShape(4.dp)).background(Color(color)).border(1.dp, scheme.outline, RoundedCornerShape(4.dp)))
        Text(
            "  #%06X".format(color and 0xFFFFFF),
            color = Muted, fontSize = 13.sp,
        )
    }
}

@Composable
private fun GradientSlider(label: String, v: Float, range: ClosedFloatingPointRange<Float>, brush: Brush, onChange: (Float) -> Unit) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp)
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(10.dp)) {
                drawRoundRect(brush, cornerRadius = CornerRadius(size.height / 2f))
            }
            Slider(
                value = v.coerceIn(range),
                onValueChange = onChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                ),
            )
        }
    }
}

private fun toHsv(c: Int): FloatArray = FloatArray(3).also { android.graphics.Color.colorToHSV(c, it) }
