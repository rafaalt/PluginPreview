// =============================
// src/main/kotlin/com/gemper/pluginpreview/ui/PreviewPanel.kt
// =============================
package com.gemper.pluginpreview.ui

import java.awt.BorderLayout
import javax.swing.*

class PreviewPanel : JPanel(BorderLayout()) {
    private val hint = JLabel("Aguardando @Preview…")
    private val area = JTextArea().apply {
        isEditable = false
        lineWrap = false
        font = java.awt.Font("JetBrains Mono", java.awt.Font.PLAIN, 13)
    }

    init {
        val scroll = JScrollPane(area)
        add(hint, BorderLayout.NORTH)
        add(scroll, BorderLayout.CENTER)
    }

    fun setHint(text: String) { hint.text = text }
    fun setJson(json: String) { area.text = json }
}
