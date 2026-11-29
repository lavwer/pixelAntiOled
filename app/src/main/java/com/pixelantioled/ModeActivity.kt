package com.pixelantioled

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class ModeActivity : AppCompatActivity() {

    private lateinit var screen: ScreenView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 28) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= 30) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            window.attributes = lp
        }

        val mode = intent.getIntExtra(EXTRA_MODE, MODE_TEST)
        val hz = intent.getIntExtra(EXTRA_HZ, 10)
        val palette = intent.getIntExtra(EXTRA_PALETTE, 0)
        val reverse = intent.getBooleanExtra(EXTRA_REVERSE, false)
        val step = savedInstanceState?.getInt(STATE_STEP, 0) ?: 0

        screen = ScreenView(this, mode, hz, palette, reverse, step)
        screen.onExit = { finish() }
        setContentView(screen)

        ViewCompat.setOnApplyWindowInsetsListener(screen) { _, insets ->
            if (insets.isVisible(WindowInsetsCompat.Type.systemBars())) {
                screen.post { hideSystemUi() }
            }
            insets
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })

        hideSystemUi()
    }

    private fun hideSystemUi() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        screen.start()
    }

    override fun onPause() {
        screen.stop()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_STEP, screen.step)
    }

    companion object {
        const val MODE_TEST = 0
        const val MODE_PREVENT = 1
        const val EXTRA_MODE = "mode"
        const val EXTRA_HZ = "hz"
        const val EXTRA_PALETTE = "palette"
        const val EXTRA_REVERSE = "reverse"
        private const val STATE_STEP = "step"
    }
}
