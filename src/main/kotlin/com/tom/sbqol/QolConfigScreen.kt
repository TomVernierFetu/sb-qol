package com.tom.sbqol

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class QolConfigScreen(private val parent: Screen?) : Screen(Component.literal("SB QoL")) {

    override fun init() {
        val cfg = QolConfig.data
        val btnWidth = 220
        val rowHeight = 20
        val gapY = 26
        val x = width / 2 - btnWidth / 2
        var row = 0

        fun addToggle(label: String, current: Boolean, onChange: (Boolean) -> Unit) {
            val y = 44 + row * gapY
            row++
            addRenderableWidget(
                CycleButton.onOffBuilder(current).create(x, y, btnWidth, rowHeight, Component.literal(label)) { _, v ->
                    onChange(v)
                    QolConfig.save()
                }
            )
        }

        addToggle("Mod Active", cfg.enabled) { cfg.enabled = it }
        addToggle("Clic Gauche Coffres Powder", cfg.leftClickPowderChests) { cfg.leftClickPowderChests = it }
        addToggle("Crystal Hollows Uniquement", cfg.onlyCrystalHollows) { cfg.onlyCrystalHollows = it }

        addRenderableWidget(
            Button.builder(Component.literal("Done")) { onClose() }
                .bounds(width / 2 - 75, height - 28, 150, 20)
                .build()
        )
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
        graphics.centeredText(font, title, width / 2, 14, -1)
    }

    override fun onClose() {
        QolConfig.save()
        minecraft.gui.setScreen(parent)
    }
}
