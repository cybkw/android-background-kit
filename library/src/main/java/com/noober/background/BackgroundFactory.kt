package com.noober.background

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.RippleDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class BLUsed

class BackgroundLibrary {
    companion object {
        @Volatile private var mirror = false
        @JvmStatic fun setRtlSupportEnabled(enabled: Boolean) { mirror = enabled }
        @JvmStatic fun isRtlSupportEnabled() = mirror

        /** 在 Activity 的 super.onCreate 前调用。已有工厂时返回副本，不修改宿主私有字段。 */
        @JvmStatic fun inject(context: Context): LayoutInflater {
            val inflater = (context as? Activity)?.layoutInflater ?: LayoutInflater.from(context)
            if (inflater.factory2 is BackgroundFactory) return inflater
            val target = if (inflater.factory == null) inflater else inflater.cloneInContext(context)
            target.factory2 = BackgroundFactory(context as? AppCompatActivity)
            return target
        }

        @JvmStatic fun inject2(context: Context) = inject(context)
    }
}

class BackgroundFactory @JvmOverloads constructor(private val host: AppCompatActivity? = null) :
    LayoutInflater.Factory2 {
    private var delegate: LayoutInflater.Factory? = null
    fun setInterceptFactory(factory: LayoutInflater.Factory) { delegate = factory }
    fun setInterceptFactory2(factory: LayoutInflater.Factory2) { delegate = factory }

    override fun onCreateView(name: String, context: Context, attrs: AttributeSet) =
        onCreateView(null, name, context, attrs)

    override fun onCreateView(parent: View?, name: String, context: Context, attrs: AttributeSet): View? {
        if (name.startsWith("com.noober.background.view.")) return null
        val factory = delegate
        val created = when (factory) {
            is LayoutInflater.Factory2 -> factory.onCreateView(parent, name, context, attrs)
            null -> host?.delegate?.createView(parent, name, context, attrs)
            else -> factory.onCreateView(name, context, attrs)
        }
        if (attrs.styleAttribute == 0 && (0 until attrs.attributeCount).none {
                attrs.getAttributeName(it)?.startsWith("bl_") == true
            }) return created
        val view = created ?: run {
            val actual = if (name == "view") attrs.getAttributeValue(null, "class") ?: return null else name
            val prefix = when {
                '.' in actual -> null
                actual == "View" || actual == "ViewStub" -> "android.view."
                actual == "WebView" -> "android.webkit."
                else -> "android.widget."
            }
            try {
                LayoutInflater.from(context).cloneInContext(context).createView(actual, prefix, attrs)
            } catch (_: ClassNotFoundException) {
                return null
            }
        }
        return setViewBackground(view.context, attrs, view)
    }

    companion object {
        @JvmStatic @JvmOverloads
        fun setViewBackground(context: Context, attrs: AttributeSet?, view: View, defStyleAttr: Int = 0): View {
            val style = Style.read(context, attrs, defStyleAttr)
            if (style.values.isEmpty()) return view
            val mirror = BackgroundLibrary.isRtlSupportEnabled()
            val rtl = mirror &&
                (view.layoutDirection == View.LAYOUT_DIRECTION_RTL ||
                    (!view.isLayoutDirectionResolved && context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL))
            val renderer = Renderer(style, rtl, context)
            if (view is CompoundButton) renderer.button()?.let { view.buttonDrawable = it }
            if (style.values.keys.any { !it.contains("text") && !it.endsWith("button_drawable") &&
                    it != "function" && it != "position" }) {
                installStyle(context, view, style, renderer.build(), mirror, rtl)
            }
            if (view is TextView) {
                val hasColors = style.values.keys.any { it.endsWith("_textColor") || it.startsWith("multi_text_selector") }
                if (hasColors)
                    view.setTextColor(style.textColors(context, view.textColors))
                val start = style.color("text_gradient_startColor")
                val end = style.color("text_gradient_endColor")
                if (hasColors || start != null || end != null)
                    view.updateGradient(start, end, style.int("text_gradient_orientation") == 1)
            }
            val method = style.values["function"] as? String
            if (!method.isNullOrBlank() && !view.isInEditMode) view.setOnClickListener {
                var ctx: Context? = view.context
                while (ctx != null) {
                    val match = ctx.javaClass.methods.firstOrNull { m ->
                        m.name == method && m.parameterTypes.isEmpty() &&
                            (m.isAnnotationPresent(BLUsed::class.java) || (method == "finish" && ctx is Activity))
                    }
                    if (match != null) {
                        match.invoke(ctx)
                        return@setOnClickListener
                    }
                    ctx = (ctx as? ContextWrapper)?.baseContext
                }
                error("bl_function requires finish or a public @BLUsed method: $method")
            }
            return view
        }

        private fun installStyle(
            context: Context, view: View, style: Style, initial: Drawable, mirror: Boolean, rtl: Boolean
        ) {
            val position = style.int("position")
            val relative = mirror && view is TextView && (position == 1 || position == 4)
            val directional = mirror && ("padding_left" in style || "padding_right" in style ||
                "stroke_position" in style || style.values.keys.any {
                    it.startsWith("corners_") && (it.endsWith("leftRadius", true) || it.endsWith("rightRadius", true))
                })
            fun install(drawable: Drawable) {
                if (relative) {
                    val slots = view.compoundDrawablesRelative
                    val target = if (position == 1) 0 else 2
                    val opposite = 2 - target
                    // Relative setters replace absolute icons too. Preserve the untouched side.
                    if (slots[opposite] == null) {
                        slots[opposite] = view.compoundDrawables[if (rtl) target else opposite]
                    }
                    slots[target] = drawable
                    view.setCompoundDrawablesRelativeWithIntrinsicBounds(slots[0], slots[1], slots[2], slots[3])
                } else applyDrawable(view, drawable, position)
                if (style.flag("anim_auto_start")) {
                    val content = if (drawable is RippleDrawable) drawable.getDrawable(0) else drawable
                    if (content is AnimationDrawable) view.post {
                        if (drawable.callback === view) content.start()
                    }
                }
            }
            install(initial)
            val key = R.id.bl_internal_direction_listener
            (view.getTag(key) as? View.OnLayoutChangeListener)?.let {
                view.removeOnLayoutChangeListener(it)
                view.setTag(key, null)
            }
            if (directional) {
                var lastRtl = rtl
                var installed = initial
                val listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    val nowRtl = view.layoutDirection == View.LAYOUT_DIRECTION_RTL
                    if (nowRtl != lastRtl && installed.callback === view) {
                        lastRtl = nowRtl
                        installed = Renderer(style, nowRtl, context).build()
                        install(installed)
                    }
                }
                view.setTag(key, listener)
                view.addOnLayoutChangeListener(listener)
            }
        }

        internal fun applyDrawable(view: View, drawable: Drawable, position: Int) {
            val slot = when (position) { 1 -> 0; 2 -> 1; 4 -> 2; 8 -> 3; else -> -1 }
            if (view is TextView && slot >= 0) {
                val drawables = view.compoundDrawables
                drawables[slot] = drawable
                view.setCompoundDrawablesWithIntrinsicBounds(drawables[0], drawables[1], drawables[2], drawables[3])
            } else {
                view.backgroundTintList = null
                view.background = drawable
            }
        }
    }
}

