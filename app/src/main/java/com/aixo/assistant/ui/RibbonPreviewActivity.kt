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
 * four states can be captured without a live session. Tap the card to move to
 * the next state. Every screen it draws is labelled "preview", never presented
 * as a real session.
 */
class RibbonPreviewActivity : Activity() {

    private val states = intArrayOf(
        AixoRibbonView.REST,
        AixoRibbonView.LISTENING,
        AixoRibbonView.THINKING,
        AixoRibbonView.SPEAKING,
    )
    private val names = arrayOf("rest", "listening", "thinking", "speaking")
    private var index = 1
    private var label: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        index = when (intent?.getStringExtra("state")) {
            "rest" -> 0
            "thinking" -> 2
            "speaking" -> 3
            else -> 1
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F2F2F7"))
            setPadding((24 * d).toInt(), (24 * d).toInt(), (24 * d).toInt(), (24 * d).toInt())
        }
        val text = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#1D1D1F"))
            gravity = Gravity.CENTER
        }
        label = text
        val ribbon = AixoRibbonView(this).apply {
            layoutParams = LinearLayout.LayoutParams((120 * d).toInt(), (40 * d).toInt())
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding((20 * d).toInt(), (24 * d).toInt(), (20 * d).toInt(), (24 * d).toInt())
            addView(ribbon)
            addView(text)
            setOnClickListener {
                index = (index + 1) % states.size
                show()
            }
        }
        root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (170 * d).toInt()))
        setContentView(root)
        show()
    }

    private fun show() {
        AixoRibbonView.previewState = states[index]
        label?.text = "preview: " + names[index]
    }

    override fun onDestroy() {
        AixoRibbonView.previewState = -1
        super.onDestroy()
    }
}
