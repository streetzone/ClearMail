package com.sudipdas.clearmail.domain.engine

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.random.Random

/**
 * Mail Merge Template parser, validator, CSV importer, and
 * human-like randomized delay generator for natural anti-spam sending.
 */
object TemplateEngine {

    private val variableRegex = Regex("\\{\\{\\s*([a-zA-Z0-9_]+)\\s*\\}\\}")
    private val gson = Gson()

    fun extractVariables(subject: String, body: String): List<String> {
        val found = linkedSetOf<String>()
        variableRegex.findAll("$subject $body").forEach { match ->
            found.add(match.groupValues[1])
        }
        return found.toList()
    }

    fun render(template: String, values: Map<String, String>): String {
        return variableRegex.replace(template) { match ->
            val key = match.groupValues[1]
            values[key]?.takeIf { it.isNotBlank() } ?: "{{$key}}"
        }
    }

    fun findMissingVariables(required: List<String>, values: Map<String, String>): List<String> {
        return required.filter { values[it].isNullOrBlank() }
    }

    fun encodeVariables(values: Map<String, String>): String = gson.toJson(values)

    fun decodeVariables(json: String): Map<String, String> {
        return try {
            val type = object : TypeToken<Map<String, String>>() {}.type
            gson.fromJson<Map<String, String>>(json, type) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /**
     * Parses pasted CSV lines:
     * First line can be header (e.g. "email,name,company") or raw lines.
     */
    fun parseCsv(rawText: String, fallbackVars: List<String>): List<Pair<String, Map<String, String>>> {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()

        val firstCols = lines.first().split(",").map { it.trim() }
        val hasHeader = firstCols.any { it.equals("email", ignoreCase = true) }

        val headers: List<String>
        val dataLines: List<String>
        if (hasHeader) {
            headers = firstCols
            dataLines = lines.drop(1)
        } else {
            headers = listOf("email") + fallbackVars
            dataLines = lines
        }

        val emailIdx = headers.indexOfFirst { it.equals("email", ignoreCase = true) }.coerceAtLeast(0)

        return dataLines.mapNotNull { line ->
            val cols = line.split(",").map { it.trim() }
            val email = cols.getOrNull(emailIdx)?.takeIf { it.contains("@") } ?: return@mapNotNull null
            val map = linkedMapOf<String, String>()
            headers.forEachIndexed { i, h ->
                if (i != emailIdx) {
                    map[h] = cols.getOrNull(i) ?: ""
                }
            }
            email to map
        }
    }

    /**
     * Returns a natural, non-uniform delay in seconds between messages.
     * Applies a micro-jitter so consecutive sends never share the exact same interval.
     */
    fun nextRandomDelaySeconds(minSec: Int, maxSec: Int): Int {
        val safeMin = minSec.coerceAtLeast(2)
        val safeMax = maxSec.coerceAtLeast(safeMin + 1)
        val base = Random.nextInt(safeMin, safeMax + 1)
        // Small organic jitter (+/- 0..2s) clamped to safe floor
        val jitter = Random.nextInt(-2, 3)
        return (base + jitter).coerceAtLeast(2)
    }

    fun nextBatchCoolingSeconds(coolMinSec: Int, coolMaxSec: Int): Int {
        val safeMin = coolMinSec.coerceAtLeast(15)
        val safeMax = coolMaxSec.coerceAtLeast(safeMin + 1)
        return Random.nextInt(safeMin, safeMax + 1)
    }
}
