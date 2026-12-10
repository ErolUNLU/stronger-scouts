package com.strongerscouts;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = StrongerScouts.MODID)
public class Orders {
    public static final String[] NAMES = {"Sasageyo!", "Hücum!", "Erwin'in Konuşması", "Kraliyet Çığlığı", "Fişek Rengi"};

    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();
    private static final List<Speech> SPEECHES = new ArrayList<>();

    private static class Speech {
        final ServerPlayer speaker;
        int ticks = 164;

        Speech(ServerPlayer speaker) {
            this.speaker = speaker;
        }
    }

    private static int allowed(ServerPlayer p) {
        int mask = 0;
        if (JobData.get(p.server).getJob(p.getUUID()) == Job.SCOUT_COMMANDER) mask |= 0b00111;
        if (IdentityData.get(p.server).of(p.getUUID()).blood() == Bloodline.ROYAL) mask |= 0b01000;
        if (p.getMainHandItem().getItem() instanceof FlareGunItem) mask |= 0b10000;
        return mask;
    }

    public static void handle(ServerPlayer p, int id) {
        if (p == null) return;
        int mask = allowed(p);
        if (id < 0) {
            if (mask == 0) {
                p.displayClientMessage(Component.literal("§cKullanabileceğin bir emir yok."), true);
            } else {
                Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.Wheel(mask));
            }
            return;
        }
        if (id >= NAMES.length || (mask & (1 << id)) == 0) return;

        if (id == 4) {
            ItemStack gun = p.getMainHandItem();
            FlareColor next = FlareColor.byId(FlareGunItem.getColor(gun).ordinal() + 1);
            gun.getOrCreateTag().putInt("FlareColor", next.ordinal());
            p.displayClientMessage(Component.literal("Fişek: " + next.label + " §7- §f" + next.meaning), true);
            return;
        }

        long now = System.currentTimeMillis();
        if (now < COOLDOWN.getOrDefault(p.getUUID(), 0L)) {
            p.displayClientMessage(Component.literal("§cBiraz beklemelisin."), true);
            return;
        }
        COOLDOWN.put(p.getUUID(), now + (id == 2 ? 60_000L : 8_000L));

        if (id == 0) {
            play(p, sound("commander.sasageyo"));
        } else if (id == 1) {
            play(p, sound("commander.susume"));
        } else if (id == 2) {
            play(p, sound("commander.erwin_speech"));
            SPEECHES.add(new Speech(p));
        } else {
            play(p, SoundEvents.GHAST_SCREAM);
        }
    }

    private static SoundEvent sound(String name) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(StrongerScouts.MODID, name));
    }

    private static void play(ServerPlayer p, SoundEvent sound) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, 6.0F, 1.0F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        SPEECHES.removeIf(speech -> {
            if (--speech.ticks > 0) return false;
            for (ServerPlayer other : speech.speaker.serverLevel().players()) {
                if (other.distanceToSqr(speech.speaker) <= 10000.0) {
                    other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
                    other.playNotifySound(sound("commander.erwin_speech_ost"), SoundSource.PLAYERS, 1.0F, 1.0F);
                }
            }
            return true;
        });
    }
}
