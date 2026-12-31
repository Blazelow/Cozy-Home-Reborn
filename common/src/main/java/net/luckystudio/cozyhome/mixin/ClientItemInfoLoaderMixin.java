package net.luckystudio.cozyhome.mixin;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.luckystudio.cozyhome.client.CompatItemModels;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientItemInfoLoader.class)
public class ClientItemInfoLoaderMixin {
    @Inject(method = "scheduleLoad", at = @At("RETURN"), cancellable = true)
    private static void cozyhome$skipAbsentWoods(ResourceManager manager, Executor executor,
                                                 CallbackInfoReturnable<CompletableFuture<ClientItemInfoLoader.LoadedClientInfos>> cir) {
        cir.setReturnValue(CompatItemModels.filtered(cir.getReturnValue()));
    }
}
