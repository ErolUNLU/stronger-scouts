package com.strongerscouts;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class LedgerItem extends Item {
    private final Job.Regiment regiment;

    public LedgerItem(Properties properties, Job.Regiment regiment) {
        super(properties);
        this.regiment = regiment;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal("§6§l=== " + regiment.label + " Kayıtları ==="));
            int count = 0;
            for (JobData.Entry e : JobData.get(player.server).all()) {
                if (e.job().regiment == regiment) {
                    player.sendSystemMessage(Component.literal("§7• §f" + e.name() + " §8- §r" + e.job().label));
                    count++;
                }
            }
            player.sendSystemMessage(Component.literal(count == 0 ? "§7Henüz kayıtlı asker yok." : "§7Toplam: " + count));
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable(getDescriptionId() + ".desc"));
    }
}
