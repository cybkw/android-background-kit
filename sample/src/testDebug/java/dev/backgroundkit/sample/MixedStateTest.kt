package dev.backgroundkit.sample

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.appcompat.view.ContextThemeWrapper
import com.noober.background.drawable.DrawableCreator.Builder
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "mdpi")
class MixedStateTest {
    @Test fun disabledSolidOverridesPressedDrawableAndDefaultGradient() {
        val drawable = Builder().setGradientColor(Color.RED, Color.BLUE)
            .setPressedDrawable(GradientDrawable().apply { setColor(Color.WHITE) })
            .setEnabledSolidColor(Color.GREEN, Color.TRANSPARENT).build()
        drawable.state = intArrayOf(android.R.attr.state_pressed)
        assertEquals(Color.TRANSPARENT, (drawable.current as GradientDrawable).color?.defaultColor)
        drawable.state = intArrayOf(android.R.attr.state_enabled, android.R.attr.state_pressed)
        assertEquals(Color.WHITE, (drawable.current as GradientDrawable).color?.defaultColor)
        drawable.state = intArrayOf(android.R.attr.state_enabled)
        assertEquals(Color.GREEN, (drawable.current as GradientDrawable).color?.defaultColor)
    }

    private fun inflate() = View.inflate(
        ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.KitTheme), R.layout.mixed_states, null
    )

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun disabledStrokeDoesNotLeakIntoEnabledState() {
        val view = inflate().findViewById<View>(R.id.disabledStroke)
        val background = view.background
        background.setBounds(0, 0, 40, 40)
        fun edge(): Int {
            val image = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
            background.draw(Canvas(image))
            return image.getPixel(1, 20)
        }
        assertEquals(Color.TRANSPARENT, edge())
        view.isEnabled = false
        assertEquals(Color.RED, edge())
    }

    @Test fun transparentPressRestoresGradientAndRepeatedResourcesResolve() {
        val root = inflate()
        val fill = root.findViewById<View>(R.id.mixedFill)
        fun current() = fill.background.current as GradientDrawable
        val gradient = intArrayOf(Color.RED, Color.BLUE)
        assertArrayEquals(gradient, current().colors)
        fill.isPressed = true
        assertEquals(Color.TRANSPARENT, current().color?.defaultColor)
        fill.isEnabled = false
        assertEquals(Color.WHITE, current().color?.defaultColor)
        fill.isPressed = false
        fill.isEnabled = true
        assertArrayEquals(gradient, current().colors)

        val other = root.findViewById<View>(R.id.sharedResource)
        fun color() = (other.background.current as GradientDrawable).color?.defaultColor
        other.isPressed = true
        assertEquals(Color.GREEN, color())
        other.isPressed = false
        assertEquals(Color.WHITE, color())
        other.isSelected = true
        assertEquals(Color.GREEN, color())
    }
}
