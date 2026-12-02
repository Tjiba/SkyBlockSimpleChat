package com.simplechat.ui

import net.minecraft.client.gui.screens.Screen

/** Menu custom 100% maison, commun aux deux cibles. Stockage : config/HscConfig (JSON Gson). */
object ConfigScreens {
    fun open(parent: Screen?, query: String = ""): Screen? = MenuScreen(parent, query)
}
