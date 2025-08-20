package com.gemper.pluginpreview.core

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class PreviewStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        // Força o service a iniciar no carregamento do projeto
        project.getService(PreviewController::class.java)
    }
}
