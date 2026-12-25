package com.noober.background

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue

/** 仅保存 XML 中出现的值。透明色、纯白和显式零都必须区别于未设置。 */
internal class Style {
    val values = mutableMapOf<String, Any>()
    fun int(key: String, fallback: Int = 0) = (values[key] as? Number)?.toInt() ?: fallback
    fun number(key: String, fallback: Float = 0f) = (values[key] as? Number)?.toFloat() ?: fallback
    fun flag(key: String) = values[key] == true
    fun color(key: String): Int? = when (val value = values[key]) {
        is ColorStateList -> value.defaultColor
        is Int -> value
        else -> null
    }
    fun drawable(key: String) = values[key] as? Drawable
    operator fun contains(key: String) = key in values
    var hasFrames = false
        private set
    var hasMulti = false
        private set
    var hasSelectors = false
        private set
    var hasSolidStates = false
        private set
    var hasStrokeStates = false
        private set
    var hasSpecificCorners = false
        private set
    var hasPadding = false
        private set

    // XML and Builder both enter here. Only gradient_centerColor can be removed.
    operator fun set(key: String, value: Any) {
        values[key] = value
        when {
            key == "solid_color" || key == "stroke_color" || key == "corners_radius" -> return
            key.startsWith("corners_") -> hasSpecificCorners = true
            key.startsWith("padding_") -> hasPadding = true
            key.startsWith("frame_drawable_item") -> hasFrames = true
            key.startsWith("multi_selector") -> hasMulti = true
            key.endsWith("_solid_color") || key == "pressed_color" || key == "unpressed_color" -> hasSolidStates = true
            key.endsWith("_stroke_color") -> hasStrokeStates = true
            key.endsWith("_drawable") && !key.endsWith("_button_drawable") ||
                key.endsWith("_hovered") || key.endsWith("_activated") ||
                key.endsWith("_gradient_startColor") && key != "stroke_gradient_startColor" &&
                    key != "text_gradient_startColor" -> hasSelectors = true
        }
    }

    companion object {
        // 仅获取一次 TypedArray，支持 style 和主题引用。离开方法前释放，避免持有 Activity。
        fun read(context: Context, attrs: AttributeSet?, defStyle: Int): Style {
            val style = Style()
            val ids = R.styleable.BlStyle
            val a = context.obtainStyledAttributes(attrs, ids, defStyle, 0)
            try {
                for (i in 0 until a.indexCount) {
                    val index = a.getIndex(i)
                    val key = attributeNames[index]
                    val type = a.getType(index)
                    val value: Any = when {
                        type == TypedValue.TYPE_NULL -> continue
                        key.contains("drawable") || key.endsWith("_hovered") || key.endsWith("_activated") ->
                            if (type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT)
                                a.getColor(index, 0) else a.getDrawable(index) ?: continue
                        key.endsWith("color", true) -> a.getColorStateList(index) ?: continue
                        type == TypedValue.TYPE_DIMENSION -> a.getDimension(index, 0f)
                        type == TypedValue.TYPE_FLOAT -> a.getFloat(index, 0f)
                        type == TypedValue.TYPE_INT_BOOLEAN -> a.getBoolean(index, false)
                        type == TypedValue.TYPE_STRING -> a.getString(index) ?: continue
                        else -> a.getInt(index, 0)
                    }
                    style[key] = value
                }
            } finally {
                a.recycle()
            }
            return style
        }
    }
}
