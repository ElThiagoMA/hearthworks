package dev.hearthworks;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import toughasnails.api.temperature.TemperatureHelper;

@Mod(Hearthworks.MOD_ID)
public class Hearthworks {
    public static final String MOD_ID = "hearthworks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Hearthworks(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, HearthConfig.SPEC);
        HearthBlocks.BLOCKS.register(modEventBus);
        HearthBlocks.ITEMS.register(modEventBus);
        HearthBlockEntities.TYPES.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(HearthBlocks.FROST_WARD_ITEM);
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        // Tough As Nails creates its API instance in its own mod constructor, which has already run by now.
        // Order matters: the winter cap goes first so Create heat is applied on top of it.
        event.enqueueWork(() -> {
            TemperatureHelper.registerPositionalTemperatureModifier(new EternalWinterModifier());
            TemperatureHelper.registerPositionalTemperatureModifier(new CreateHeatModifier());
            LOGGER.info("Hearthworks: registered winter and Create heat temperature modifiers");
        });
    }
}
