package com.tom.sbqol

import com.tom.sbqol.ui.ConfigCategory
import com.tom.sbqol.ui.ConfigNode
import com.tom.sbqol.ui.ConfigOption
import com.tom.sbqol.ui.ModConfigScreen
import com.tom.sbqol.ui.ModMainScreen
import com.tom.sbqol.ui.ModUiMeta
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

object QolScreens {
    private val meta = ModUiMeta(
        modId = "sb-qol",
        title = "SB QoL",
        accentColor = 0xFF55FFAA.toInt(),
        repoUrl = "https://github.com/TomVernierFetu/sb-qol",
        configTarget = "sb-qol.json",
        tips = listOf(
            "Type /sbqol to open this menu or /sbqol config to jump straight to settings.",
            "Hold Left Click while mining in Crystal Hollows to open powder chests.",
            "Hold an AOTV/AOTE (with Etherwarp) and sneak, then Left Click to Etherwarp.",
            "AutoUpdater checks GitHub Releases on startup after Fabric finishes loading.",
            "Use /sbqol chonly to allow left-click powder chests anywhere in SkyBlock."
        ),
        statusProvider = {
            val state = if (QolConfig.data.enabled) "§aEnabled" else "§cDisabled"
            "§7Status: $state"
        },
        onCheckUpdate = { onResult -> AutoUpdater.checkAsync(onResult) }
    )

    fun createMainScreen(parent: Screen?): Screen =
        ModMainScreen(parent, meta) { main -> createConfigScreen(main) }

    fun createConfigScreen(parent: Screen?): Screen {
        val cfg = QolConfig.data
        var updateBadge = AutoUpdater.downloadedVersion?.let { "Update $it ready" } ?: currentVersion()

        val categories = listOf(
            ConfigCategory(
                id = "general",
                name = "General",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "SB QoL Main Menu",
                            description = "Open the main screen with GitHub links, folders and tips.",
                            buttonLabel = { "Open" },
                            onPress = {
                                val mc = Minecraft.getInstance()
                                if (parent is ModMainScreen) {
                                    mc.gui.setScreen(parent)
                                } else {
                                    mc.gui.setScreen(createMainScreen(parent))
                                }
                            }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Toggle(
                            title = "Enable SB QoL",
                            description = "Master switch for all QoL helpers without restarting Minecraft.",
                            getter = { cfg.enabled },
                            setter = { cfg.enabled = it }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Reset Config",
                            description = "Restore all SB QoL options to their default values.",
                            buttonLabel = { "Reset" },
                            onPress = { QolConfig.resetToDefaults() }
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "mining",
                name = "Mining",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "crystal_hollows",
                        title = "Crystal Hollows",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Group(
                                id = "chests",
                                title = "Chests",
                                defaultExpanded = true,
                                children = listOf(
                                    ConfigNode.Option(
                                        ConfigOption.Toggle(
                                            title = "Left-Click Powder Chests",
                                            description = "Open powder chests by left-clicking (or holding Left Click while mining) with Great Explorer 20.",
                                            getter = { cfg.leftClickPowderChests },
                                            setter = { cfg.leftClickPowderChests = it }
                                        )
                                    ),
                                    ConfigNode.Option(
                                        ConfigOption.Toggle(
                                            title = "Crystal Hollows Only",
                                            description = "Restrict left-click chest opening to Crystal Hollows and Crystal Nucleus.",
                                            getter = { cfg.onlyCrystalHollows },
                                            setter = { cfg.onlyCrystalHollows = it }
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "movement",
                name = "Movement",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "etherwarp",
                        title = "Etherwarp",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Left-Click Etherwarp",
                                    description = "Trigger Etherwarp on Left Click when holding an AOTV/AOTE (Ether Transmission) or Etherwarp Conduit.",
                                    getter = { cfg.leftClickEtherwarp },
                                    setter = { cfg.leftClickEtherwarp = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Require Sneak",
                                    description = "Require sneaking so Left Click only triggers Etherwarp intentionally.",
                                    getter = { cfg.etherwarpRequireSneak },
                                    setter = { cfg.etherwarpRequireSneak = it }
                                )
                            )
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "updates",
                name = "Updates",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Info(
                            title = "Version Status",
                            description = "Currently installed mod version on Fabric 26.2.",
                            badgeProvider = { updateBadge }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Cycle(
                            title = "Update Channel",
                            description = "Stable: validated releases only. Beta: also receives test (-beta) builds.",
                            valueLabel = { if (QolConfig.isBetaChannel()) "Beta" else "Stable" },
                            onCycle = { QolConfig.toggleUpdateChannel() }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Check for Updates",
                            description = "Check GitHub Releases for the selected channel and download if newer.",
                            buttonLabel = { "Check" },
                            onPress = {
                                updateBadge = "Checking..."
                                AutoUpdater.checkAsync { msg ->
                                    Minecraft.getInstance().execute {
                                        updateBadge = AutoUpdater.downloadedVersion?.let { "Update $it ready" }
                                            ?: if (msg.contains("up to date", ignoreCase = true)) "Up to date" else "Error"
                                    }
                                }
                            }
                        )
                    )
                )
            )
        )

        return ModConfigScreen(parent, meta, categories, onSave = { QolConfig.save() })
    }

    private fun currentVersion(): String =
        FabricLoader.getInstance().getModContainer("sb-qol").orElse(null)?.metadata?.version?.friendlyString ?: "dev"
}
