package com.tom.sbqol

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QolCompatibilityTest {

    @Test
    fun `legacy config without new fields or null updateChannel loads safely`() {
        val dir = Files.createTempDirectory("sb-qol-test")
        val cfgPath = dir.resolve("sb-qol.json")
        Files.writeString(cfgPath, """{"enabled": false, "updateChannel": null}""")

        val loaded = QolConfig.loadFromPath(cfgPath)
        assertFalse(loaded.enabled)
        assertEquals("stable", loaded.updateChannel)
        assertEquals(1, loaded.schemaVersion)
    }

    @Test
    fun `corrupt config creates backup and restores defaults`() {
        val dir = Files.createTempDirectory("sb-qol-corrupt")
        val cfgPath = dir.resolve("sb-qol.json")
        Files.writeString(cfgPath, "{ invalid json")

        val loaded = QolConfig.loadFromPath(cfgPath)
        assertTrue(loaded.enabled)
        assertEquals("stable", loaded.updateChannel)
        assertTrue(Files.exists(dir.resolve("sb-qol.json.corrupt.bak")))
    }

    @Test
    fun `semver ordering and jar cleanup preserve active and newer jars`() {
        assertTrue(AutoUpdater.compareSemver("v1.3.1-beta.2", "1.3.1-beta.1+26.2") > 0)
        assertTrue(AutoUpdater.compareSemver("v1.3.1", "1.3.1-beta.2+26.2") > 0)

        val tags = """[{"name":"v1.3.1-beta.1"},{"name":"v1.3.0"}]"""
        assertEquals("v1.3.0", AutoUpdater.selectBestTag(tags, includeBeta = false))
        assertEquals("v1.3.1-beta.1", AutoUpdater.selectBestTag(tags, includeBeta = true))

        val modsDir = Files.createTempDirectory("sb-qol-mods")
        val oldJar = Files.createFile(modsDir.resolve("sb-qol-1.2.0+26.2.jar"))
        val curJar = Files.createFile(modsDir.resolve("sb-qol-1.3.1-beta.1+26.2.jar"))
        val partFile = Files.createFile(modsDir.resolve("sb-qol-1.3.1.jar.part"))

        AutoUpdater.cleanupOldJars(modsDir, curJar)
        assertFalse(Files.exists(oldJar))
        assertFalse(Files.exists(partFile))
        assertTrue(Files.exists(curJar))
    }
}
