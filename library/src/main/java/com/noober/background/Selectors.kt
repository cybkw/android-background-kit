package com.noober.background

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import androidx.core.content.ContextCompat

internal fun Style.multi(context: Context?, prefix: String): List<Pair<IntArray, Any>> {
    if (context == null) return emptyList()
    // Keep IDs local to this parse. Each state still receives its own Drawable.
    var resources: MutableMap<String, Pair<String, Int>>? = null
    return (1..6).mapNotNull { i ->
        val raw = values["$prefix$i"] as? String ?: return@mapNotNull null
        val parts = raw.split(',').map { it.trim() }
        require(parts.size >= 2) { "bl_$prefix$i needs states and a color or drawable" }
        val spec = parts.dropLast(1).map { token ->
            val name = token.removePrefix("-").removePrefix("state_")
            val id = if (name == "enabled") android.R.attr.state_enabled
                else dimensions.firstOrNull { it.key == name }?.id ?: error("Unknown state $token")
            if (token.startsWith("-")) -id else id
        }.toIntArray()
        val resource = parts.last()
        val value: Any = if (resource.startsWith("#")) Color.parseColor(resource) else {
            val cache = resources ?: mutableMapOf<String, Pair<String, Int>>().also { resources = it }
            val (type, id) = cache.getOrPut(resource) {
                val name = resource.substringAfter('/')
                val kind = resource.substringBefore('/', "").removePrefix("@")
                val types = when {
                    prefix == "multi_text_selector" -> listOf("color")
                    kind.isNotEmpty() -> listOf(kind)
                    else -> listOf("color", "drawable", "mipmap")
                }
                types.firstNotNullOfOrNull { candidate ->
                    val found = context.resources.getIdentifier(name, candidate, context.packageName)
                    if (found == 0) null else candidate to found
                } ?: error("Cannot resolve $resource")
            }
            if (type == "color") ContextCompat.getColor(context, id)
            else requireNotNull(ContextCompat.getDrawable(context, id)) { "Cannot resolve $resource" }
        }
        spec to value
    }
}

internal fun Style.textColors(context: Context, original: ColorStateList): ColorStateList {
    val multi = multi(context, "multi_text_selector")
    if (multi.isEmpty()) return colors("textColor", original) ?: original
    require(values.keys.none { it.endsWith("_textColor") }) { "Conflicting text selectors" }
    return ColorStateList(multi.map { it.first }.toTypedArray() + intArrayOf(),
        multi.map { it.second as Int }.toIntArray() + original.defaultColor)
}
