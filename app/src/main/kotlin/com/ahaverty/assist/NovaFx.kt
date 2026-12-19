package com.ahaverty.assist

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class SatKind { LIGHT, TV, AGENT, CLIMATE, LOCK, SPEAKER, HOME }

data class Satellite(val key: String, val kind: SatKind, val label: String, val on: Boolean?)

/**
 * What Nova is doing around the robot: planets that appear behind it and orbit while a sub-agent, a light, the TV
 * or another home device is being used. Fed by tool calls in the pipeline stream and by the words of the progress
 * lines; each planet stays about nine seconds after its last sign of life.
 */
object NovaFx {
    private const val TTL_MS = 9_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val timers = HashMap<String, Job>()
    private val _satellites = MutableStateFlow<List<Satellite>>(emptyList())
    val satellites: StateFlow<List<Satellite>> = _satellites
    private var tail = ""

    private val ARROW = Regex("""→\s*([\p{L}][\p{L}0-9_-]{1,24})""")
    private val LIGHT = Regex("""light|lumi|lamp|ampoule|éclairage|eclairage|\bspot""")
    private val TV = Regex("""\btv\b|télé(?:vision|viseur)?\b|\btele\b|media_player|chromecast|netflix|youtube""")
    private val CLIMATE = Regex("""climate|thermostat|chauffage|\bclim""")
    private val LOCK = Regex("""\block|verrou|serrure|cadenas""")
    private val SPEAKER = Regex("""speaker|enceinte|spotify|musique""")

    private fun kindOf(t: String): SatKind? = when {
        LIGHT.containsMatchIn(t) -> SatKind.LIGHT
        TV.containsMatchIn(t) -> SatKind.TV
        CLIMATE.containsMatchIn(t) -> SatKind.CLIMATE
        LOCK.containsMatchIn(t) -> SatKind.LOCK
        SPEAKER.containsMatchIn(t) -> SatKind.SPEAKER
        else -> null
    }

    private fun stateOf(t: String): Boolean? {
        val c = t.replace("_", "").replace(" ", "")
        return when {
            "turnoff" in c || "éteint" in t || "eteint" in t || "éteig" in t || "eteig" in t || "coupé" in t -> false
            "turnon" in c || "allum" in t -> true
            else -> null
        }
    }

    /** A tool call from the pipeline: HassTurnOn, a sub-agent, ... */
    fun tool(name: String, args: String) {
        val label = runCatching {
            val j = JSONObject(args)
            listOf("name", "area", "floor").firstNotNullOfOrNull { k -> j.optString(k).takeIf { it.isNotBlank() } }
        }.getOrNull().orEmpty()
        val text = "$name $args".lowercase()
        val kind = kindOf(text) ?: if (name.startsWith("Hass") || name.startsWith("Get")) SatKind.HOME else SatKind.AGENT
        val shown = if (kind == SatKind.AGENT) name.replace('_', ' ') else label
        upsert(kind, shown, stateOf(text))
    }

    /** Words of the reply stream: progress lines, "Nova → Agent", "j'ai allumé la lumière". */
    @Synchronized
    fun scan(text: String) {
        tail = (tail + text).takeLast(70)
        val low = tail.lowercase()
        ARROW.findAll(tail).lastOrNull()?.let { upsert(SatKind.AGENT, it.groupValues[1], null) }
        val kind = kindOf(low) ?: return
        upsert(kind, "", stateOf(low))
    }

    /** Tap on the robot: shows the animations without waiting for a real command. */
    fun demo() {
        upsert(SatKind.LIGHT, "Salon", true)
        upsert(SatKind.TV, "Télé", true)
        upsert(SatKind.AGENT, "Agent", null)
    }

    private fun upsert(kind: SatKind, label: String, on: Boolean?) {
        val old = _satellites.value.firstOrNull { it.kind == kind && (kind != SatKind.AGENT || it.label == label) }
        put(Satellite(old?.key ?: "${kind.name}:$label", kind, label.ifBlank { old?.label.orEmpty() }, on ?: old?.on))
    }

    @Synchronized
    private fun put(s: Satellite) {
        _satellites.update { l -> (l.filter { it.key != s.key } + s).takeLast(5) }
        timers.remove(s.key)?.cancel()
        timers[s.key] = scope.launch {
            delay(TTL_MS)
            drop(s.key)
        }
    }

    @Synchronized
    private fun drop(key: String) {
        timers.remove(key)
        _satellites.update { l -> l.filter { it.key != key } }
    }
}
