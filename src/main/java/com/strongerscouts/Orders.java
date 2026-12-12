package com.strongerscouts;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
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
    public static final String[] NAMES = {"Sasageyo!", "Hücum!", "Erwin'in Konuşması", "Kraliyet Çığlığı",
            "Fişek Rengi", "Savaş İçgüdüsü", "Adrenalin Patlaması", "Kapüşon"};
    private static final int[] COOLDOWN_SECONDS = {8, 8, 60, 8, 0, 0, 600, 1};
    private static final int MAX_POWER = 600; // 30 saniyelik güç

    private static final Map<String, Long> COOLDOWN = new HashMap<>();
    private static final Map<UUID, Instinct> INSTINCTS = new HashMap<>();

    private static class Instinct {
        int power = MAX_POWER;
        boolean active;
    }

    private static int secondsLeft(ServerPlayer p, int id) {
        long left = COOLDOWN.getOrDefault(p.getUUID() + ":" + id, 0L) - System.currentTimeMillis();
        return (int) Math.max(0, (left + 999) / 1000);
    }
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
        Bloodline blood = IdentityData.get(p.server).of(p.getUUID()).blood();
        if (blood == Bloodline.ROYAL) mask |= 0b01000;
        if (blood == Bloodline.ACKERMAN) mask |= 0b1100000;
        if (p.getMainHandItem().getItem() instanceof FlareGunItem) mask |= 0b10000;
        if (p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem() instanceof CloakItem) mask |= 1 << 7;
        return mask;
    }

    public static void handle(ServerPlayer p, int id) {
        if (p == null) return;
        int mask = allowed(p);
        if (id < 0) {
            if (mask == 0) {
                p.displayClientMessage(Component.literal("§cKullanabileceğin bir emir yok."), true);
            } else {
                int[] cd = new int[NAMES.length];
                for (int i = 0; i < cd.length; i++) cd[i] = secondsLeft(p, i);
                Instinct instinct = INSTINCTS.get(p.getUUID());
                Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                        new Net.Wheel(mask, cd, instinct != null && instinct.active));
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

        if (id == 7) {
            Hood.toggle(p);
            return;
        }
        if (id == 5) {
            toggle(p);
            return;
        }
        if (secondsLeft(p, id) > 0) {
            p.displayClientMessage(Component.literal("§c" + NAMES[id] + ": " + secondsLeft(p, id) + " sn bekle."), true);
            return;
        }
        COOLDOWN.put(p.getUUID() + ":" + id, System.currentTimeMillis() + COOLDOWN_SECONDS[id] * 1000L);

        if (id == 0) {
            play(p, sound("commander.sasageyo"));
        } else if (id == 1) {
            play(p, sound("commander.susume"));
        } else if (id == 2) {
            play(p, sound("commander.erwin_speech"));
            SPEECHES.add(new Speech(p));
        } else if (id == 3) {
            play(p, sound("commander.royal_scream"));
            shakeAround(p);
            weakenAround(p);
        } else if (id == 6) {
            Instinct instinct = INSTINCTS.computeIfAbsent(p.getUUID(), u -> new Instinct());
            instinct.power = MAX_POWER;
            play(p, sound("commander.kenny_scream"));
            send(p, instinct);
        }
    }

    /** Çığlığın menzilindeki herkes (atan hariç) 3 saniye zayıflar. */
    private static void weakenAround(ServerPlayer p) {
        double range = 96.0;
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range))) {
            if (e == p || e.distanceToSqr(p) > range * range) continue;
            if (e instanceof ServerPlayer sp && sp.isSpectator()) continue;
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
        }
    }

    public static void resetCooldowns(ServerPlayer p) {
        COOLDOWN.keySet().removeIf(key -> key.startsWith(p.getUUID() + ":"));
    }

    /** Çığlığı duyan herkesin ekranı sallanır, uzaklaştıkça zayıflar. */
    private static void shakeAround(ServerPlayer p) {
        double full = 36.0, max = 120.0;
        for (ServerPlayer other : p.serverLevel().players()) {
            double dist = Math.sqrt(other.distanceToSqr(p));
            if (dist > max) continue;
            float intensity = dist <= full ? 1.0F : (float) (1.0 - (dist - full) / (max - full));
            Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> other), new Net.Shake(120, intensity));
        }
    }

    private static void toggle(ServerPlayer p) {
        Instinct instinct = INSTINCTS.computeIfAbsent(p.getUUID(), u -> new Instinct());
        if (instinct.active) {
            stop(p, instinct);
        } else if (instinct.power < MAX_POWER / 6) {
            p.displayClientMessage(Component.literal("§cGücün henüz dolmadı."), true);
        } else {
            instinct.active = true;
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.6F, 0.8F);
            p.displayClientMessage(Component.literal("§c⚡ §lAckerman içgüdüsü uyandı!"), true);
            send(p, instinct);
        }
    }

    private static void stop(ServerPlayer p, Instinct instinct) {
        instinct.active = false;
        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
        p.displayClientMessage(Component.literal("§7⚡ Ackerman gücü kapandı."), true);
        send(p, instinct);
    }

    private static void send(ServerPlayer p, Instinct instinct) {
        Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                new Net.Power(instinct.power * 100 / MAX_POWER, instinct.active));
    }

    @SubscribeEvent
    public static void instinct(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        boolean ackerman = IdentityData.get(p.server).of(p.getUUID()).blood() == Bloodline.ACKERMAN;
        if (!ackerman) {
            // Kan değişti: güç ve bar tamamen kalkar
            if (INSTINCTS.remove(p.getUUID()) != null) {
                Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.Power(-1, false));
            }
            return;
        }
        Instinct instinct = INSTINCTS.computeIfAbsent(p.getUUID(), u -> new Instinct());
        if (instinct.active) {
            instinct.power--;
            if (instinct.power <= 0 || !p.isAlive()) {
                instinct.power = Math.max(0, instinct.power);
                stop(p, instinct);
                return;
            }
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 15, 1, true, false, true));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 15, 1, true, false, true));
        } else if (instinct.power < MAX_POWER && p.tickCount % 4 == 0) {
            instinct.power++; // yaklaşık 2 dakikada dolar
        }
        if (p.tickCount % 5 == 0) send(p, instinct);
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
