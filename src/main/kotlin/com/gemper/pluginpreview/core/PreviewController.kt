// =============================
// src/main/kotlin/com/gemper/pluginpreview/core/PreviewController.kt
// =============================
package com.gemper.pluginpreview.core

import com.gemper.pluginpreview.ui.PreviewToolWindow
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerEvent
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import org.jetbrains.kotlin.psi.*
import java.util.regex.Pattern

@Service(Service.Level.PROJECT)
class PreviewController(private val project: Project) : Disposable {

    private val documentListener = object : DocumentListener {
        override fun documentChanged(event: DocumentEvent) {
            val psiMgr = PsiDocumentManager.getInstance(project)
            // Agende a leitura após o PSI estar consistente
            psiMgr.performLaterWhenAllCommitted {
                updatePreviewFrom(event.document)
            }
        }
    }

    init {
        // Atualiza quando muda o editor selecionado
        project.messageBus.connect(this).subscribe(
            FileEditorManagerListener.FILE_EDITOR_MANAGER,
            object : FileEditorManagerListener {
                override fun selectionChanged(event: FileEditorManagerEvent) {
                    val editor = FileEditorManager.getInstance(project).selectedTextEditor
                    val doc = editor?.document
                    if (doc != null) updatePreviewFrom(doc) else PreviewToolWindow.get(project)?.clear()
                }
            }
        )
        // Ouve mudanças em documentos
        com.intellij.openapi.editor.EditorFactory.getInstance()
            .eventMulticaster.addDocumentListener(documentListener, this)
    }

    private fun updatePreviewFrom(document: Document) {
        val psiMgr = PsiDocumentManager.getInstance(project)
        // Garante que o PSI reflete o texto atual
        psiMgr.commitDocument(document)

        val psi = psiMgr.getPsiFile(document) ?: return
        val ext = psi.fileType.defaultExtension
        if (ext != "kt" && ext != "kts") {
            PreviewToolWindow.get(project)?.clear()
            return
        }
        val (call, callText) = findPreviewCall(psi)
        if (call == null) {
            PreviewToolWindow.get(project)?.showHint("Adicione @Preview e uma chamada de construtor na linha seguinte para ver o JSON.")
            return
        }
        val json = JsonGenerator.generateFromCall(call)
        PreviewToolWindow.get(project)?.update(json, callText)
    }


    /**
     * Procura o primeiro bloco:
     *  @Preview
     *  MinhaClasse(nome="Kaio", idade=10)
     */
    private fun findPreviewCall(psiFile: PsiFile): Pair<KtCallExpression?, String?> {
        val text = psiFile.text

        // aceita @Preview e //@Preview
        val previewRegex = Regex("(?m)^(\\s*//\\s*)?@Preview\\s*$")
        val match = previewRegex.find(text) ?: return null to null

        // a partir do fim do @Preview, pule linhas vazias/comentários e capture a chamada até fechar parênteses
        var idx = match.range.last + 1
        // pular espaços, quebras e comentários de linha
        while (idx < text.length) {
            val c = text[idx]
            if (c == '\n' || c == '\r' || c.isWhitespace()) { idx++; continue }
            // comentários de linha
            if (c == '/' && idx + 1 < text.length && text[idx + 1] == '/') {
                // pula até o fim da linha
                while (idx < text.length && text[idx] != '\n') idx++
                continue
            }
            break
        }
        if (idx >= text.length) return null to null

        // agora esperamos algo como NomeCall( ... ) possivelmente em várias linhas
        val start = idx
        var depth = 0
        var inString = false
        var escape = false
        var sawOpeningParen = false

        while (idx < text.length) {
            val ch = text[idx]
            if (inString) {
                if (escape) {
                    escape = false
                } else {
                    if (ch == '\\') escape = true
                    else if (ch == '"') inString = false
                }
            } else {
                when (ch) {
                    '"' -> inString = true
                    '(' -> { depth++; sawOpeningParen = true }
                    ')' -> { if (depth > 0) depth-- }
                    // se encontramos ; antes de abrir parênteses, provavelmente não é um call válido
                    ';' -> if (!sawOpeningParen) return null to null
                }
                // terminou a chamada quando fechou tudo após ter aberto pelo menos um '('
                if (sawOpeningParen && depth == 0) {
                    idx++ // incluir ')'
                    break
                }
            }
            idx++
        }

        if (!sawOpeningParen) return null to null
        val callText = text.substring(start, idx).trim()
        if (callText.isEmpty()) return null to null

        val factory = KtPsiFactory(psiFile.project, markGenerated = false)
        val expr = factory.createExpressionIfPossible(callText)
        val call = expr as? KtCallExpression
        return call to callText
    }



    // PreviewController.kt
    fun refreshSelectedEditor() {
        val editor = FileEditorManager.getInstance(project).selectedTextEditor ?: return
        val doc = editor.document
        PsiDocumentManager.getInstance(project).performLaterWhenAllCommitted {
            updatePreviewFrom(doc)
        }
    }


    override fun dispose() {}
}







