package com.uaybalam.worldhop.core.ocean

import com.uaybalam.worldhop.core.config.OceanConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile
import kotlin.math.abs

/**
 * The GlobeSurface graph (tools/globe_materials/GlobeSurface.usda), the bundle packed from it and the inputs Kotlin
 * sets agree (D47): every input SurfaceMaterial sets is declared with its type, and the bundle's parameters are the
 * graph's, with the same defaults, so a graph edited but not packed again fails here.
 */
class OceanBundleTest {
    private data class Declared(val type: String, val value: List<Double>)

    /** The material's own inputs: the `float`/`float3` lines before its first shader node. */
    private val graph: Map<String, Declared> by lazy {
        val text = File(checkNotNull(System.getProperty("materialGraph")) { "materialGraph isn't set" }).readText()
        val head = text.substringBefore("def Shader")
        Regex("""^\s*(float3|float) inputs:(\w+) = \(?([^)\n]*)\)?\s*$""", RegexOption.MULTILINE)
            .findAll(head)
            .associate { m -> m.groupValues[2] to Declared(m.groupValues[1], m.groupValues[3].split(',').map { it.trim().toDouble() }) }
    }

    /** The packed GlobeSurface's input values (writeParam.inputValues) from its parameter info. */
    private val packed: JsonObject by lazy {
        ZipFile(checkNotNull(System.getProperty("materialBundle")) { "materialBundle isn't set" }).use { zip ->
            val infos =
                zip.entries().toList().filter { it.name.endsWith("shader_origin_parm_info.data") }.map { entry ->
                    Json.parseToJsonElement(zip.getInputStream(entry).readBytes().decodeToString()).jsonObject
                }
            val surface = infos.map { it.getValue("writeParam").jsonObject.getValue("inputValues").jsonObject }
            checkNotNull(surface.firstOrNull { OceanLook.OCEAN_MODE in it }) { "no packed material has ${OceanLook.OCEAN_MODE}" }
        }
    }

    private fun kotlinInputs(): Map<String, String> {
        val look = OceanConfig.TODAY.inputs().associate { it.name to if (it is OceanInput.Triple) FLOAT3 else FLOAT }
        val motion = (0 until OceanConfig.TODAY.trains.size).associate { OceanLook.wavePhase(it) to FLOAT }
        val rest =
            mapOf(
                OceanLook.OCEAN_MODE to FLOAT,
                OceanLook.VIEW_DIR to FLOAT3,
                OceanLook.WARP_OFFSET to FLOAT3,
                OceanLook.WAVE_GAIN to FLOAT,
            )
        return look + motion + rest
    }

    @Test
    fun theGraphDeclaresEveryInputKotlinSets() {
        for ((name, type) in kotlinInputs()) {
            val declared = graph[name]
            assertNotNull("$name isn't declared in GlobeSurface.usda", declared)
            assertEquals(name, type, declared!!.type)
        }
        // The switch starts at 0, so a parameter that fails to set leaves D46's surface.
        assertEquals(listOf(0.0), graph.getValue(OceanLook.OCEAN_MODE).value)
    }

    @Test
    fun theBundleIsTheGraphPacked() {
        // Every float input of the graph is in the bundle with its type and default (4 is a float, 6 a float3).
        for ((name, declared) in graph) {
            val value = packed[name]?.jsonObject
            assertNotNull("$name isn't in the packed bundle: pack it again (tools/globe_materials/README.md)", value)
            val mx = value!!.getValue("mxValue").jsonObject
            val type = mx.getValue("Type").jsonPrimitive.int
            assertEquals(name, if (declared.type == FLOAT3) TYPE_FLOAT3 else TYPE_FLOAT, type)
            val numbers =
                mx.getValue("Value").let { v ->
                    if (declared.type == FLOAT3) {
                        listOf("x", "y", "z").map { v.jsonObject.getValue(it).jsonPrimitive.double }
                    } else {
                        listOf(v.jsonPrimitive.double)
                    }
                }
            // The bundle keeps 32-bit floats: allow their rounding.
            for (i in numbers.indices) assertEquals("$name[$i]: pack it again", declared.value[i], numbers[i], maxOf(1e-5, abs(declared.value[i]) * 1e-6))
        }
        assertTrue(packed.keys.containsAll(graph.keys))
    }

    private companion object {
        const val FLOAT = "float"
        const val FLOAT3 = "float3"
        const val TYPE_FLOAT = 4
        const val TYPE_FLOAT3 = 6
    }
}
