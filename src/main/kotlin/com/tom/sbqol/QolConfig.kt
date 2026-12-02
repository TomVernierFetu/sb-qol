package com.tom.sbqol

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

data class QolData(
    var enabled: Boolean = true,
    var leftClickPowderChests: Boolean = true,
    var onlyCrystalHollows: Boolean = true
)

object QolConfig {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val configPath: Path = FabricLoader.getInstance().configDir.resolve("sb-qol.json")

    @Volatile
    var data = QolData()
        private set

    fun load() {
        if (!Files.exists(configPath)) {
            save()
            return
        }
        runCatching {
            val raw = Files.readString(configPath, StandardCharsets.UTF_8)
            gson.fromJson(raw, QolData::class.java)?.let { data = it }
        }
    }

    fun save() {
        runCatching {
            Files.createDirectories(configPath.parent)
            Files.writeString(configPath, gson.toJson(data), StandardCharsets.UTF_8)
        }
    }

    fun resetToDefaults() {
        data.enabled = true
        data.leftClickPowderChests = true
        data.onlyCrystalHollows = true
        save()
    }
}
