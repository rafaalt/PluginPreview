package com.gemper.pluginpreview.core

import org.jetbrains.kotlin.psi.*

object JsonGenerator {

    fun generateFromCall(call: KtCallExpression): String {
        return buildString { appendObject(call, indent = 0) }
    }

    // ----- helpers -----

    private fun StringBuilder.appendObject(call: KtCallExpression, indent: Int) {
        val args = call.valueArguments
        append("{\n")
        val entries = args.mapNotNull { arg ->
            val name = arg.getArgumentName()?.asName?.asString() ?: return@mapNotNull null
            val expr = arg.getArgumentExpression() ?: return@mapNotNull (name to "null")
            name to expressionToJson(expr, indent + 1)
        }
        entries.forEachIndexed { i, (k, v) ->
            append("  ".repeat(indent + 1))
            append("\"").append(k).append("\": ").append(v)
            if (i != entries.lastIndex) append(",")
            append("\n")
        }
        append("  ".repeat(indent)).append("}")
    }

    private fun expressionToJson(expr: KtExpression, indent: Int): String {
        return when (expr) {
            is KtStringTemplateExpression -> {
                // texto já vem com aspas; se for template com ${}, tratamos como string crua
                val raw = expr.text
                if (raw.startsWith("\"")) raw else quote(raw)
            }
            is KtConstantExpression -> expr.text // números, true/false, null
            is KtPrefixExpression -> {
                // números negativos (ex.: -10)
                val base = expr.baseExpression?.text ?: expr.text
                if (expr.operationToken.toString().contains("MINUS") &&
                    base.matches(Regex("\\d+(?:\\.\\d+)?"))
                ) "-$base" else quote(expr.text)
            }
            is KtCallExpression -> {
                // listOf()/arrayOf() -> JSON array
                val callee = expr.calleeExpression?.text
                if (callee == "listOf" || callee == "arrayOf") {
                    val items = expr.valueArguments.map { it.getArgumentExpression() }
                    val inner = items.map { e -> e?.let { expressionToJson(it, indent) } ?: "null" }
                    "[${inner.joinToString(", ")}]"
                } else {
                    // chamada de construtor -> objeto aninhado
                    buildString { appendObject(expr, indent) }
                }
            }
            is KtNameReferenceExpression -> {
                val name = expr.getReferencedName()
                if (name == "true" || name == "false" || name == "null") name else quote(name)
            }
            else -> {
                val t = expr.text
                when {
                    t.equals("true", true) || t.equals("false", true) -> t.lowercase()
                    t == "null" -> "null"
                    t.matches(Regex("-?\\d+(?:\\.\\d+)?")) -> t
                    t.startsWith("\"") && t.endsWith("\"") -> t
                    else -> quote(t)
                }
            }
        }
    }

    private fun quote(s: String): String =
        "\"" + s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\t", "\\t") + "\""
}
