package com.swissbit.ishield.fido2companion

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/** Keep the blue app bar behind the status bar and the content clear of system bars. */
fun AppCompatActivity.applyAppBarInsets() {
    val content = findViewById<View>(android.R.id.content)
    val appBar = findViewById<View>(R.id.appBar)
    WindowCompat.getInsetsController(window, content).isAppearanceLightStatusBars = false
    ViewCompat.setOnApplyWindowInsetsListener(content) { view, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.updatePadding(left = insets.left, top = 0, right = insets.right, bottom = insets.bottom)
        appBar.updatePadding(top = insets.top)
        WindowInsetsCompat.CONSUMED
    }
    ViewCompat.requestApplyInsets(content)
}
