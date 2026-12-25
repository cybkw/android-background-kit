package dev.backgroundkit.sample

import android.app.Activity
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Rect
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import com.noober.background.BackgroundFactory
import com.noober.background.BackgroundLibrary
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "mdpi")
class FactoryRegressionTest {
    private val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.KitTheme)

    private fun apply(view: View, id: Int, layout: Int = R.layout.edge_cases) {
        context.resources.getLayout(layout).use { xml ->
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType == XmlPullParser.START_TAG &&
                    xml.getAttributeResourceValue("http://schemas.android.com/apk/res/android", "id", 0) == id) {
                    BackgroundFactory.setViewBackground(context, xml, view)
                    return
                }
            }
            error("Missing fixture $id")
        }
    }

    @Test fun unknownSelectorResourceIsDiagnosed() {
        val attrs = Robolectric.buildAttributeSet()
            .addAttribute(com.noober.background.R.attr.bl_multi_selector1, "pressed,color/no_such_kit_color")
            .build()
        val failure = assertThrows(IllegalStateException::class.java) {
            BackgroundFactory.setViewBackground(context, attrs, View(context))
        }
        assertTrue(failure.message.orEmpty().contains("color/no_such_kit_color"))
    }

    @Test fun gradientReusesShaderUntilWidthChanges() {
        val text = TextView(context)
        apply(text, R.id.shader)
        text.layout(0, 0, 120, 48)
        val first = text.paint.shader
        assertTrue(first is LinearGradient)
        text.layout(1, 0, 121, 48)
        assertSame(first, text.paint.shader)
        apply(text, R.id.shader)
        text.layout(2, 0, 122, 48)
        assertSame(first, text.paint.shader)
        text.layout(2, 0, 142, 48)
        assertNotSame(first, text.paint.shader)
    }

    @Test fun replacingGradientWithTextSelectorClearsOldShader() {
        val text = TextView(context)
        repeat(2) { apply(text, R.id.shader) }
        text.layout(0, 0, 120, 48)
        assertTrue(text.paint.shader is LinearGradient)
        apply(text, R.id.multi)
        text.layout(0, 0, 180, 48)
        text.isSelected = true
        assertNull(text.paint.shader)
        assertEquals(Color.WHITE, text.currentTextColor)
    }

    @Test fun relativeIconPreservesOppositeAbsoluteDrawable() {
        try {
            BackgroundLibrary.setRtlSupportEnabled(true)
            val text = TextView(context)
            text.layoutDirection = View.LAYOUT_DIRECTION_LTR
            text.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.ic_delete, 0)
            val icon = requireNotNull(text.compoundDrawables[2])
            apply(text, R.id.relativeIcon, R.layout.mixed_states)
            text.layout(0, 0, 80, 40)
            assertSame(icon, text.compoundDrawables[2])
            text.layoutDirection = View.LAYOUT_DIRECTION_RTL
            text.layout(0, 0, 80, 40)
            assertSame(icon, text.compoundDrawables[0])
        } finally {
            BackgroundLibrary.setRtlSupportEnabled(false)
        }
    }

    @Test fun paddingFollowsDirectionChanges() {
        try {
            BackgroundLibrary.setRtlSupportEnabled(true)
            val view = View(context)
            view.layoutDirection = View.LAYOUT_DIRECTION_LTR
            apply(view, R.id.edge)
            val padding = Rect()
            for (direction in listOf(View.LAYOUT_DIRECTION_RTL, View.LAYOUT_DIRECTION_LTR)) {
                view.layoutDirection = direction
                view.measure(View.MeasureSpec.makeMeasureSpec(120, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(48, View.MeasureSpec.EXACTLY))
                view.layout(0, 0, 120, 48)
                view.background.getPadding(padding)
                assertEquals(if (direction == View.LAYOUT_DIRECTION_RTL) Rect(8, 0, 3, 0)
                    else Rect(3, 0, 8, 0), padding)
            }
        } finally {
            BackgroundLibrary.setRtlSupportEnabled(false)
        }
    }

    @Test fun rippleContentAnimationAutoStartsWhenAttached() {
        Robolectric.buildActivity(Activity::class.java).setup().use { controller ->
            val activity = controller.get()
            val view = View.inflate(activity, R.layout.factory_animation, null)
            activity.setContentView(view)
            shadowOf(Looper.getMainLooper()).idle()
            val ripple = view.background as RippleDrawable
            assertTrue((ripple.getDrawable(0) as AnimationDrawable).isRunning)
        }
    }
}
