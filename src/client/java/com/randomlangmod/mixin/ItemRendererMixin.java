package com.randomlangmod.mixin;

import com.randomlangmod.item.RandomItemImages;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    private boolean randomlangmod$replacing;

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void randomlangmod$replaceItemModel(ItemStack stack, ClientWorld world, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
        if (this.randomlangmod$replacing) {
            return;
        }

        ItemStack replacement = RandomItemImages.replacementFor(stack);
        if (replacement == stack) {
            return;
        }

        this.randomlangmod$replacing = true;
        try {
            cir.setReturnValue(((ItemRenderer) (Object) this).getModel(replacement, world, entity, seed));
        } finally {
            this.randomlangmod$replacing = false;
        }
    }
}
