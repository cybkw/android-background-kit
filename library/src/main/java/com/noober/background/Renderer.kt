package com.noober.background

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.*
import android.os.Build
import kotlin.math.cos
import kotlin.math.sin

internal class Renderer(
    private val style: Style,
    private val rtl: Boolean = false,
    private val context: Context? = null
) {
    private companion object {
        val orientations = arrayOf(
            GradientDrawable.Orientation.LEFT_RIGHT, GradientDrawable.Orientation.BL_TR,
            GradientDrawable.Orientation.BOTTOM_TOP, GradientDrawable.Orientation.BR_TL,
            GradientDrawable.Orientation.RIGHT_LEFT, GradientDrawable.Orientation.TR_BL,
            GradientDrawable.Orientation.TOP_BOTTOM, GradientDrawable.Orientation.TL_BR
        )
    }

    private fun radii() = with(style) {
        val all = number("corners_radius")
        fun corner(vertical: String, left: Boolean): Float {
            val side = if (left xor rtl) "left" else "right"
            val both = vertical + side.replaceFirstChar { it.uppercase() }
            return number("corners_${both}Radius",
                number("corners_${vertical}Radius", number("corners_${side}Radius", all)))
        }
        val corners = floatArrayOf(corner("top", true), corner("top", false),
            corner("bottom", false), corner("bottom", true))
        FloatArray(8) { corners[it / 2] }
    }

    private fun gradient(prefix: String): IntArray? {
        val first = style.color(prefix + "startColor") ?: return null
        val last = style.color(prefix + "endColor") ?: return null
        return listOfNotNull(first, style.color(prefix + "centerColor"), last).toIntArray()
    }

    private fun shape(prefix: String = "", fill: Int? = null): Drawable = with(style) {
        val base = drawable("base") as? GradientDrawable
        val result = base?.constantState?.newDrawable()?.mutate() as? GradientDrawable
            ?: base ?: GradientDrawable()
        val width = number("stroke_width")
        val stripe = if (width > 0) gradient("stroke_gradient_") else null
        val customStroke = width > 0 && (stripe != null || "stroke_position" in this)
        val radii = if (hasSpecificCorners || customStroke) radii() else null
        if ("shape" in this) result.shape = int("shape")
        if (hasSpecificCorners && radii != null) {
            if (radii.all { it == radii[0] }) result.cornerRadius = radii[0]
            else result.cornerRadii = radii
        } else if ("corners_radius" in this) result.cornerRadius = number("corners_radius")
        if ("size_width" in this || "size_height" in this) {
            result.setSize(int("size_width", -1), int("size_height", -1))
        }
        val gradientKey = if (prefix.isEmpty()) "gradient_" else prefix + "gradient_"
        val colors = if (fill == null && (prefix.isNotEmpty() || "gradient_startColor" in this)) gradient(gradientKey) else null
        when {
            fill != null -> result.setColor(fill)
            colors != null -> {
                val angle = int(gradientKey + "angle", int("gradient_angle"))
                require(angle % 45 == 0) { "bl_gradient_angle must be a multiple of 45" }
                result.orientation = orientations[((angle % 360 + 360) % 360) / 45]
                result.gradientType = int(gradientKey + "type", int("gradient_type"))
                result.setGradientCenter(number(gradientKey + "centerX", number("gradient_centerX", .5f)),
                    number(gradientKey + "centerY", number("gradient_centerY", .5f)))
                result.gradientRadius = number(gradientKey + "gradientRadius", number("gradient_gradientRadius", 1f))
                result.useLevel = if (gradientKey + "useLevel" in this) flag(gradientKey + "useLevel")
                    else flag("gradient_useLevel")
                result.colors = colors
            }
            else -> colors("solid_color")?.let { result.color = it }
        }
        val dash = number("stroke_dashWidth")
        val gap = number("stroke_dashGap")
        val stroke = if (width > 0) colors("stroke_color", ColorStateList.valueOf(Color.TRANSPARENT)) else null
        if (width > 0 && !customStroke) {
            result.setStroke(width.toInt().coerceAtLeast(1), stroke, dash, gap)
        }
        if (!hasPadding && !customStroke) return result
        val pad = Rect(int(if (rtl) "padding_right" else "padding_left"), int("padding_top"),
            int(if (rtl) "padding_left" else "padding_right"), int("padding_bottom"))
        if (hasPadding && Build.VERSION.SDK_INT >= 29) result.setPadding(pad.left, pad.top, pad.right, pad.bottom)
        if (!customStroke && Build.VERSION.SDK_INT >= 29) return result
        return DecoratedShape(result, if (hasPadding) pad else null, if (customStroke) width else 0f,
            radii ?: FloatArray(8), int("shape"), stripe, int("stroke_gradient_angle"),
            stroke ?: ColorStateList.valueOf(Color.TRANSPARENT), dash, gap,
            int("stroke_position", 30), rtl)
    }

    private fun stateDrawable(key: String): Drawable? =
        style.drawable(key) ?: style.color(key)?.let { shape(fill = it) }

    fun button(): Drawable? {
        val checked = stateDrawable("checked_button_drawable")
        val unchecked = stateDrawable("unChecked_button_drawable")
        if (checked == null && unchecked == null) return null
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), checked ?: ColorDrawable(0))
            addState(intArrayOf(), unchecked ?: ColorDrawable(0))
        }
    }

    private fun selector(): Drawable {
        val base = style.drawable("selector") as? StateListDrawable
        // Mixed fills need a common priority order. Plain solid states use ColorStateList.
        val mixed = style.hasSolidStates && (style.hasSelectors ||
            ("gradient_startColor" in style && "gradient_endColor" in style))
        if (!style.hasMulti && !style.hasSelectors && !mixed) return base ?: shape()
        val multi = if (style.hasMulti) style.multi(context, "multi_selector") else emptyList()
        val entries = states.mapNotNull { key ->
            val child = stateDrawable(key.drawable) ?: when {
                key.gradient in style -> shape("${key.name}_")
                mixed && multi.isEmpty() -> style.solidFor(key)?.let { shape(fill = it) }
                else -> null
            }
            child?.let { intArrayOf(key.id) to it }
        }
        if (multi.isEmpty() && entries.isEmpty()) return base ?: shape()
        require(multi.isEmpty() || entries.isEmpty()) { "Use either multi_selector or individual selectors" }
        return (base ?: StateListDrawable()).apply {
            multi.forEach { (state, value) ->
                val child = value as? Drawable ?: shape(fill = value as Int)
                addState(state, child)
            }
            entries.forEach { (state, child) -> addState(state, child) }
            addState(intArrayOf(), shape())
        }
    }

    private fun animation(): Drawable? = with(style) {
        val frames = (0..14).mapNotNull { i ->
            val key = "frame_drawable_item$i"
            val child = drawable(key) ?: color(key)?.let(::ColorDrawable) ?: return@mapNotNull null
            child to int("duration_item$i", int("duration", 100)).coerceAtLeast(1)
        }
        if (frames.isEmpty()) return null
        AnimationDrawable().apply {
            isOneShot = flag("oneshot")
            frames.forEach { (child, duration) -> addFrame(child, duration) }
        }
    }

    fun build(): Drawable = with(style) {
        val content = if (hasFrames) animation() ?: selector() else selector()
        val ripple = color("ripple_color")
        val result = if (ripple != null && flag("ripple_enable"))
            RippleDrawable(ColorStateList.valueOf(ripple), content, shape(fill = Color.WHITE))
        else content
        if ("shape_alpha" in this) result.alpha = (number("shape_alpha").coerceIn(0f, 1f) * 255).toInt()
        result
    }
}

