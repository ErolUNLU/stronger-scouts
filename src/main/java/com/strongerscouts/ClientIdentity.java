package com.strongerscouts;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StrongerScouts.MODID, value = Dist.CLIENT)
public class ClientIdentity {
    public static void open(boolean readOnly) {
        Minecraft.getInstance().setScreen(new IdentityRegistrationScreen(readOnly));
    }

    public static void openSurname() {
        Minecraft.getInstance().setScreen(new SurnameScreen());
    }

    public static void openWheel(int mask) {
        Minecraft.getInstance().setScreen(new WheelScreen(mask));
    }

    @SubscribeEvent
    public static void keys(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && Minecraft.getInstance().player != null) {
            while (ClientSetup.WHEEL.consumeClick()) Net.CHANNEL.sendToServer(new Net.Action(-1));
        }
    }

    public static void refresh() {
        if (Minecraft.getInstance().level == null) return;
        for (Player p : Minecraft.getInstance().level.players()) {
            p.refreshDimensions();
            p.refreshDisplayName();
        }
    }

    // Boyu görsel olarak uygula
    @SubscribeEvent
    public static void before(RenderPlayerEvent.Pre event) {
        float s = AoTSurnames.cmToScale(Net.own(event.getEntity().getUUID()).height());
        event.getPoseStack().pushPose();
        event.getPoseStack().scale(s, s, s);
    }

    @SubscribeEvent
    public static void after(RenderPlayerEvent.Post event) {
        event.getPoseStack().popPose();
    }
}
