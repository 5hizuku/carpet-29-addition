package Carpet29Addition.mixins;

import Carpet29Addition.Carpet29AdditionServer;

import carpet.api.settings.SettingsManager;
import carpet.utils.Messenger;

import net.minecraft.commands.CommandSourceStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SettingsManager.class)
public abstract class ModVersionDisplayMixin
{
    @Inject(method = "listAllSettings", at = @At(value = "INVOKE", target = "java/util/ArrayList.<init>()V"))
    private void carpet_29_addition$showModVersion(CommandSourceStack source, CallbackInfoReturnable<Integer> cir)
    {
        Messenger.m(source, "g " + Carpet29AdditionServer.MOD_FANCY_NAME + " version: " + Carpet29AdditionServer.getVersion());
    }
}
