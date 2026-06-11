package com.randomlangmod.mixin;

import com.randomlangmod.lang.RandomLanguageManager;
import net.minecraft.client.resource.language.TranslationStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TranslationStorage.class)
public abstract class TranslationStorageMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private void randomlangmod$replaceTranslation(String key, String fallback, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(RandomLanguageManager.translate(key, cir.getReturnValue()));
    }
}
