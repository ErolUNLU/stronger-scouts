package com.strongerscouts;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = StrongerScouts.MODID)
public class IdentityEvents {
    private static IdentityData.Identity of(Player p) {
        // Oyuncu daha oluşturulurken profil boş olabilir
        if (p.getGameProfile() == null || p.level() == null) return IdentityData.Identity.NONE;
        if (p.level().isClientSide()) return Net.own(p.getUUID());
        return p.getServer() == null ? IdentityData.Identity.NONE : IdentityData.get(p.getServer()).of(p.getUUID());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            Net.syncAll(p.server);
            prompt(p);
        }
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Player p) p.refreshDimensions();
    }

    @SubscribeEvent
    public static void size(EntityEvent.Size event) {
        if (event.getEntity() instanceof Player p) {
            float s = AoTSurnames.cmToScale(of(p).height());
            var size = event.getNewSize().scale(s);
            if (of(p).height() > TallPlayers.LIMIT_CM && event.getPose() == net.minecraft.world.entity.Pose.STANDING) {
                size = net.minecraft.world.entity.EntityDimensions.scalable(size.width, 2.05F);
            }
            event.setNewSize(size);
            event.setNewEyeHeight(event.getNewEyeHeight() * s);
        }
    }

    @SubscribeEvent
    public static void name(PlayerEvent.NameFormat event) {
        IdentityData.Identity i = of(event.getEntity());
        if (i.registered()) event.setDisplayname(Component.literal((i.first() + " " + i.surname()).trim()));
    }

    @SubscribeEvent
    public static void tabName(PlayerEvent.TabListNameFormat event) {
        IdentityData.Identity i = of(event.getEntity());
        if (i.registered()) event.setDisplayName(Component.literal((i.first() + " " + i.surname()).trim()));
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        var target = Commands.argument("oyuncu", EntityArgument.player());
        for (Bloodline blood : Bloodline.values()) {
            String word = blood == Bloodline.ROYAL ? "Kraliyet" : blood == Bloodline.ACKERMAN ? "Ackerman" : "Eldian";
            target.then(Commands.literal(word).executes(ctx -> setBlood(ctx, blood)));
        }
        event.getDispatcher().register(Commands.literal("kan").requires(s -> s.hasPermission(2)).then(target));
        event.getDispatcher().register(Commands.literal("kimlik").executes(ctx -> {
            ServerPlayer p = ctx.getSource().getPlayerOrException();
            IdentityData.Identity i = IdentityData.get(p.server).of(p.getUUID());
            if (i.registered() && !i.surname().isEmpty()) open(p, true);
            else prompt(p);
            return 1;
        }));
    }

    private static int setBlood(CommandContext<CommandSourceStack> ctx, Bloodline blood) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(ctx, "oyuncu");
        IdentityData data = IdentityData.get(p.server);
        IdentityData.Identity old = data.of(p.getUUID());
        // Kraliyet/Ackerman olan kayıtlı oyuncu ismini korur, soyadını zorunlu seçer
        boolean forced = old.registered() && blood != Bloodline.ELDIAN;
        boolean keep = forced || old.registered()
                && AoTSurnames.canSelect(old.surname(), p.getGameProfile().getName(), blood);
        data.put(p.getUUID(), new IdentityData.Identity(keep ? old.first() : "", forced ? "" : old.surname(), old.height(), blood));
        Net.syncAll(p.server);
        p.sendSystemMessage(Component.literal("§6✦ §l§aKanın başarıyla değişti!§r §7Yeni soyun: §l" + blood.label + " §6✦"));
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        ctx.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " -> " + blood.label), true);
        if (forced || !keep) {
            p.sendSystemMessage(Component.literal("§eYeni kanına uygun soyadını seç."));
            prompt(p);
        }
        return 1;
    }

    /** Eksik olan kimlik adımının ekranını açar. */
    private static void prompt(ServerPlayer p) {
        IdentityData.Identity i = IdentityData.get(p.server).of(p.getUUID());
        if (!i.registered()) open(p, false);
        else if (i.surname().isEmpty()) Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.OpenSurname());
    }

    public static void open(ServerPlayer p, boolean readOnly) {
        Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.Open(readOnly));
    }
}
