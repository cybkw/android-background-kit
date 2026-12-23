package dev.backgroundkit.sample

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.widget.TextView
import com.noober.background.drawable.DrawableCreator
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "zh-rCN-w390dp-h800dp-xhdpi")
class GalleryTest {
    @Test fun xmlStateTransitionsAndNativeInflation() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val chip = activity.findViewById<TextView>(R.id.chip)
        val toggle = activity.findViewById<TextView>(R.id.toggle)
        assertEquals(Color.WHITE, chip.currentTextColor)
        assertEquals(52f, (chip.background as GradientDrawable).cornerRadius, 0.01f)
        toggle.performClick()
        assertFalse(chip.isEnabled)
        assertEquals(Color.parseColor("#606B65"), chip.currentTextColor)
        toggle.performClick()
        chip.performClick()
        assertFalse(chip.isSelected)
        assertEquals(Color.parseColor("#17453D"), chip.currentTextColor)
        val plain = activity.findViewById<TextView>(R.id.native_example)
        assertEquals(Color.parseColor("#E4EFE8"), (plain.background as GradientDrawable).color!!.defaultColor)
        assertTrue(activity.findViewById<View>(R.id.press).background is RippleDrawable)
        controller.pause().stop().destroy()
    }

    @Test fun builderSupportsTransparentAndWhite() {
        val shape = DrawableCreator.Builder().setCornersRadius(12f)
            .setSolidColor(Color.WHITE).setPressedSolidColor(0, Color.WHITE).build() as GradientDrawable
        assertEquals(12f, shape.cornerRadius, 0.01f)
        assertEquals(0, shape.color!!.getColorForState(intArrayOf(android.R.attr.state_pressed), -1))
        assertEquals(Color.WHITE, shape.color!!.defaultColor)
        assertEquals(Color.WHITE, DrawableCreator.Builder().setSolidColor(Color.WHITE)
            .build().let { it as GradientDrawable }.color!!.defaultColor)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLinearAngleIsDiagnosed() {
        DrawableCreator.Builder().setGradientColor(Color.RED, Color.BLUE).setGradientAngle(17).build()
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun renderGalleryAndCheckPixels() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val root = controller.get().findViewById<View>(android.R.id.content)
        val w = 780
        val h = 1600
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, w, h)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        val output = File("build/reports/gallery.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val hero = root.findViewById<View>(R.id.hero)
        val y = hero.top + 48
        assertTrue(Color.green(bitmap.getPixel(100, y)) < Color.green(bitmap.getPixel(680, y)))
        assertEquals(Color.parseColor("#F7F6F1"), bitmap.getPixel(48, hero.top))
        controller.pause().stop().destroy()
    }
}
