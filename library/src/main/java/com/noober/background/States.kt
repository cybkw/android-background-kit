package com.noober.background

import android.R.attr
import android.content.res.ColorStateList

internal data class State(val key: String, val id: Int) {
    val negative = "un" + key.replaceFirstChar { it.uppercase() }
}

// 优先匹配禁用态，再匹配交互态；反向状态放在正向状态之后，防止未按下遮蔽选中。
internal val dimensions = listOf(
    State("pressed", attr.state_pressed), State("checked", attr.state_checked),
    State("selected", attr.state_selected), State("focused", attr.state_focused),
    State("hovered", attr.state_hovered), State("activated", attr.state_activated),
    State("active", attr.state_active), State("expanded", attr.state_expanded),
    State("checkable", attr.state_checkable)
)
internal val states = listOf("unEnabled" to -attr.state_enabled) +
    dimensions.map { it.key to it.id } + dimensions.map { it.negative to -it.id } +
    listOf("enabled" to attr.state_enabled)

internal fun Style.colors(suffix: String, fallback: ColorStateList? = null): ColorStateList? {
    val normal = values[suffix] as? ColorStateList ?: color(suffix)?.let(ColorStateList::valueOf) ?: fallback
    val matches = states.mapNotNull { (key, state) ->
        val value = color("${key}_$suffix") ?: if (suffix == "solid_color") when (key) {
            "pressed" -> color("pressed_color")
            "unPressed" -> color("unpressed_color")
            else -> null
        } else null
        value?.let { intArrayOf(state) to it }
    }
    if (matches.isEmpty()) return normal
    val default = normal?.defaultColor ?: matches.lastOrNull { it.first[0] < 0 }?.second ?: 0
    val items = matches + (intArrayOf() to default)
    return ColorStateList(items.map { it.first }.toTypedArray(), items.map { it.second }.toIntArray())
}
