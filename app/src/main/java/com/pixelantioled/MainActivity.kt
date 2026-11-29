package com.pixelantioled

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    private lateinit var slider: Slider
    private lateinit var chipGroup: ChipGroup
    private lateinit var switchReverse: MaterialSwitch

    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        slider = findViewById(R.id.sliderHz)
        chipGroup = findViewById(R.id.chipGroupPalette)
        switchReverse = findViewById(R.id.switchReverse)
        val hzLabel = findViewById<TextView>(R.id.hzLabel)

        val hz = prefs.getInt("hz", 10).coerceIn(1, 30)
        slider.value = hz.toFloat()
        hzLabel.text = getString(R.string.hz_label, hz)
        slider.addOnChangeListener { _, value, _ ->
            hzLabel.text = getString(R.string.hz_label, value.toInt())
        }

        chipGroup.check(
            when (prefs.getInt("palette", 0)) {
                1 -> R.id.chipRgbBw
                2 -> R.id.chipBw
                3 -> R.id.chipAll
                else -> R.id.chipRgb
            }
        )
        switchReverse.isChecked = prefs.getBoolean("reverse", false)

        findViewById<android.view.View>(R.id.cardTest).setOnClickListener {
            launchMode(ModeActivity.MODE_TEST)
        }
        findViewById<android.view.View>(R.id.cardPrevent).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.warn_title)
                .setMessage(R.string.warn_message)
                .setPositiveButton(R.string.start) { _, _ -> launchMode(ModeActivity.MODE_PREVENT) }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun launchMode(mode: Int) {
        val hz = slider.value.toInt().coerceIn(1, 30)
        val palette = when (chipGroup.checkedChipId) {
            R.id.chipRgbBw -> 1
            R.id.chipBw -> 2
            R.id.chipAll -> 3
            else -> 0
        }
        val reverse = switchReverse.isChecked
        prefs.edit()
            .putInt("hz", hz)
            .putInt("palette", palette)
            .putBoolean("reverse", reverse)
            .apply()

        startActivity(
            Intent(this, ModeActivity::class.java)
                .putExtra(ModeActivity.EXTRA_MODE, mode)
                .putExtra(ModeActivity.EXTRA_HZ, hz)
                .putExtra(ModeActivity.EXTRA_PALETTE, palette)
                .putExtra(ModeActivity.EXTRA_REVERSE, reverse)
        )
    }
}
