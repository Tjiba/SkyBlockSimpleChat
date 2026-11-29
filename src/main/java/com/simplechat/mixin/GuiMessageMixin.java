package com.simplechat.mixin;

import com.simplechat.IHscMessage;
import com.simplechat.engine.Channel;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiMessage.class)
public class GuiMessageMixin implements IHscMessage {
    @Unique
    private Channel hsc$channel;

    @Unique
    private String hsc$clean;

    @Override
    public Channel hsc$getChannel() { return hsc$channel; }

    @Override
    public void hsc$setChannel(Channel channel) { hsc$channel = channel; }

    @Override
    public String hsc$getClean() { return hsc$clean; }

    @Override
    public void hsc$setClean(String clean) { hsc$clean = clean; }
}
