package net.luckystudio.cozyhome.neoforge;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.client.ClientRegistrations;
import net.luckystudio.cozyhome.client.ModRenderLayers;

@Mod(value = CozyHome.MOD_ID, dist = Dist.CLIENT)
public class CozyHomeNeoForgeClient {

    public CozyHomeNeoForgeClient(IEventBus modEventBus) {
        ClientRegistrations.mirrorScreen();
        modEventBus.addListener(CozyHomeNeoForgeClient::registerLayerDefinitions);
        modEventBus.addListener(CozyHomeNeoForgeClient::registerClientContent);
        modEventBus.addListener(CozyHomeNeoForgeClient::registerBlockTintSources);
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ClientRegistrations.layerDefinitions(event::registerLayerDefinition);
    }

    private static void registerClientContent(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> ClientRegistrations.menuScreens(helper::register));
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> ClientRegistrations.entityRenderers(helper::register));
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> ClientRegistrations.blockEntityRenderers(helper::register));
        event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, helper -> ClientRegistrations.specialModelRenderers(helper::register));
    }

    private static void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(ModRenderLayers.containsTintSources(), ModRenderLayers.containsBlocks());
        event.register(ModRenderLayers.dyedTintSources(), ModRenderLayers.dyedBlocks());
    }
}