// 低版本通过 Drawable.getPadding 提供内边距。渐变描边只绘制轮廓，透明填充仍然透明。
private class DecoratedShape(
    child: Drawable, private val padding: Rect?, private val width: Float,
    private val radii: FloatArray, private val shape: Int, private val gradient: IntArray?,
    private val angle: Int, private val stroke: ColorStateList, dash: Float, gap: Float,
    private val edges: Int, private val rtl: Boolean
) : LayerDrawable(arrayOf(child)) {
    private val clip = RectF()
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        if (dash > 0 && gap > 0) pathEffect = DashPathEffect(floatArrayOf(dash, gap), 0f)
    }

    override fun getPadding(out: Rect): Boolean {
        val p = padding ?: return super.getPadding(out)
        out.set(p)
        return p.left != 0 || p.top != 0 || p.right != 0 || p.bottom != 0
    }

    override fun isStateful() = super.isStateful() || stroke.isStateful
    override fun onStateChange(state: IntArray): Boolean = super.onStateChange(state) || stroke.isStateful

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        if (width <= 0) return
        clip.set(bounds)
        if (edges and (if (rtl) 8 else 2) == 0) clip.left += width
        if (edges and 4 == 0) clip.top += width
        if (edges and (if (rtl) 2 else 8) == 0) clip.right -= width
        if (edges and 16 == 0) clip.bottom -= width
        val r = RectF(bounds)
        val half = width / 2
        r.inset(half, half)
        path.reset()
        if (shape == GradientDrawable.OVAL) path.addOval(r, Path.Direction.CW)
        else path.addRoundRect(r, FloatArray(8) { (radii[it] - half).coerceAtLeast(0f) }, Path.Direction.CW)
        if (gradient != null) {
            val theta = Math.toRadians(angle.toDouble())
            val dx = cos(theta).toFloat() * r.width() / 2
            val dy = -sin(theta).toFloat() * r.height() / 2
            paint.shader = LinearGradient(r.centerX() - dx, r.centerY() - dy,
                r.centerX() + dx, r.centerY() + dy, gradient, null, Shader.TileMode.CLAMP)
        }
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        if (width <= 0) return
        paint.color = if (gradient == null) stroke.getColorForState(state, stroke.defaultColor) else Color.WHITE
        paint.alpha = paint.alpha * alpha / 255
        if (edges and 30 == 30) {
            canvas.drawPath(path, paint)
            return
        }
        val save = canvas.save()
        canvas.clipRect(clip)
        canvas.drawPath(path, paint)
        canvas.restoreToCount(save)
    }
}
