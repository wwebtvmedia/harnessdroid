package com.ai.harnessdroid.python

import com.ai.harnessdroid.core.AgentLoop
import com.ai.harnessdroid.core.ForensicLogger
import com.ai.harnessdroid.core.SessionEvent
import com.ai.harnessdroid.core.SessionPersistence
import com.ai.harnessdroid.llm.LLMClient
import com.ai.harnessdroid.tools.ToolRegistry
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PythonCodeModeTest {

    private fun sampleSchemas(): JSONArray = JSONArray().apply {
        put(JSONObject("""
            {
                "name": "get_os_info",
                "description": "Get device OS version and model.",
                "parameters": { "type": "object", "properties": {} }
            }
        """.trimIndent()))
        put(JSONObject("""
            {
                "name": "list_installed_apps",
                "description": "Lists installed apps, paginated.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "offset": { "type": "integer", "description": "Skip count" },
                        "limit": { "type": "integer", "description": "Page size" }
                    }
                }
            }
        """.trimIndent()))
        put(JSONObject("""
            {
                "name": "search-mail",
                "description": "Search 'quoted' mail\nwith newlines.",
                "parameters": {
                    "type": "object",
                    "properties": {
                        "limit": { "type": "integer" },
                        "from": { "type": "string" },
                        "tags": { "type": "array", "items": { "type": "string" } }
                    },
                    "required": ["from"]
                }
            }
        """.trimIndent()))
        put(JSONObject("""
            {
                "name": "run_python_plan",
                "description": "Run python code.",
                "parameters": {
                    "type": "object",
                    "properties": { "code": { "type": "string" } }
                }
            }
        """.trimIndent()))
    }

    @Test
    fun renderPromptStubsEmitsTypedPythonSignaturesAndSkipsSelf() {
        val stubs = PythonCodeMode.renderPromptStubs(sampleSchemas(), maxChars = 4000)
        assertTrue(stubs.contains("tools.get_os_info() -> dict"))
        assertTrue(stubs.contains("tools.list_installed_apps(offset: int = None, limit: int = None) -> dict"))
        // Required param (`from` -> sanitized `from_`) comes before optional params.
        assertTrue(stubs.contains("tools.search_mail(from_: str, limit: int = None, tags: list[str] = None) -> dict"))
        assertFalse("run_python_plan must not expose itself inside Python", stubs.contains("tools.run_python_plan"))
        assertTrue(stubs.contains("tools.search_tools(query)"))
    }

    @Test
    fun renderPromptStubsCompactModeAvoidsMultilineTypedStubs() {
        val compact = PythonCodeMode.renderPromptStubs(sampleSchemas(), maxChars = 700, compact = true)
        assertFalse("compact mode should be single-line without -> dict", compact.contains("-> dict"))
        assertTrue(compact.contains("tools.get_os_info()"))
        assertTrue(compact.contains("tools.list_installed_apps(offset, limit)"))
        assertTrue(compact.contains("tools.search_mail(from_, limit, tags)"))
        assertFalse(compact.contains("run_python_plan"))
    }

    @Test
    fun renderPromptStubsRespectsMaxCharsBudget() {
        val many = JSONArray()
        for (i in 1..40) {
            many.put(JSONObject().apply {
                put("name", "mcp_tool_$i")
                put("description", "A somewhat verbose description for tool number $i in the registry.")
                put("parameters", JSONObject("""{"type":"object","properties":{"q":{"type":"string"}}}"""))
            })
        }
        val stubs = PythonCodeMode.renderPromptStubs(many, maxChars = 600)
        assertTrue("stubs should stay near budget, got ${stubs.length}", stubs.length <= 720)
        assertTrue(stubs.contains("more tools omitted"))
        assertTrue(stubs.contains("tools.search_tools(query)"))
    }

    @Test
    fun generateRuntimeModuleMapsSanitizedIdentifiersBackToRawNames() {
        val module = PythonCodeMode.generateRuntimeModule(sampleSchemas())
        assertTrue(module.contains("def list_tools():"))
        assertTrue(module.contains("def search_tools(query):"))
        assertTrue(module.contains("def describe_tool(name):"))
        assertTrue(module.contains("def get_os_info(**__kw):"))
        assertTrue(module.contains("return _call('get_os_info', __kw)"))
        // Hyphenated tool & keyword param keep raw MCP names at runtime.
        assertTrue(module.contains("def search_mail(from_, limit=None, tags=None, **__kw):"))
        assertTrue(module.contains("__a['from'] = from_"))
        assertTrue(module.contains("if limit is not None: __a['limit'] = limit"))
        assertTrue(module.contains("return _call('search-mail', __a)"))
        // Quotes and newlines in descriptions are escaped cleanly.
        assertTrue(module.contains("Search \\'quoted\\' mail with newlines."))
        assertFalse(module.contains("def run_python_plan"))
    }

    @Test
    fun extractPythonArgsParsesFencedPythonWithoutJsonEscaping() {
        val reply = """
            Sure, here is the script:
            ```python
            res = tools.get_os_info()
            print("OS:", res.get("model", "unknown"))
            ```
        """.trimIndent()
        val json = JSONObject(PythonCodeMode.extractPythonArgs(reply))
        assertEquals("run", json.getString("mode"))
        assertEquals(
            "res = tools.get_os_info()\nprint(\"OS:\", res.get(\"model\", \"unknown\"))",
            json.getString("code")
        )
    }

    @Test
    fun extractPythonArgsPreservesStructuredJsonForSaveAppendModes() {
        val raw = """{"mode":"save","file":"plans/check.py","code":"print(1)\n"}"""
        val json = JSONObject(PythonCodeMode.extractPythonArgs(raw))
        assertEquals("save", json.getString("mode"))
        assertEquals("plans/check.py", json.getString("file"))
        assertEquals("print(1)\n", json.getString("code"))

        val fencedJson = "```json\n$raw\n```"
        val json2 = JSONObject(PythonCodeMode.extractPythonArgs(fencedJson))
        assertEquals("save", json2.getString("mode"))
        assertEquals("plans/check.py", json2.getString("file"))
    }

    @Test
    fun extractPythonArgsHandlesUnclosedFenceAndBareCode() {
        val unclosed = "```python\nprint(sum(range(1, 11)))"
        val j1 = JSONObject(PythonCodeMode.extractPythonArgs(unclosed))
        assertEquals("print(sum(range(1, 11)))", j1.getString("code"))

        val bare = "print(42)"
        val j2 = JSONObject(PythonCodeMode.extractPythonArgs(bare))
        assertEquals("run", j2.getString("mode"))
        assertEquals("print(42)", j2.getString("code"))

        val prefilledClosingOnly = "print(sum(range(1, 11)))\n```"
        val j3 = JSONObject(PythonCodeMode.extractPythonArgs(prefilledClosingOnly))
        assertEquals("run", j3.getString("mode"))
        assertEquals("print(sum(range(1, 11)))", j3.getString("code"))
    }

    @Test
    fun vmToolResultCapScalesWithHeapAndClampsSafely() {
        assertEquals(6_000, PythonSettings.effectiveVmToolResultChars(16))
        assertEquals(16_384, PythonSettings.effectiveVmToolResultChars(64))
        assertEquals(32_768, PythonSettings.effectiveVmToolResultChars(256))
        assertEquals(32_768, PythonSettings.effectiveVmToolResultChars(1024))
    }

    @Test
    fun agentLoopSyncsToolsModuleAndUsesPythonCodeModeInState2() = runBlocking {
        val tmp = File(System.getProperty("java.io.tmpdir"), "hd_codemode_loop_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val fakeEngine = object : PythonEngine(null, ForensicLogger(null), null) {
            override val sandboxDir: File = tmp
            override fun start(): Boolean = true
            var lastExecutedSource: String? = null
            override suspend fun exec(source: String, name: String, timeoutOverrideMs: Int?): ExecResult {
                lastExecutedSource = source
                return ExecResult(true, "55\n", null)
            }
        }
        val registry = object : ToolRegistry(null, null) {
            override suspend fun discoverAndBindTools(): String {
                val schemas = sampleSchemas()
                pythonEngine?.syncToolsModule(schemas)
                return schemas.toString()
            }
        }.also { it.pythonEngine = fakeEngine }

        var capturedState2Prompt = ""
        val mockLlm = object : LLMClient(null) {
            private var picked = false
            override suspend fun generateText(prompt: String): String = when {
                prompt.contains("Android capability planner") -> "[]"
                prompt.contains("clarifying question") -> "NO_QUESTION"
                prompt.contains("which tool do you choose to use next") -> {
                    if (!picked) {
                        picked = true
                        "<PLAN>\n1. Compute with Python.\nharness have to use run_python_plan\n</PLAN>"
                    } else {
                        "<PLAN>\nNONE\n</PLAN>"
                    }
                }
                prompt.contains("<PYTHON_API>") -> {
                    capturedState2Prompt = prompt
                    "```python\ninfo = tools.get_os_info()\nprint(sum(range(1, 11)))\n```"
                }
                else -> "The sum is 55."
            }
        }

        val persistence = object : SessionPersistence(null, "codemode_test") {
            override suspend fun flushLog(log: List<SessionEvent>) {}
            override suspend fun loadLog(): MutableList<SessionEvent> = mutableListOf()
        }
        val loop = AgentLoop(mockLlm, registry, persistence, ForensicLogger(null))
        val answer = loop.runTask("Sum 1 to 10 in Python", maxTurns = 4)

        assertTrue("Final answer should mention 55, got: $answer", answer.contains("55"))
        // tools.py was generated and synced to sandboxDir.
        val toolsPy = File(tmp, PythonCodeMode.TOOLS_MODULE_FILE)
        assertTrue("tools.py must be synced into sandboxDir", toolsPy.isFile)
        val moduleText = toolsPy.readText()
        assertTrue(moduleText.contains("def get_os_info("))
        assertTrue(moduleText.contains("def search_mail("))
        // FSM_STATE_2 received compact Python API stubs (for 2048-token default context).
        assertTrue(capturedState2Prompt.contains("tools.get_os_info()"))
        assertTrue(capturedState2Prompt.contains("tools.list_installed_apps("))
        // Code extracted cleanly from the fenced ```python block and passed to PythonEngine.
        assertEquals(
            "info = tools.get_os_info()\nprint(sum(range(1, 11)))",
            fakeEngine.lastExecutedSource
        )
    }

    @Test
    fun agentLoopCompactPromptAndPythonRepairRetryUseFixErrorAndTemperature() = runBlocking {
        val tmp = File(System.getProperty("java.io.tmpdir"), "hd_codemode_retry_test").apply {
            deleteRecursively()
            mkdirs()
        }
        var runCount = 0
        val fakeEngine = object : PythonEngine(null, ForensicLogger(null), null) {
            override val sandboxDir: File = tmp
            override fun start(): Boolean = true
            override suspend fun exec(source: String, name: String, timeoutOverrideMs: Int?): ExecResult {
                runCount++
                return if (runCount == 1) {
                    ExecResult(false, "", "TypeError: unsupported types for __add__: 'range', 'int'")
                } else {
                    ExecResult(true, "55\n", null)
                }
            }
        }
        val registry = object : ToolRegistry(null, null) {
            override suspend fun discoverAndBindTools(): String {
                val schemas = sampleSchemas()
                pythonEngine?.syncToolsModule(schemas)
                return schemas.toString()
            }
        }.also { it.pythonEngine = fakeEngine }

        var capturedStep1Prompt = ""
        var capturedStep1NPredict = -1
        val state2Calls = mutableListOf<Triple<String, Int, Float>>()
        var turnPicks = 0

        val mockLlm = object : LLMClient(null) {
            override suspend fun generateText(prompt: String, nPredict: Int, temperature: Float): String = when {
                prompt.contains("Android capability planner") -> "[]"
                prompt.contains("clarifying question") -> "NO_QUESTION"
                prompt.contains("which tool do you choose") -> {
                    if (capturedStep1Prompt.isEmpty()) {
                        capturedStep1Prompt = prompt
                        capturedStep1NPredict = nPredict
                    }
                    turnPicks++
                    if (turnPicks <= 2) "harness have to use run_python_plan" else "NONE"
                }
                prompt.contains("<PYTHON_API>") -> {
                    state2Calls.add(Triple(prompt, nPredict, temperature))
                    if (state2Calls.size == 1) {
                        "```python\ndef sum(n):\n    return sum(range(1, n+1))\nsum(10)\n```"
                    } else {
                        "```python\ntotal = 0\nfor i in range(1, 11):\n    total += i\nprint(total)\n```"
                    }
                }
                else -> "The sum is 55."
            }
        }

        val persistence = object : SessionPersistence(null, "codemode_retry_test") {
            override suspend fun flushLog(log: List<SessionEvent>) {}
            override suspend fun loadLog(): MutableList<SessionEvent> = mutableListOf()
        }
        val loop = AgentLoop(mockLlm, registry, persistence, ForensicLogger(null))
        val answer = loop.runTask("Sum 1 to 10 in Python", maxTurns = 5)

        assertTrue("Final answer should mention 55, got: $answer", answer.contains("55"))
        // Compact step1 prompt skips multi-line <PLAN> examples and caps nPredict tightly.
        assertFalse("Compact step1 should omit <PLAN> example", capturedStep1Prompt.contains("EXAMPLE OUTPUT FORMAT"))
        assertEquals(48, capturedStep1NPredict)
        // First Python attempt is greedy (0.0); retry injects <FIX_ERROR> and bumps temperature.
        assertEquals(2, state2Calls.size)
        assertFalse(state2Calls[0].first.contains("<FIX_ERROR>"))
        assertEquals(0.0f, state2Calls[0].third, 0.001f)
        assertTrue(state2Calls[1].first.contains("</PYTHON_API>\n\n<FIX_ERROR>"))
        assertTrue(state2Calls[1].first.contains("unsupported types for __add__"))
        assertTrue("Retry should use non-zero temperature, got ${state2Calls[1].third}", state2Calls[1].third > 0.0f)
    }

    @Test
    fun looksLikePromptEchoDetectsScaffoldWithoutFlaggingNormalPython() {
        assertTrue(PythonCodeMode.looksLikePromptEcho("Pre-imported `tools` module (each call returns a dict): tools.get_os_info()\n</PYTHON_API>"))
        assertTrue(PythonCodeMode.looksLikePromptEcho("<INSTRUCTION>\nTask: sum 1 to 10\nWrite ONLY executable Python code"))
        assertFalse(PythonCodeMode.looksLikePromptEcho("def total():\n    return sum(range(1, 11))\nprint(total())"))
        assertFalse(PythonCodeMode.looksLikePromptEcho("res = tools.get_os_info()\nprint(res.get('model'))"))
    }

    @Test
    fun agentLoopRejectsPromptEchoBeforeAndAfterSuccessfulPythonRun() = runBlocking {
        val tmp = File(System.getProperty("java.io.tmpdir"), "hd_codemode_echo_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val executedSources = mutableListOf<String>()
        val fakeEngine = object : PythonEngine(null, ForensicLogger(null), null) {
            override val sandboxDir: File = tmp
            override fun start(): Boolean = true
            override suspend fun exec(source: String, name: String, timeoutOverrideMs: Int?): ExecResult {
                executedSources.add(source)
                return ExecResult(true, "55\n", null)
            }
        }
        val registry = object : ToolRegistry(null, null) {
            override suspend fun discoverAndBindTools(): String {
                val schemas = sampleSchemas()
                pythonEngine?.syncToolsModule(schemas)
                return schemas.toString()
            }
        }.also { it.pythonEngine = fakeEngine }

        var state2Count = 0
        var sawAlreadySucceededHint = false
        val state2Temps = mutableListOf<Float>()
        val mockLlm = object : LLMClient(null) {
            override suspend fun generateText(prompt: String, nPredict: Int, temperature: Float): String = when {
                prompt.contains("Android capability planner") -> "[]"
                prompt.contains("clarifying question") -> "NO_QUESTION"
                prompt.contains("which tool do you choose") -> {
                    if (prompt.contains("ALREADY succeeded with output: 55")) {
                        sawAlreadySucceededHint = true
                    }
                    "harness have to use run_python_plan"
                }
                prompt.contains("<PYTHON_API>") -> {
                    state2Count++
                    state2Temps.add(temperature)
                    when (state2Count) {
                        1 -> "Pre-imported `tools` module (each call returns a dict): tools.get_os_info()\n</PYTHON_API>"
                        2 -> "```python\nprint(sum(range(1, 11)))\n```"
                        else -> "Pre-imported `tools` module (each call returns a dict): tools.get_os_info()\n</PYTHON_API>\n<INSTRUCTION>"
                    }
                }
                else -> "The sum is 55."
            }
        }

        val persistence = object : SessionPersistence(null, "codemode_echo_test") {
            override suspend fun flushLog(log: List<SessionEvent>) {}
            override suspend fun loadLog(): MutableList<SessionEvent> = mutableListOf()
        }
        val loop = AgentLoop(mockLlm, registry, persistence, ForensicLogger(null))
        val answer = loop.runTask("Sum 1 to 10 in Python", maxTurns = 5)

        assertTrue("Expected final answer to contain 55, got: $answer", answer.contains("55"))
        // Only the valid Python program executed; neither echoed prompt hit MicroPython.
        assertEquals(listOf("print(sum(range(1, 11)))"), executedSources)
        assertEquals(0.0f, state2Temps[0], 0.001f)
        assertTrue("Expected retry temperature > 0 after rejected echo", state2Temps[1] > 0.0f)
        assertTrue("Expected compact step1 prompt to surface successful output", sawAlreadySucceededHint)
    }
}
