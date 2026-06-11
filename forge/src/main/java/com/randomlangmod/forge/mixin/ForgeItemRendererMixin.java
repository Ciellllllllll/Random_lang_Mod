package com.randomlangmod.forge.mixin;

import com.randomlangmod.forge.item.ForgeRandomItemImages;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ForgeItemRendererMixin {
    private boolean randomlangmod$replacing;

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void randomlangmod$replaceItemModel(ItemStack stack, ClientLevel level, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
        if (this.randomlangmod$replacing) {
            return;
        }

        ItemStack replacement = ForgeRandomItemImages.replacementFor(stack);
        if (replacement == stack) {
            return;
        }

        this.randomlangmod$replacing = true;
        try {
            cir.setReturnValue(((ItemRenderer) (Object) this).getModel(replacement, level, entity, seed));
        } finally {
            this.randomlangmod$replacing = false;
        }
    }
}
