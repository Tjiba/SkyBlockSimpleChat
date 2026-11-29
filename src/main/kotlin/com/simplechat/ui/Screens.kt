package com.simplechat.ui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen

object Screens {
    private val textInputFocus = runCatching {
        Minecraft::class.java.getMethod("onTextInputFocusChange", GuiEventListener::class.java, Boolean::class.javaPrimitiveType)
    }.getOrNull()

    fun textInputFocus(screen: Screen, focused: Boolean) {
        textInputFocus?.invoke(Minecraft.getInstance(), screen, focused)
    }

    /**
     * Dessin d'une texture. Le type RenderPipeline a changé de paquet entre 26.2 (blaze3d) et
     * 26.3 (renderpearl), et il fait partie de la signature de blit : un appel direct ne peut
     * donc pas tourner sur les deux. On passe par la réflexion, et on rend false si quoi que ce
     * soit bouge — l'appelant retombe alors sur du texte, comme les injecteurs en require = 0.
     */
    fun set(mc: Minecraft, screen: Screen?) {
        val cls = Minecraft::class.java
        val m = runCatching { cls.getMethod("setScreenAndShow", Screen::class.java) }.getOrNull()
            ?: cls.getMethod("setScreen", Screen::class.java)
        m.invoke(mc, screen)
    }
}
