package com.strongerscouts;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;

@Mod(StrongerScouts.MODID)
public class StrongerScouts {
    public static final String MODID = "stronger_scouts";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> FLARE_GUN = item("flare_gun", 1);
    static {
        item("skill_token", 16);
        item("identity_reset_scroll", 1);
        item("survey_corps_archives", 1);
        described("garrison_ledger", 1);
        described("military_police_ledger", 1);
        described("survey_corps_enlistment", 16);
        described("garrison_enlistment", 16);
        described("military_police_enlistment", 16);
        ITEMS.register("height_measuring_tape",
                () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

        for (String name : new String[]{"commander.sasageyo", "commander.susume", "commander.erwin_speech",
                "commander.erwin_speech_ost", "commander.kenny_scream", "item.flare_gun.shoot",
                "horse.whistle.1", "horse.whistle.2", "horse.whistle.3"}) {
            SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, name)));
        }

        TABS.register(MODID, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.stronger_scouts"))
                .icon(() -> new ItemStack(FLARE_GUN.get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
    }

    public StrongerScouts() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
    }

    private static RegistryObject<Item> item(String name, int stack) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(stack)));
    }

    private static void described(String name, int stack) {
        ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(stack)) {
            @Override
            public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
                tip.add(Component.translatable("item." + MODID + "." + name + ".desc"));
            }
        });
    }
}
