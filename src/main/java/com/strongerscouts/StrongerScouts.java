package com.strongerscouts;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    public static final RegistryObject<Item> FLARE_GUN = ITEMS.register("flare_gun",
            () -> new FlareGunItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SoundEvent> FLARE_SHOOT = sound("item.flare_gun.shoot");

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final RegistryObject<EntityType<FlareEntity>> FLARE = ENTITIES.register("flare_projectile",
            () -> EntityType.Builder.<FlareEntity>of(FlareEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(10).updateInterval(1).build("flare_projectile"));

    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);
    public static final RegistryObject<SimpleParticleType> SIGNAL_SMOKE = PARTICLES.register("signal_smoke",
            () -> new SimpleParticleType(true));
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
                "commander.erwin_speech_ost", "commander.kenny_scream",
                "horse.whistle.1", "horse.whistle.2", "horse.whistle.3"}) {
            sound(name);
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
        ENTITIES.register(bus);
        PARTICLES.register(bus);
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, name)));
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
