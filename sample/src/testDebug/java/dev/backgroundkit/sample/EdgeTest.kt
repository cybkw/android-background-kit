package dev.backgroundkit.sample

import android.graphics.*
import android.graphics.drawable.*
import android.view.View
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import com.noober.background.BackgroundLibrary
import com.noober.background.drawable.DrawableCreator
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "mdpi")
class EdgeTest {
    private fun inflate(): View {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.KitTheme)
        return View.inflate(context, R.layout.edge_cases, null)
    }

    @Test fun compoundSelectorsAndFrames() {
        val root = inflate()
        val radio = root.findViewById<RadioButton>(R.id.radio)
        radio.isChecked = true
        assertEquals(Color.rgb(17, 34, 51), radio.currentTextColor)
        assertTrue(radio.buttonDrawable is StateListDrawable)
        radio.isChecked = false
        assertEquals(Color.rgb(68, 85, 102), radio.currentTextColor)
        val multi = root.findViewById<TextView>(R.id.multi)
        multi.isSelected = true
        assertEquals(Color.WHITE, multi.currentTextColor)
        assertEquals(Color.RED, (multi.background.current as GradientDrawable).color!!.defaultColor)
        multi.isEnabled = false
        assertEquals(Color.BLACK, multi.currentTextColor)
        assertEquals(Color.GREEN, (multi.background.current as GradientDrawable).color!!.defaultColor)
        val frames = root.findViewById<View>(R.id.anim).background as AnimationDrawable
        assertTrue(frames.isOneShot)
        assertEquals(2, frames.numberOfFrames)
        assertEquals(130, frames.getDuration(0))
        assertEquals(70, frames.getDuration(1))
    }

    @Test fun negativeAndPositiveGradientStates() {
        val text = inflate().findViewById<TextView>(R.id.shader)
        text.layout(0, 0, 120, 48)
        assertTrue(text.paint.shader is LinearGradient)
        assertEquals(Color.rgb(18, 52, 86), (text.background.current as GradientDrawable).colors!![0])
        text.isSelected = true
        assertEquals(Color.WHITE, (text.background.current as GradientDrawable).colors!![0])
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun gradientStrokeKeepsCenterTransparent() {
        val edge = inflate().findViewById<View>(R.id.edge).background
        val image = Bitmap.createBitmap(100, 60, Bitmap.Config.ARGB_8888)
        edge.setBounds(0, 0, 100, 60)
        edge.draw(Canvas(image))
        assertEquals(0, image.getPixel(50, 30))
        assertTrue(Color.red(image.getPixel(2, 30)) > 230)
        assertTrue(Color.blue(image.getPixel(98, 30)) > 230)
    }

    @Test @Config(sdk = [24, 28, 35])
    fun paddingAcrossApiLevels() {
        val drawable = DrawableCreator.Builder().setPadding(1f, 2f, 3f, 4f).build()
        val padding = Rect()
        assertTrue(drawable.getPadding(padding))
        assertEquals(Rect(1, 2, 3, 4), padding)
    }

    @Test @Config(qualifiers = "ar-rEG-ldrtl-mdpi")
    fun rtlIsOptIn() {
        val rect = Rect()
        try {
            BackgroundLibrary.setRtlSupportEnabled(true)
            inflate().findViewById<View>(R.id.edge).background.getPadding(rect)
            assertEquals(Rect(8, 0, 3, 0), rect)
        } finally {
            BackgroundLibrary.setRtlSupportEnabled(false)
        }
        inflate().findViewById<View>(R.id.edge).background.getPadding(rect)
        assertEquals(Rect(3, 0, 8, 0), rect)
    }
}
