// =============================
// src/main/kotlin/com/gemper/pluginpreview/ui/PreviewToolWindow.kt
// =============================
package com.gemper.pluginpreview.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key

class PreviewToolWindow private constructor(private val panel: PreviewPanel) {
    fun update(json: String, header: String?) {
        panel.setHint(header ?: "Preview")
        panel.setJson(json)
    }
    fun clear() { panel.setHint("Sem preview para este arquivo."); panel.setJson("") }
    fun showHint(text: String) { panel.setHint(text) }

    companion object {
        private val KEY = Key.create<PreviewToolWindow>("pluginpreview.toolwindow")
        fun install(project: Project, panel: PreviewPanel) { project.putUserData(KEY, PreviewToolWindow(panel)) }
        fun get(project: Project): PreviewToolWindow? = project.getUserData(KEY)
    }
}