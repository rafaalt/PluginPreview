// =============================
// src/main/kotlin/com/gemper/pluginpreview/ui/PreviewToolWindowFactory.kt
// =============================
package com.gemper.pluginpreview.ui

import com.gemper.pluginpreview.ui.PreviewPanel
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class PreviewToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = PreviewPanel()
        PreviewToolWindow.install(project, panel)

        // Inicializa o service E força um refresh inicial
        val svc = project.getService(com.gemper.pluginpreview.core.PreviewController::class.java)
        svc.refreshSelectedEditor()

        val content = ContentFactory.getInstance().createContent(panel, "JSON", false)
        toolWindow.contentManager.addContent(content)
    }
}
