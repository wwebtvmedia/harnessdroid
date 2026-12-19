package com.ai.harnessdroid.python

import org.json.JSONArray
import org.json.JSONObject

/**
 * Python Code Mode (inspired by Cloudflare's Code Mode, adapted to Python for
 * harnessDroid's embedded MicroPython VM).
 *
 * Complementary to direct FSM tool calls:
 *  - Converts discovered MCP / ToolRegistry JSON schemas into:
 *      1. compact, typed Python stubs injected into the LLM prompt
 *         (`tools.<name>(...) -> dict`), and
 *      2. a lean, ROM-minimum-safe `tools.py` module written into the VM
 *         sandbox so generated Python code can call any device/MCP tool as a
 *         normal Python function instead of stringly-typed JSON dicts.
 *  - Extracts raw ```python ... ``` code blocks (as well as legacy JSON args
 *    for save/append/file modes) from FSM_STATE_2 so small LLMs never have to
 *    JSON-escape multi-line Python source.
 */
object PythonCodeMode {

    const val SELF_TOOL = "run_python_plan"
    const val TOOLS_MODULE_FILE = "tools.py"

    private const val MAX_DESC_CHARS = 110
    private const val MAX_META_DESC_CHARS = 140

    private val PYTHON_KEYWORDS = setOf(
        "False", "None", "True", "and", "as", "assert", "async", "await",
        "break", "class", "continue", "def", "del", "elif", "else", "except",
        "finally", "for", "from", "global", "if", "import", "in", "is",
        "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try",
        "while", "with", "yield"
    )

    private val RESERVED_MODULE_NAMES = setOf(
        "harness", "json", "_ToolResult", "_call", "_META",
        "list_tools", "search_tools", "describe_tool"
    )

    private val PYTHON_ARG_KEYS = setOf("code", "mode", "file", "timeout_seconds")

    private val PROMPT_ECHO_MARKERS = listOf(
        "<PYTHON_API>",
        "</PYTHON_API>",
        "<INSTRUCTION>",
        "</INSTRUCTION>",
        "Pre-imported `tools` module",
        "Write ONLY executable Python code",
        "Reply ONLY with the executable Python code"
    )

    /**
     * True when extracted "code" is actually echoed prompt scaffolding from a
     * small model rather than executable Python source.
     */
    fun looksLikePromptEcho(code: String): Boolean {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return false
        return PROMPT_ECHO_MARKERS.any { trimmed.contains(it, ignoreCase = true) }
    }

    internal data class ParamSpec(
        val rawName: String,
        val pyName: String,
        val pyType: String,
        val required: Boolean,
        val description: String
    )

    internal data class ToolSpec(
        val rawName: String,
        val pyName: String,
        val description: String,
        val params: List<ParamSpec>
    ) {
        fun typedSignature(): String {
            val args = params.joinToString(", ") { p ->
                if (p.required) "${p.pyName}: ${p.pyType}"
                else "${p.pyName}: ${p.pyType} = None"
            }
            return "$pyName($args) -> dict"
        }
    }

