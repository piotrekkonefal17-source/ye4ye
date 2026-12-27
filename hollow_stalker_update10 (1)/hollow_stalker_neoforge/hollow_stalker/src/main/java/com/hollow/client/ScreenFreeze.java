package com.hollow.client;

import com.hollow.HollowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

// A fake freeze: holds one picture of the screen. The game itself keeps running safely.
public class ScreenFreeze {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "frozen");
    private static int width, height;
    private static boolean frozen;

    private static boolean active() {
        var player = Minecraft.getInstance().player;
        return player != null && player.hasEffect(HollowMod.FREEZE);
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Pre event) -> {
            if (!active()) { frozen = false; return; }
            Minecraft mc = Minecraft.getInstance();
            if (!frozen) {
                var picture = Screenshot.takeScreenshot(mc.getMainRenderTarget());
                width = picture.getWidth();
                height = picture.getHeight();
                mc.getTextureManager().register(ID, new DynamicTexture(picture));
                frozen = true;
            }
            var g = event.getGuiGraphics();
            g.blit(ID, 0, 0, g.guiWidth(), g.guiHeight(), 0, 0, width, height, width, height);
            event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent event) -> {
            if (!active()) return;
            var input = event.getInput();
            input.forwardImpulse = 0;
            input.leftImpulse = 0;
            input.jumping = false;
            input.shiftKeyDown = false;
        });
    }
}
