// =============================
// src/main/kotlin/com/gemper/pluginpreview/core/JsonGenerator.kt
// =============================
package com.gemper.pluginpreview.core

import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtValueArgument

object JsonGenerator {
    fun generateFromCall(call: KtCallExpression): String {
        val args = call.valueArguments
        val entries = args.mapNotNull { toPair(it) }
        val body = entries.joinToString(",\n") { (k, v) -> "    \"$k\": $v" }
        return """
            |{
            |$body
            |}
        """.trimMargin()
    }

    private fun toPair(arg: KtValueArgument): Pair<String, String>? {
        val name = arg.getArgumentName()?.asName?.asString() ?: return null
        val valueExpr = arg.getArgumentExpression()?.text ?: return name to "null"
        val jsonValue = when {
            valueExpr.startsWith("\"") && valueExpr.endsWith("\"") -> valueExpr // já é string literal
            valueExpr.equals("true", true) || valueExpr.equals("false", true) -> valueExpr.lowercase()
            valueExpr.matches(Regex("-?\\d+(?:\\.\\d+)?")) -> valueExpr // número
            else -> "\"" + valueExpr + "\"" // fallback: trata como string
        }
        return name to jsonValue
    }
}