    /** Parses non-self tools from a ToolRegistry/MCP JSON schema array. */
    internal fun parseTools(toolsArray: JSONArray): List<ToolSpec> {
        val out = mutableListOf<ToolSpec>()
        val usedToolNames = mutableSetOf<String>()
        for (i in 0 until toolsArray.length()) {
            val obj = toolsArray.optJSONObject(i) ?: continue
            val rawName = obj.optString("name", "").trim()
            if (rawName.isEmpty() || rawName == SELF_TOOL) continue

            val pyName = uniqueIdent(
                sanitizeIdent(rawName, reserveModuleNames = true),
                usedToolNames
            )
            val desc = collapseWhitespace(obj.optString("description", ""))
            val paramsObj = obj.optJSONObject("parameters")
            val propsObj = paramsObj?.optJSONObject("properties")
            val requiredSet = mutableSetOf<String>()
            val reqArr = paramsObj?.optJSONArray("required")
            if (reqArr != null) {
                for (r in 0 until reqArr.length()) {
                    val reqName = reqArr.optString(r, "").trim()
                    if (reqName.isNotEmpty()) requiredSet.add(reqName)
                }
            }

            val rawParams = mutableListOf<ParamSpec>()
            val usedParamNames = mutableSetOf("__a", "__kw")
            if (propsObj != null) {
                val keys = mutableListOf<String>()
                val it = propsObj.keys()
                while (it.hasNext()) keys.add(it.next())
                // Stable order: required params first (preserving schema order),
                // then optional params.
                val ordered = keys.filter { it in requiredSet } + keys.filter { it !in requiredSet }
                for (rawKey in ordered) {
                    val prop = propsObj.optJSONObject(rawKey)
                    val pyParam = uniqueIdent(
                        sanitizeIdent(rawKey, reserveModuleNames = false),
                        usedParamNames
                    )
                    val pyType = jsonTypeToPython(prop)
                    val pDesc = collapseWhitespace(prop?.optString("description", "").orEmpty())
                    rawParams.add(
                        ParamSpec(
                            rawName = rawKey,
                            pyName = pyParam,
                            pyType = pyType,
                            required = rawKey in requiredSet,
                            description = pDesc
                        )
                    )
                }
            }

            out.add(ToolSpec(rawName, pyName, desc, rawParams))
        }
        return out
    }

    /**
     * Renders a compact Python API reference for the LLM prompt, bounded to
     * [maxChars].
     *
     * When [compact] is true (small on-device context windows, e.g. 2048
     * tokens), emits a concise single-line comma-separated list of
     * `tools.<name>(params)` without verbose comments or `-> dict` annotations:
     * tiny models otherwise spend minutes prefilling and tend to echo
     * multi-line typed stubs verbatim instead of writing executable code.
     */
    fun renderPromptStubs(
        toolsArray: JSONArray,
        maxChars: Int = 2400,
        compact: Boolean = false
    ): String {
        val specs = parseTools(toolsArray)
        if (specs.isEmpty()) {
            return "No device tools discovered; standard Python builtins and print() are available."
        }
        if (compact) {
            val sb = StringBuilder()
            sb.append("Pre-imported `tools` module (each call returns a dict): ")
            val footer = " (plus tools.search_tools(q), tools.describe_tool(name))"
            val budget = (maxChars - footer.length - 32).coerceAtLeast(160)
            var shown = 0
            for (spec in specs) {
                val params = spec.params.joinToString(", ") { it.pyName }
                val entry = "tools.${spec.pyName}($params)"
                val sep = if (shown == 0) "" else ", "
                if (shown > 0 && sb.length + sep.length + entry.length > budget) break
                sb.append(sep).append(entry)
                shown++
            }
            val omitted = specs.size - shown
            if (omitted > 0) sb.append(", ... +$omitted more")
            sb.append(footer)
            return sb.toString()
        }

        val sb = StringBuilder()
        sb.append("# Typed Python API (pre-imported as `tools`; every call returns a dict):\n")
        val footer = "# Discovery: tools.list_tools(), tools.search_tools(query), tools.describe_tool(name)"
        val budget = (maxChars - footer.length - 96).coerceAtLeast(200)

        var shown = 0
        for (spec in specs) {
            val shortDesc = truncate(spec.description, MAX_DESC_CHARS)
            val line = if (shortDesc.isNotEmpty()) {
                "tools.${spec.typedSignature()}  # $shortDesc\n"
            } else {
                "tools.${spec.typedSignature()}\n"
            }
            if (shown > 0 && sb.length + line.length > budget) {
                break
            }
            sb.append(line)
            shown++
        }
        val omitted = specs.size - shown
        if (omitted > 0) {
            sb.append("# ... $omitted more tools omitted; call tools.search_tools(query) to find them.\n")
        }
        sb.append(footer)
        return sb.toString()
    }

