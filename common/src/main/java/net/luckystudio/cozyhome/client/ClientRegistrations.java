package net.luckystudio.cozyhome.client;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.LiquidBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkBlockEntity;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens;
import java.util.function.BiConsumer;
import net.luckystudio.cozyhome.entity.custom.SeatRenderer;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.block.util.ModMenuTypes;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.custom.toolrack.ToolRackBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerScreen;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterScreen;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlockEntityRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockModel;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockModel;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.QuartzGrandfatherClockDialModel;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairModel;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaModel;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeModel;
import net.luckystudio.cozyhome.entity.model.CushionModel;
import net.luckystudio.cozyhome.entity.model.SeatEntityModel;
import net.luckystudio.cozyhome.item.renderer.BathtubSpecialRenderer;
import net.luckystudio.cozyhome.item.renderer.ChairSpecialRenderer;
import net.luckystudio.cozyhome.item.renderer.SofaSpecialRenderer;
import net.luckystudio.cozyhome.item.renderer.WallClockSpecialRenderer;

/** The client registrations that are identical on every loader; the loader module supplies the actual registry. */
public class ClientRegistrations {

    /** Makes the wall mirrors open their screen. Only the client calls this. */
    public static void mirrorScreen() {
        MirrorClientHooks.opener = (player, fullBody) -> net.minecraft.client.Minecraft.getInstance().setScreenAndShow(new net.luckystudio.cozyhome.block.custom.wall_mirrors.MirrorScreen(player, fullBody));
    }


    public interface LayerRegistrar {
        void register(ModelLayerLocation layer, Supplier<LayerDefinition> definition);
    }

    public interface SpecialRendererRegistrar {
        void register(Identifier id, MapCodec<? extends SpecialModelRenderer.Unbaked<?>> codec);
    }

    public static void menuScreens(BiConsumer<Identifier, MenuScreens.ScreenConstructor<?, ?>> out) {
        screen(out, ModMenuTypes.STORAGE_COUNTER_SCREEN_HANDLER, StorageCounterScreen::new);
        screen(out, ModMenuTypes.DRAWER_SCREEN_HANDLER, DrawerScreen::new);
    }

    public static void entityRenderers(BiConsumer<Identifier, EntityRendererProvider<?>> out) {
        entity(out, ModEntities.SEAT_ENTITY, SeatRenderer::new);
    }

    public static void blockEntityRenderers(BiConsumer<Identifier, BlockEntityRendererProvider<?, ?>> out) {
        blockEntity(out, ModBlockEntityTypes.TELESCOPE_BLOCK_ENTITY, TelescopeBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.SINK_BLOCK_ENTITY, LiquidBlockEntityRenderer<SinkBlockEntity>::new);
        blockEntity(out, ModBlockEntityTypes.BATHTUB_BLOCK_ENTITY, LiquidBlockEntityRenderer<BathTubBlockEntity>::new);
        blockEntity(out, ModBlockEntityTypes.ITEM_RACK_BLOCK_ENTITY, ToolRackBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.SOFA_BLOCK_ENTITY, SofaBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.COUCH_BLOCK_ENTITY, CouchBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.CHAIR_BLOCK_ENTITY, ChairBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.GRANDFATHER_CLOCK_BLOCK_ENTITY, GrandfatherClockBlockEntityRenderer::new);
        blockEntity(out, ModBlockEntityTypes.WALL_CLOCK_BLOCK_ENTITY, WallClockBlockEntityRenderer::new);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(
            BiConsumer<Identifier, MenuScreens.ScreenConstructor<?, ?>> out, MenuType<M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        out.accept(BuiltInRegistries.MENU.getKey(type), factory);
    }

    private static <T extends Entity> void entity(
            BiConsumer<Identifier, EntityRendererProvider<?>> out, EntityType<T> type, EntityRendererProvider<T> provider) {
        out.accept(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(
            BiConsumer<Identifier, BlockEntityRendererProvider<?, ?>> out, BlockEntityType<T> type, BlockEntityRendererProvider<T, S> provider) {
        out.accept(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }

    public static void layerDefinitions(LayerRegistrar registrar) {
        registrar.register(ModEntityModelLayers.SEAT, SeatEntityModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.TELESCOPE, TelescopeModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.SOFA, SofaModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.SOFA_CUSHION, SofaCushionModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.COUCH_CUSHION, CouchCushionModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.CHAIR, ChairModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.CUSHION, CushionModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.GRANDFATHER_CLOCK, GrandfatherClockModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.WALL_CLOCK, WallClockModel::getTexturedModelData);
        registrar.register(ModEntityModelLayers.QUARTZ_GRANDFATHER_CLOCK_DIAL, QuartzGrandfatherClockDialModel::getTexturedModelData);
    }

    /** Item model types used by assets/cozyhome/items/*.json for the items that are drawn from code. */
    public static void specialModelRenderers(SpecialRendererRegistrar registrar) {
        registrar.register(CozyHome.id("chair"), ChairSpecialRenderer.Unbaked.CODEC);
        registrar.register(CozyHome.id("sofa"), SofaSpecialRenderer.Unbaked.CODEC);
        registrar.register(CozyHome.id("wall_clock"), WallClockSpecialRenderer.Unbaked.CODEC);
        registrar.register(CozyHome.id("bathtub"), BathtubSpecialRenderer.Unbaked.CODEC);
    }
}
