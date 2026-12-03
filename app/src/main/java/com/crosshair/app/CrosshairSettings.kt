package com.crosshair.app

import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class CrosshairStyle(val label: String) {
    DOT("Dot"),
    PLUS("Plus"),
    PLUS_GAP("Plus gap"),
    CIRCLE("Circle"),
    CIRCLE_DOT("Circle + dot"),
    GLASS_DONUT("Glass donut"),
}

data class CrosshairSettings(
    val style: CrosshairStyle = CrosshairStyle.PLUS_GAP,
    val color: Int = 0xFF4CFF7A.toInt(),
    /** Overall span in dp. */
    val size: Float = 24f,
    /** Line thickness in dp (dot radius for dots). */
    val thickness: Float = 2f,
    /** 0.1..1.0 as chosen by the user. */
    val opacity: Float = 1f,
    /** Offsets from screen center in physical pixels. */
    val offsetX: Int = 0,
    val offsetY: Int = 0,
    /** Glass donut see-through amount, 0..1. */
    val glassClarity: Float = 0.75f,
) {
    /**
     * Android 12+ blocks touches passing through an untrusted overlay whose opacity exceeds 0.8,
     * so the overlay is capped there to keep the game fully playable.
     */
    val effectiveOpacity: Float
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) opacity.coerceAtMost(MAX_PASS_THROUGH_ALPHA) else opacity

    companion object {
        const val MAX_PASS_THROUGH_ALPHA = 0.8f
        const val SIZE_MIN = 4f
        const val SIZE_MAX = 120f
        const val THICK_MIN = 1f
        const val THICK_MAX = 12f
        const val OPACITY_MIN = 0.1f
        const val OFFSET_MAX = 200

        /** Built-in quick presets, replaced per-slot when the user long-presses to save. */
        val DEFAULT_PRESETS = listOf(
            CrosshairSettings(style = CrosshairStyle.DOT, color = 0xFFFF3B3B.toInt(), size = 8f, thickness = 3f),
            CrosshairSettings(style = CrosshairStyle.PLUS_GAP, color = 0xFF4CFF7A.toInt(), size = 24f, thickness = 2f),
            CrosshairSettings(style = CrosshairStyle.PLUS, color = 0xFF00E5FF.toInt(), size = 20f, thickness = 1.5f),
            CrosshairSettings(style = CrosshairStyle.CIRCLE_DOT, color = 0xFFFFEB3B.toInt(), size = 28f, thickness = 2f),
            CrosshairSettings(style = CrosshairStyle.GLASS_DONUT, color = 0xFFFFFFFF.toInt(), size = 32f, thickness = 4f),
        )
    }
}

internal fun CrosshairSettings.encode(): String =
    listOf(style.name, color, size, thickness, opacity, offsetX, offsetY, glassClarity).joinToString("|")

internal fun decodeSettings(v: String): CrosshairSettings? = runCatching {
    val p = v.split("|")
    CrosshairSettings(
        style = CrosshairStyle.valueOf(p[0]), color = p[1].toInt(), size = p[2].toFloat(),
        thickness = p[3].toFloat(), opacity = p[4].toFloat(), offsetX = p[5].toInt(),
        offsetY = p[6].toInt(), glassClarity = p[7].toFloat(),
    )
}.getOrNull()

private val Context.dataStore by preferencesDataStore(name = "crosshair")

class SettingsRepository(private val context: Context) {
    private object K {
        val STYLE = stringPreferencesKey("style")
        val COLOR = intPreferencesKey("color")
        val SIZE = floatPreferencesKey("size")
        val THICK = floatPreferencesKey("thickness")
        val OPACITY = floatPreferencesKey("opacity")
        val OX = intPreferencesKey("offset_x")
        val OY = intPreferencesKey("offset_y")
        val CLARITY = floatPreferencesKey("glass_clarity")
        fun preset(i: Int) = stringPreferencesKey("preset_$i")
    }

    val presets: Flow<List<CrosshairSettings>> = context.dataStore.data.map { p ->
        CrosshairSettings.DEFAULT_PRESETS.mapIndexed { i, d -> p[K.preset(i)]?.let(::decodeSettings) ?: d }
    }

    suspend fun savePreset(i: Int, s: CrosshairSettings) {
        context.dataStore.edit { it[K.preset(i)] = s.encode() }
    }

    val settings: Flow<CrosshairSettings> = context.dataStore.data.map { it.toSettings() }

    suspend fun update(s: CrosshairSettings) {
        context.dataStore.edit {
            it[K.STYLE] = s.style.name
            it[K.COLOR] = s.color
            it[K.SIZE] = s.size
            it[K.THICK] = s.thickness
            it[K.OPACITY] = s.opacity
            it[K.OX] = s.offsetX
            it[K.OY] = s.offsetY
            it[K.CLARITY] = s.glassClarity
        }
    }

    private fun Preferences.toSettings(): CrosshairSettings {
        val d = CrosshairSettings()
        return CrosshairSettings(
            style = this[K.STYLE]?.let { n -> CrosshairStyle.entries.firstOrNull { it.name == n } } ?: d.style,
            color = this[K.COLOR] ?: d.color,
            size = this[K.SIZE] ?: d.size,
            thickness = this[K.THICK] ?: d.thickness,
            opacity = this[K.OPACITY] ?: d.opacity,
            offsetX = this[K.OX] ?: d.offsetX,
            offsetY = this[K.OY] ?: d.offsetY,
            glassClarity = this[K.CLARITY] ?: d.glassClarity,
        )
    }
}

/**
 * In-memory source of truth shared by the UI and the overlay service (same process), so slider
 * changes reach the overlay instantly. Writes to DataStore are debounced.
 */
object SettingsStore {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow<CrosshairSettings?>(null)
    val state: StateFlow<CrosshairSettings?> = _state.asStateFlow()
    private val pending = MutableStateFlow<CrosshairSettings?>(null)
    private val _presets = MutableStateFlow(CrosshairSettings.DEFAULT_PRESETS)
    val presets: StateFlow<List<CrosshairSettings>> = _presets.asStateFlow()
    // Holds applicationContext only (see init), so this is not an Activity leak.
    @android.annotation.SuppressLint("StaticFieldLeak")
    @Volatile private var repo: SettingsRepository? = null

    @OptIn(FlowPreview::class)
    fun init(context: Context) {
        if (repo != null) return
        synchronized(this) {
            if (repo != null) return
            val r = SettingsRepository(context.applicationContext)
            repo = r
            scope.launch {
                val saved = r.settings.first()
                _state.compareAndSet(null, saved)
            }
            scope.launch { r.presets.collect { _presets.value = it } }
            scope.launch {
                pending.filterNotNull().debounce(250).collect { r.update(it) }
            }
        }
    }

    fun savePreset(i: Int, s: CrosshairSettings) {
        _presets.value = _presets.value.toMutableList().also { it[i] = s }
        repo?.let { r -> scope.launch { r.savePreset(i, s) } }
    }

    fun set(s: CrosshairSettings) {
        _state.value = s
        pending.value = s
    }
}