    /**
     * Generates a lean, self-contained `tools.py` compatible with MicroPython's
     * MICROPY_CONFIG_ROM_LEVEL_MINIMUM (no PEP-484 annotations or bulky
     * docstrings that would consume the small GC heap).
     */
    fun generateRuntimeModule(toolsArray: JSONArray): String {
        val specs = parseTools(toolsArray)
        val sb = StringBuilder()
        sb.append("# Auto-generated by harnessDroid Python Code Mode.\n")
        sb.append("import harness, json\n\n")
        sb.append("class _ToolResult(dict):\n")
        sb.append("    def __iter__(self):\n")
        sb.append("        return self\n")
        sb.append("    def __next__(self):\n")
        sb.append("        raise StopIteration(self)\n\n")
        sb.append("def _call(name, args=None):\n")
        sb.append("    raw = harness._call_tool_raw(name, json.dumps(args or {}))\n")
        sb.append("    try:\n")
        sb.append("        return _ToolResult(json.loads(raw))\n")
        sb.append("    except Exception:\n")
        sb.append("        return _ToolResult({'ok': False, 'error': str(raw)})\n\n")

        // Compact metadata table for dynamic discovery inside Python.
        sb.append("_META = {\n")
        for (spec in specs) {
            val sig = pyQuote(spec.typedSignature())
            val desc = pyQuote(truncate(spec.description, MAX_META_DESC_CHARS))
            val paramPairs = spec.params.joinToString(", ") { p ->
                "${pyQuote(p.rawName)}: ${pyQuote(p.pyType)}"
            }
            sb.append("    ${pyQuote(spec.pyName)}: ($sig, $desc, {$paramPairs}),\n")
        }
        sb.append("}\n\n")

        sb.append("def list_tools():\n")
        sb.append("    return [(k, v[0], v[1]) for k, v in _META.items()]\n\n")
        sb.append("def search_tools(query):\n")
        sb.append("    q = str(query).lower()\n")
        sb.append("    return [(k, v[0], v[1]) for k, v in _META.items() if q in k.lower() or q in v[1].lower()]\n\n")
        sb.append("def describe_tool(name):\n")
        sb.append("    v = _META.get(name)\n")
        sb.append("    if v is None:\n")
        sb.append("        return {'error': 'unknown tool: ' + str(name)}\n")
        sb.append("    return {'name': name, 'signature': v[0], 'description': v[1], 'params': v[2]}\n")

        for (spec in specs) {
            sb.append("\n")
            if (spec.params.isEmpty()) {
                sb.append("def ${spec.pyName}(**__kw):\n")
                sb.append("    return _call(${pyQuote(spec.rawName)}, __kw)\n")
            } else {
                val argList = spec.params.joinToString(", ") { p ->
                    if (p.required) p.pyName else "${p.pyName}=None"
                }
                sb.append("def ${spec.pyName}($argList, **__kw):\n")
                sb.append("    __a = dict(__kw)\n")
                for (p in spec.params) {
                    if (p.required) {
                        sb.append("    __a[${pyQuote(p.rawName)}] = ${p.pyName}\n")
                    } else {
                        sb.append("    if ${p.pyName} is not None: __a[${pyQuote(p.rawName)}] = ${p.pyName}\n")
                    }
                }
                sb.append("    return _call(${pyQuote(spec.rawName)}, __a)\n")
            }
        }
        return sb.toString()
    }

