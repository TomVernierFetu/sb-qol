package com.tom.sbqol

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.event.player.AttackBlockCallback
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult

object SbQolMod : ClientModInitializer {
    private enum class PendingScreen { NONE, MAIN, CONFIG }

    private var pendingScreen = PendingScreen.NONE

    override fun onInitializeClient() {
        runCatching { QolConfig.load() }
        ClientLifecycleEvents.CLIENT_STARTED.register {
            AutoUpdater.checkAsync()
        }

        AttackBlockCallback.EVENT.register { player, level, _, pos, direction ->
            if (!level.isClientSide) return@register InteractionResult.PASS
            val mc = Minecraft.getInstance()
            if (mc.player !== player) return@register InteractionResult.PASS
            if (CrystalHollowsChestHelper.onAttackBlock(mc, pos, direction)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            when (pendingScreen) {
                PendingScreen.MAIN -> {
                    pendingScreen = PendingScreen.NONE
                    mc.gui.setScreen(QolScreens.createMainScreen(null))
                }
                PendingScreen.CONFIG -> {
                    pendingScreen = PendingScreen.NONE
                    mc.gui.setScreen(QolScreens.createConfigScreen(null))
                }
                PendingScreen.NONE -> Unit
            }
            CrystalHollowsChestHelper.onClientTick(mc)
        }

        ClientPlayConnectionEvents.JOIN.register { _, _, mc ->
            CrystalHollowsChestHelper.onWorldJoin()
            AutoUpdater.consumePendingNotification()?.let { ver ->
                mc.gui.hud.chat.addClientSystemMessage(
                    Component.literal("§a[SB QoL]§f Mise a jour $ver telechargee ! Active au prochain lancement.")
                )
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("sbqol")
                    .executes {
                        pendingScreen = PendingScreen.MAIN
                        1
                    }
                    .then(ClientCommands.literal("config").executes {
                        pendingScreen = PendingScreen.CONFIG
                        1
                    })
                    .then(ClientCommands.literal("toggle").executes { ctx ->
                        QolConfig.data.enabled = !QolConfig.data.enabled
                        QolConfig.save()
                        val state = if (QolConfig.data.enabled) "Active" else "Desactive"
                        ctx.source.sendFeedback(Component.literal("§a[SB QoL]§f Mod $state"))
                        1
                    })
                    .then(ClientCommands.literal("chest").executes { ctx ->
                        QolConfig.data.leftClickPowderChests = !QolConfig.data.leftClickPowderChests
                        QolConfig.save()
                        val state = if (QolConfig.data.leftClickPowderChests) "Active" else "Desactive"
                        ctx.source.sendFeedback(Component.literal("§a[SB QoL]§f Clic gauche coffres: $state"))
                        1
                    })
                    .then(ClientCommands.literal("chonly").executes { ctx ->
                        QolConfig.data.onlyCrystalHollows = !QolConfig.data.onlyCrystalHollows
                        QolConfig.save()
                        val state = if (QolConfig.data.onlyCrystalHollows) "Crystal Hollows uniquement" else "Partout dans SkyBlock"
                        ctx.source.sendFeedback(Component.literal("§a[SB QoL]§f Zone coffres: $state"))
                        1
                    })
                    .then(ClientCommands.literal("etherwarp").executes { ctx ->
                        QolConfig.data.leftClickEtherwarp = !QolConfig.data.leftClickEtherwarp
                        QolConfig.save()
                        val state = if (QolConfig.data.leftClickEtherwarp) "Active" else "Desactive"
                        ctx.source.sendFeedback(Component.literal("§a[SB QoL]§f Clic gauche Etherwarp: $state"))
                        1
                    })
                    .then(ClientCommands.literal("update").executes { ctx ->
                        val mc = ctx.source.client
                        ctx.source.sendFeedback(Component.literal("§a[SB QoL]§f Verification des mises a jour..."))
                        AutoUpdater.checkAsync { msg ->
                            mc.execute {
                                mc.gui.hud.chat.addClientSystemMessage(Component.literal("§a[SB QoL]§f $msg"))
                            }
                        }
                        1
                    })
            )
        }
    }
}