private fun TextView.updateGradient(start: Int?, end: Int?, horizontal: Boolean) {
    val key = R.id.bl_internal_text_gradient
    val previous = getTag(key) as? TextGradient
    if (previous != null) {
        if (previous.start == start && previous.end == end && previous.horizontal == horizontal) {
            previous.update(this)
            return
        }
        removeOnLayoutChangeListener(previous)
        setTag(key, null)
        if (previous.shader != null && paint.shader === previous.shader) {
            paint.shader = null
            invalidate()
        }
    }
    if (start == null || end == null) {
        (start ?: end)?.let { setTextColor(it) }
        return
    }
    val gradient = TextGradient(start, end, horizontal)
    setTag(key, gradient)
    addOnLayoutChangeListener(gradient)
    if (isLaidOut) gradient.update(this)
}

private class TextGradient(val start: Int, val end: Int, val horizontal: Boolean) : View.OnLayoutChangeListener {
    var shader: LinearGradient? = null
        private set
    private var length = 0

    override fun onLayoutChange(v: View, left: Int, top: Int, right: Int, bottom: Int,
                                oldLeft: Int, oldTop: Int, oldRight: Int, oldBottom: Int) = update(v as TextView)

    fun update(view: TextView) {
        val size = if (horizontal) view.width - view.compoundPaddingLeft - view.compoundPaddingRight else view.lineHeight
        if (size <= 0) return
        if (size != length) {
            length = size
            shader = LinearGradient(0f, 0f, if (horizontal) size.toFloat() else 0f,
                if (horizontal) 0f else size.toFloat(), start, end, Shader.TileMode.CLAMP)
        }
        if (view.paint.shader !== shader) {
            view.paint.shader = shader
            view.invalidate()
        }
    }
}
