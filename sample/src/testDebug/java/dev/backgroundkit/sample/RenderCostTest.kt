package dev.backgroundkit.sample

import com.noober.background.drawable.DrawableCreator.Builder
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RenderCostTest {
    @Volatile private var result: Any? = null

    @Test fun builderCost() {
        val bean = Class.forName("java.lang.management.ManagementFactory").getMethod("getThreadMXBean").invoke(null)
        val read = Class.forName("com.sun.management.ThreadMXBean").getMethod("getThreadAllocatedBytes", Long::class.javaPrimitiveType)
        val id = Thread.currentThread().id
        fun measure(label: String, build: () -> Any) {
            repeat(3000) { result = build() }
            val samples = List(9) {
                val before = (read.invoke(bean, id) as Long)
                val start = System.nanoTime()
                repeat(1000) { result = build() }
                val ns = System.nanoTime() - start
                ns / 1000 to ((read.invoke(bean, id) as Long) - before) / 1000
            }
            println("COST $label ns/op=${samples.map { it.first }.sorted()[4]} bytes/op=${samples.map { it.second }.sorted()[4]}")
        }
        measure("simple") { Builder().setSolidColor(-1).setCornersRadius(12f).build() }
        measure("state") { Builder().setPressedSolidColor(0, -1).setStrokeWidth(2f).setStrokeColor(-1).build() }
    }
}
