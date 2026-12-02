package com.tom.sbqol

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

data class QolData(
    var schemaVersion: Int = 1,
    var enabled: Boolean = true,
    var leftClickPowderChests: Boolean = true,
    var onlyCrystalHollows: Boolean = true,
    var leftClickEtherwarp: Boolean = true,
    var etherwarpRequireSneak: Boolean = true,
    var updateChannel: String = "stable"
)

object QolConfig {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val configPath: Path by lazy { FabricLoader.getInstance().configDir.resolve("sb-qol.json") }

    @Volatile
    var data = QolData()
        private set

    fun load() {
        data = loadFromPath(configPath)
    }

    internal fun loadFromPath(path: Path): QolData {
        if (!Files.exists(path)) {
            saveToPath(path, QolData())
            return QolData()
        }
        val parsed = runCatching {
            val raw = Files.readString(path, StandardCharsets.UTF_8)
            parse(raw)
        }.getOrNull()
        if (parsed != null) return parsed

        runCatching {
            Files.copy(path, path.resolveSibling("${path.fileName}.corrupt.bak"), StandardCopyOption.REPLACE_EXISTING)
        }
        return QolData()
    }

    internal fun parse(raw: String): QolData? = runCatching {
        val loaded = gson.fromJson(raw, QolData::class.java) ?: return null
        val channel: String? = loaded.updateChannel
        QolData(
            schemaVersion = 1,
            enabled = loaded.enabled,
            leftClickPowderChests = loaded.leftClickPowderChests,
            onlyCrystalHollows = loaded.onlyCrystalHollows,
            leftClickEtherwarp = loaded.leftClickEtherwarp,
            etherwarpRequireSneak = loaded.etherwarpRequireSneak,
            updateChannel = if (channel.isNullOrBlank()) "stable" else channel
        )
    }.getOrNull()

    fun save() {
        saveToPath(configPath, data)
    }

    internal fun saveToPath(path: Path, cfg: QolData) {
        runCatching {
            Files.createDirectories(path.parent)
            Files.writeString(path, gson.toJson(cfg), StandardCharsets.UTF_8)
        }
    }

    fun isBetaChannel(): Boolean = data.updateChannel.equals("beta", ignoreCase = true)

    fun toggleUpdateChannel(): String {
        data.updateChannel = if (isBetaChannel()) "stable" else "beta"
        save()
        return data.updateChannel
    }

    fun resetToDefaults() {
        data.enabled = true
        data.leftClickPowderChests = true
        data.onlyCrystalHollows = true
        data.leftClickEtherwarp = true
        data.etherwarpRequireSneak = true
        save()
    }
}
