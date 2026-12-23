package com.noober.background.drawable

import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import com.noober.background.BackgroundFactory
import com.noober.background.Renderer
import com.noober.background.Style
import com.noober.background.colors

class DrawableCreator {
    enum class Shape { Rectangle, Oval, Line, Ring }
    enum class Gradient { Linear, Radial, Sweep }
    enum class DrawablePosition { Left, Right, Top, Bottom }

    /** 与旧版相同，代码设置的尺寸单位为像素。 */
    class Builder {
        private val style = Style()
        private fun put(name: String, value: Any) = apply { style[name] = value }
        private fun pair(state: String, kind: String, yes: Int, no: Int) = apply {
            style["${state}_$kind"] = yes
            style["un${state.replaceFirstChar { it.uppercase() }}_$kind"] = no
        }

        fun setShape(shape: Shape) = put("shape", shape.ordinal)
        fun setShapeAlpha(alpha: Float) = put("shape_alpha", alpha)
        fun setSolidColor(color: Int) = put("solid_color", color)
        fun setCornersRadius(radius: Float) = put("corners_radius", radius)
        fun setCornersRadius(bottomLeft: Float, bottomRight: Float, topLeft: Float, topRight: Float) = apply {
            style["corners_bottomLeftRadius"] = bottomLeft
            style["corners_bottomRightRadius"] = bottomRight
            style["corners_topLeftRadius"] = topLeft
            style["corners_topRightRadius"] = topRight
        }
        fun setGradientAngle(angle: Int) = put("gradient_angle", angle)
        fun setGradientCenterXY(x: Float, y: Float) = apply {
            style["gradient_centerX"] = x
            style["gradient_centerY"] = y
        }
        fun setGradientColor(start: Int, end: Int) = apply {
            style["gradient_startColor"] = start
            style["gradient_endColor"] = end
            style.values.remove("gradient_centerColor")
        }
        fun setGradientColor(start: Int, center: Int, end: Int) =
            setGradientColor(start, end).put("gradient_centerColor", center)
        fun setGradientRadius(radius: Float) = put("gradient_gradientRadius", radius)
        fun setGradient(gradient: Gradient) = put("gradient_type", gradient.ordinal)
        fun setUseLevel(enabled: Boolean) = put("gradient_useLevel", enabled)
        fun setPadding(left: Float, top: Float, right: Float, bottom: Float) = apply {
            style["padding_left"] = left
            style["padding_top"] = top
            style["padding_right"] = right
            style["padding_bottom"] = bottom
        }
        fun setSizeWidth(width: Float) = put("size_width", width)
        fun setSizeHeight(height: Float) = put("size_height", height)
        fun setStrokeWidth(width: Float) = put("stroke_width", width)
        fun setStrokeColor(color: Int) = put("stroke_color", color)
        fun setStrokeDashWidth(width: Float) = put("stroke_dashWidth", width)
        fun setStrokeDashGap(gap: Float) = put("stroke_dashGap", gap)
        fun setRipple(enabled: Boolean, color: Int) = apply {
            style["ripple_enable"] = enabled
            style["ripple_color"] = color
        }

        fun setCheckableSolidColor(yes: Int, no: Int) = pair("checkable", "solid_color", yes, no)
        fun setCheckableStrokeColor(yes: Int, no: Int) = pair("checkable", "stroke_color", yes, no)
        fun setCheckableDrawable(value: Drawable) = put("checkable_drawable", value)
        fun setCheckableTextColor(color: Int) = put("checkable_textColor", color)
        fun setUnCheckableDrawable(value: Drawable) = put("unCheckable_drawable", value)
        fun setUnCheckableTextColor(color: Int) = put("unCheckable_textColor", color)
        fun setCheckedSolidColor(yes: Int, no: Int) = pair("checked", "solid_color", yes, no)
        fun setCheckedStrokeColor(yes: Int, no: Int) = pair("checked", "stroke_color", yes, no)
        fun setCheckedDrawable(value: Drawable) = put("checked_drawable", value)
        fun setCheckedTextColor(color: Int) = put("checked_textColor", color)
        fun setUnCheckedDrawable(value: Drawable) = put("unChecked_drawable", value)
        fun setUnCheckedTextColor(color: Int) = put("unChecked_textColor", color)
        fun setEnabledSolidColor(yes: Int, no: Int) = pair("enabled", "solid_color", yes, no)
        fun setEnabledStrokeColor(yes: Int, no: Int) = pair("enabled", "stroke_color", yes, no)
        fun setEnabledDrawable(value: Drawable) = put("enabled_drawable", value)
        fun setEnabledTextColor(color: Int) = put("enabled_textColor", color)
        fun setUnEnabledDrawable(value: Drawable) = put("unEnabled_drawable", value)
        fun setUnEnabledTextColor(color: Int) = put("unEnabled_textColor", color)
        fun setSelectedSolidColor(yes: Int, no: Int) = pair("selected", "solid_color", yes, no)
        fun setSelectedStrokeColor(yes: Int, no: Int) = pair("selected", "stroke_color", yes, no)
        fun setSelectedDrawable(value: Drawable) = put("selected_drawable", value)
        fun setSelectedTextColor(color: Int) = put("selected_textColor", color)
        fun setUnSelectedDrawable(value: Drawable) = put("unSelected_drawable", value)
        fun setUnSelectedTextColor(color: Int) = put("unSelected_textColor", color)
        fun setPressedSolidColor(yes: Int, no: Int) = pair("pressed", "solid_color", yes, no)
        fun setPressedStrokeColor(yes: Int, no: Int) = pair("pressed", "stroke_color", yes, no)
        fun setPressedDrawable(value: Drawable) = put("pressed_drawable", value)
        fun setPressedTextColor(color: Int) = put("pressed_textColor", color)
        fun setUnPressedDrawable(value: Drawable) = put("unPressed_drawable", value)
        fun setUnPressedTextColor(color: Int) = put("unPressed_textColor", color)
        fun setFocusedSolidColor(yes: Int, no: Int) = pair("focused", "solid_color", yes, no)
        fun setFocusedStrokeColor(yes: Int, no: Int) = pair("focused", "stroke_color", yes, no)
        fun setFocusedDrawable(value: Drawable) = put("focused_drawable", value)
        fun setFocusedTextColor(color: Int) = put("focused_textColor", color)
        fun setUnFocusedDrawable(value: Drawable) = put("unFocused_drawable", value)
        fun setUnFocusedTextColor(color: Int) = put("unFocused_textColor", color)
        fun setFocusedHovered(value: Drawable) = put("focused_hovered", value)
        fun setUnFocusedHovered(value: Drawable) = put("unFocused_hovered", value)
        fun setFocusedActivated(value: Drawable) = put("focused_activated", value)
        fun setUnFocusedActivated(value: Drawable) = put("unFocused_activated", value)
        fun setBaseGradientDrawable(value: GradientDrawable) = put("base", value)
        fun setBaseStateListDrawable(value: StateListDrawable) = put("selector", value)
        fun build(): Drawable = Renderer(style).build()
        fun buildTextColor(): ColorStateList = style.colors("textColor") ?: ColorStateList.valueOf(0)
    }

    companion object {
        @JvmStatic
        fun setDrawable(drawable: Drawable, view: View, position: DrawablePosition?) {
            val slot = when (position) {
                DrawablePosition.Left -> 1
                DrawablePosition.Top -> 2
                DrawablePosition.Right -> 4
                DrawablePosition.Bottom -> 8
                null -> 0
            }
            BackgroundFactory.applyDrawable(view, drawable, slot)
        }
    }
}
