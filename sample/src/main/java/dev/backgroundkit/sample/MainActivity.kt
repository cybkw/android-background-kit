package dev.backgroundkit.sample

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.noober.background.BackgroundLibrary

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // BL 控件无需初始化。示例中的普通 TextView 通过工厂接入。
        val inflater = BackgroundLibrary.inject(this)
        super.onCreate(savedInstanceState)
        setContentView(inflater.inflate(R.layout.gallery, findViewById(android.R.id.content), false))
        val chip = findViewById<TextView>(R.id.chip)
        chip.isSelected = savedInstanceState?.getBoolean("selected") ?: true
        chip.setOnClickListener { it.isSelected = !it.isSelected }
        findViewById<TextView>(R.id.toggle).setOnClickListener {
            chip.isEnabled = !chip.isEnabled
            (it as TextView).setText(if (chip.isEnabled) R.string.disable else R.string.enable)
        }
        chip.isEnabled = savedInstanceState?.getBoolean("enabled") ?: true
        findViewById<TextView>(R.id.toggle).setText(if (chip.isEnabled) R.string.disable else R.string.enable)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        val chip = findViewById<TextView>(R.id.chip)
        outState.putBoolean("selected", chip.isSelected)
        outState.putBoolean("enabled", chip.isEnabled)
        super.onSaveInstanceState(outState)
    }
}