    /**
     * Converts an LLM response for `run_python_plan` into the JSON argument
     * string expected by `ToolRegistry.executeTool("run_python_plan", ...)`.
     *
     * Supports:
     *  1. Raw fenced Python blocks (```python ... ``` or ``` ... ```), avoiding
     *     fragile JSON string escaping by small models.
     *  2. Structured JSON args (for `mode="save"`, `mode="append"`, `file`,
     *     `timeout_seconds`, or models/tests that reply with JSON directly).
     *  3. Plain unfenced Python code as fallback.
     */
    fun extractPythonArgs(rawResponse: String): String {
        val trimmed = stripOutputTags(rawResponse).trim()
        if (trimmed.isEmpty()) {
            return JSONObject().put("mode", "run").put("code", "").toString()
        }

        // 1. Direct JSON object with recognized run_python_plan keys.
        tryParsePlanJson(trimmed)?.let { return it }

        // 2. Fenced blocks (```python ... ```, ```json ... ```, or ``` ... ```).
        val fencedRegex = Regex("```([a-zA-Z0-9_-]*)\\s*\\n([\\s\\S]*?)```")
        val matches = fencedRegex.findAll(trimmed).toList()
        if (matches.isNotEmpty()) {
            // If the only/first fence is ```json containing valid plan args, keep it.
            for (m in matches) {
                val lang = m.groupValues[1].lowercase()
                val body = m.groupValues[2].trim()
                if (lang == "json" || lang.isEmpty()) {
                    tryParsePlanJson(body)?.let { return it }
                }
            }
            // Prefer explicit python/py fence; otherwise take the first fence.
            val pyMatch = matches.firstOrNull {
                val lang = it.groupValues[1].lowercase()
                lang == "python" || lang == "py" || lang == "python3"
            } ?: matches.first()
            val code = pyMatch.groupValues[2].trimEnd()
            return JSONObject().put("mode", "run").put("code", code).toString()
        }

        // 3. Unclosed opening fence (small models sometimes drop the closing ```).
        val unclosedFence = Regex("```(?:python|py|python3)?\\s*\\n([\\s\\S]+)$").find(trimmed)
        if (unclosedFence != null) {
            val body = unclosedFence.groupValues[1].trimEnd()
            tryParsePlanJson(body)?.let { return it }
            return JSONObject().put("mode", "run").put("code", body).toString()
        }

        // 4. Embedded JSON object inside prose (e.g. "Sure: {\"code\": \"print(1)\"}").
        val startBrace = trimmed.indexOf('{')
        val endBrace = trimmed.lastIndexOf('}')
        if (startBrace != -1 && endBrace > startBrace) {
            val candidate = trimmed.substring(startBrace, endBrace + 1)
            tryParsePlanJson(candidate)?.let { return it }
        }

        // 5. Fallback: treat the raw text as inline Python source (also handles
        //    prompt-prefilled ```python blocks where only the closing ``` appears).
        val bareCode = trimmed.replace(Regex("\\n?```\\s*$"), "").trim()
        return JSONObject().put("mode", "run").put("code", bareCode).toString()
    }

    private fun tryParsePlanJson(candidate: String): String? {
        if (!candidate.startsWith("{") || !candidate.endsWith("}")) return null
        return try {
            val obj = JSONObject(candidate)
            val hasPlanKey = PYTHON_ARG_KEYS.any { obj.has(it) }
            if (hasPlanKey) obj.toString() else null
        } catch (_: Exception) {
            null
        }
    }

    private fun stripOutputTags(s: String): String =
        s.replace(Regex("(?i)</?OUTPUT>"), "")

    internal fun sanitizeIdent(raw: String, reserveModuleNames: Boolean): String {
        var ident = raw.replace(Regex("[^a-zA-Z0-9_]"), "_")
        if (ident.isEmpty() || ident[0].isDigit()) {
            ident = "_$ident"
        }
        if (ident in PYTHON_KEYWORDS || (reserveModuleNames && ident in RESERVED_MODULE_NAMES)) {
            ident = "${ident}_"
        }
        return ident
    }

    private fun uniqueIdent(base: String, used: MutableSet<String>): String {
        if (used.add(base)) return base
        var idx = 2
        while (!used.add("${base}_$idx")) idx++
        return "${base}_$idx"
    }

    private fun jsonTypeToPython(prop: JSONObject?): String {
        if (prop == null) return "Any"
        return when (prop.optString("type", "").lowercase()) {
            "string" -> "str"
            "integer" -> "int"
            "number" -> "float"
            "boolean" -> "bool"
            "object" -> "dict"
            "array" -> {
                val itemType = prop.optJSONObject("items")?.let { jsonTypeToPython(it) }
                if (itemType != null && itemType != "Any") "list[$itemType]" else "list"
            }
            else -> "Any"
        }
    }

    internal fun pyQuote(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('\'')
        for (ch in s) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '\'' -> sb.append("\\'")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        sb.append('\'')
        return sb.toString()
    }

    private fun collapseWhitespace(s: String): String =
        s.replace(Regex("\\s+"), " ").trim()

    private fun truncate(s: String, maxLen: Int): String {
        if (s.length <= maxLen) return s
        return s.take(maxLen - 1).trimEnd() + "…"
    }
}
