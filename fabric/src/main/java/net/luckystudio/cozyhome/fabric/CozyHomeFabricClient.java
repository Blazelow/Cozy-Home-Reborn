package net.luckystudio.cozyhome.fabric;

import net.minecraft.core.Registry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.luckystudio.cozyhome.client.ClientRegistrations;
import net.luckystudio.cozyhome.client.ModRenderLayers;

public class CozyHomeFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientRegistrations.mirrorScreen();
        ClientRegistrations.menuScreens((id, factory) -> Registry.register(BuiltInClientRegistries.MENU_SCREEN, id, factory));

        ClientRegistrations.layerDefinitions((layer, definition) -> ModelLayerRegistry.registerModelLayer(layer, definition::get));

        ClientRegistrations.entityRenderers((id, provider) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider));
        ClientRegistrations.blockEntityRenderers((id, provider) -> Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, id, provider));
        ClientRegistrations.specialModelRenderers((id, codec) -> Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, id, codec));

        BlockColorRegistry.register(ModRenderLayers.containsTintSources(), ModRenderLayers.containsBlocks());
        BlockColorRegistry.register(ModRenderLayers.dyedTintSources(), ModRenderLayers.dyedBlocks());
    }
}
