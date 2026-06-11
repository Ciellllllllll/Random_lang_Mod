package com.randomlangmod.forge.mixin;

import com.randomlangmod.forge.lang.ForgeRandomLanguageManager;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Language.class)
public abstract class ForgeLanguageMixin {
    @Inject(method = "getOrDefault(Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    private void randomlangmod$replaceTranslation(String key, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(ForgeRandomLanguageManager.translate(key, cir.getReturnValue()));
    }
}
