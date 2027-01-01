// SPDX-License-Identifier: Apache-2.0
// Aixo: hidden preview screen for the ribbon indicator. Not in the launcher.

package com.aixo.assistant.ui

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.aixo.assistant.overlay.AixoRibbonView

/**
 * Shows the ribbon in one state, driven by the synthetic preview harness, so the
 * four states can be captured without a live session. Every screen it draws is
 * labelled "preview", never presented as a real session.
 */
class RibbonPreviewActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        val state = when (intent?.getStringExtra("state")) {
            "rest" -> AixoRibbonView.REST
            "thinking" -> AixoRibbonView.THINKING
            "speaking" -> AixoRibbonView.SPEAKING
            else -> AixoRibbonView.LISTENING
        }
        AixoRibbonView.previewState = state

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F2F2F7"))
            setPadding((24 * d).toInt(), (24 * d).toInt(), (24 * d).toInt(), (24 * d).toInt())
        }
        val label = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#1D1D1F"))
            gravity = Gravity.CENTER
            text = "preview: " + when (state) {
                AixoRibbonView.REST -> "rest"
                AixoRibbonView.THINKING -> "thinking"
                AixoRibbonView.SPEAKING -> "speaking"
                else -> "listening"
            }
        }
        val ribbon = AixoRibbonView(this).apply {
            layoutParams = LinearLayout.LayoutParams((120 * d).toInt(), (40 * d).toInt())
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding((20 * d).toInt(), (24 * d).toInt(), (20 * d).toInt(), (24 * d).toInt())
            addView(ribbon)
            addView(label)
            setOnClickListener { finish() }
        }
        root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (170 * d).toInt()))
        setContentView(root)
    }

    override fun onDestroy() {
        AixoRibbonView.previewState = -1
        super.onDestroy()
    }
}
