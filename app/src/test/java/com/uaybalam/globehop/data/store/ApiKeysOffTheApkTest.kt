package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.BuildConfig
import com.uaybalam.globehop.core.config.ApiKeyConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The user's API keys (D60): none is compiled into the APK, and the file that holds theirs, encrypted, stays out of
 * backups and device transfers.
 */
class ApiKeysOffTheApkTest {
    @Test
    fun buildConfigHasNoKey() {
        val keys = BuildConfig::class.java.fields.map { it.name }.filter { it.endsWith("_API_KEY") || it.startsWith("PROMPTLAYER") }
        assertEquals(emptyList<String>(), keys)
    }

    @Test
    fun theKeysFileIsLeftOutOfBackupsAndTransfers() {
        val file = ApiKeyConfig.PREFS_NAME + ".xml"
        val exclude = """<exclude domain="sharedpref" path="$file" />"""
        val extraction = File("src/main/res/xml/data_extraction_rules.xml").readText()
        for (section in listOf("cloud-backup", "device-transfer")) {
            val body = extraction.substringAfter("<$section>").substringBefore("</$section>")
            assertTrue(section, exclude in body)
        }
        assertTrue(exclude in File("src/main/res/xml/backup_rules.xml").readText())
    }
}
