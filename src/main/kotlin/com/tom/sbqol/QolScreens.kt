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
            "Tape /sbqol pour ouvrir ce menu ou /sbqol config pour aller direct aux options.",
            "En Crystal Hollows, garde clic gauche maintenu en minant pour ouvrir les coffres de powder.",
            "En tenant ton AOTV (avec Etherwarp) et en sneak, fais clic gauche pour Etherwarp.",
            "L'auto-updater verifie les nouvelles releases GitHub a chaque lancement du jeu.",
            "Utilise /sbqol chonly pour autoriser le clic gauche coffres partout dans SkyBlock."
        ),
        statusProvider = {
            val state = if (QolConfig.data.enabled) "§aActive" else "§cDesactive"
            "§7Etat : $state"
        },
        onCheckUpdate = { onResult -> AutoUpdater.checkAsync(onResult) }
    )

    fun createMainScreen(parent: Screen?): Screen =
        ModMainScreen(parent, meta) { main -> createConfigScreen(main) }

    fun createConfigScreen(parent: Screen?): Screen {
        val cfg = QolConfig.data
        var updateBadge = AutoUpdater.downloadedVersion?.let { "MAJ $it prete" } ?: currentVersion()

        val categories = listOf(
            ConfigCategory(
                id = "general",
                name = "General",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "SB QoL Menu Principal",
                            description = "Ouvre l'ecran d'accueil general avec les liens GitHub, dossiers et astuces.",
                            buttonLabel = { "Ouvrir" },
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
                            title = "Activer SB QoL",
                            description = "Interrupteur global du mod. Desactive toutes les aides QoL sans redemarrer le jeu.",
                            getter = { cfg.enabled },
                            setter = { cfg.enabled = it }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Reinitialiser la config",
                            description = "Remet toutes les options de SB QoL a leurs valeurs par defaut.",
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
                                title = "Coffres",
                                defaultExpanded = true,
                                children = listOf(
                                    ConfigNode.Option(
                                        ConfigOption.Toggle(
                                            title = "Clic Gauche Coffres Powder",
                                            description = "Ouvre les coffres de powder au clic gauche (ou en maintenant le clic pendant le minage) avec Great Explorer 20.",
                                            getter = { cfg.leftClickPowderChests },
                                            setter = { cfg.leftClickPowderChests = it }
                                        )
                                    ),
                                    ConfigNode.Option(
                                        ConfigOption.Toggle(
                                            title = "Crystal Hollows Uniquement",
                                            description = "Limite l'ouverture clic gauche aux zones Crystal Hollows et Crystal Nucleus pour ne pas bloquer le cassage de coffres ailleurs.",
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
                name = "Deplacement",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "etherwarp",
                        title = "Etherwarp",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Clic Gauche Etherwarp",
                                    description = "Declenche Etherwarp au clic gauche avec un AOTV/AOTE (Ether Transmission) ou Etherwarp Conduit.",
                                    getter = { cfg.leftClickEtherwarp },
                                    setter = { cfg.leftClickEtherwarp = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Sneak Requis",
                                    description = "Exige d'etre accroupi pour convertir le clic gauche en Etherwarp (evite les TP involontaires hors sneak).",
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
                name = "Mises a jour",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Info(
                            title = "Statut de version",
                            description = "Version actuelle installee sur cette instance Fabric 26.2.",
                            badgeProvider = { updateBadge }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Cycle(
                            title = "Canal de mise a jour",
                            description = "Stable : uniquement les versions validees. Beta : recoit aussi les builds de test (-beta) des qu'ils sortent.",
                            valueLabel = { if (QolConfig.isBetaChannel()) "Beta" else "Stable" },
                            onCycle = { QolConfig.toggleUpdateChannel() }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Verifier les mises a jour",
                            description = "Interroge GitHub Releases selon le canal choisi et telecharge la derniere version disponible.",
                            buttonLabel = { "Verifier" },
                            onPress = {
                                updateBadge = "Verification..."
                                AutoUpdater.checkAsync { msg ->
                                    Minecraft.getInstance().execute {
                                        updateBadge = AutoUpdater.downloadedVersion?.let { "MAJ $it prete" }
                                            ?: if (msg.contains("a jour", ignoreCase = true)) "A jour" else "Erreur"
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
