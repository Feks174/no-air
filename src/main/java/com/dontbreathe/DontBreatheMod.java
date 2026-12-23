package com.dontbreathe;

import com.dontbreathe.entity.*;
import com.dontbreathe.item.*;
import com.dontbreathe.mechanism.*;
import com.dontbreathe.world.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(DontBreatheMod.MOD_ID)
public class DontBreatheMod {
    public static final String MOD_ID = "dontbreathe";
    public static final Logger LOGGER = LogManager.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MOD_ID);

    public DontBreatheMod(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        ModCreativeTab.TABS.register(modBus);

        ModEntities.init();
        ModItems.init();
        ModFeatures.init();
        ModCreativeTab.init();

        modBus.addListener(this::registerAttributes);
        InfectionSystem.init(modBus);
        MobAudioSystem.init(modBus);
        LOGGER.info("Don't Breathe mod loaded");
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GODYONYSH.get(), EntityGodyonysh.createAttributes().build());
        event.put(ModEntities.MULTI_ARMED.get(), EntityMultiArmed.createAttributes().build());
        event.put(ModEntities.MULTI_ARMED_BRUTE.get(), EntityMultiArmedBrute.createAttributes().build());
        event.put(ModEntities.BLACK_EYED.get(), EntityBlackEyedStalker.createAttributes().build());
        event.put(ModEntities.COLOSSUS.get(), EntityColossus.createAttributes().build());
        event.put(ModEntities.CULTIST.get(), EntityCultist.createAttributes().build());
        event.put(ModEntities.BANDIT.get(), EntityBandit.createAttributes().build());
        event.put(ModEntities.CANNIBAL.get(), EntityCannibal.createAttributes().build());
        event.put(ModEntities.HUNTER.get(), EntityHunter.createAttributes().build());
    }
}
