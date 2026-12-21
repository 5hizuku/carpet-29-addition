package Carpet29Addition.mixins;

import Carpet29Addition.utils.ModVersion;

import carpet.CarpetServer;
import carpet.api.settings.SettingsManager;
import carpet.utils.Messenger;

import net.minecraft.commands.CommandSourceStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
 *   为什么需要这个 mixin：
 *   输入 /carpet（不带参数）时，Carpet 执行的是 SettingsManager#listAllSettings，
 *   它只会打印自己构造函数里传进来的那串 version（也就是 Carpet 自己的版本号），
 *   并没有留给扩展追加版本行的口子（CarpetExtension#version() 在当前版本里 /carpet 根本没用到）。
 *   本模组的规则是解析进 CarpetServer.settingsManager（主管理器）的，所以 /carpet 走的就是它。
 *   这里在 listAllSettings 一开头插一行，把本模组版本显示在 /carpet 输出的最上面。
 *   只对主管理器生效——别的扩展如果也自带 SettingsManager，它们的 listAllSettings 不能被贴上我们的版本。
 * */
@Mixin(SettingsManager.class)
public abstract class SettingsManagerVersionMixin
{
    @Inject(method = "listAllSettings", at = @At(value = "INVOKE", target = "java/util/ArrayList.<init> ()V"))
    private void carpet_29_addition$showModVersion(CommandSourceStack source, CallbackInfoReturnable<Integer> cir)
    {
        if ((Object)this != CarpetServer.settingsManager)return;//不用管报错
        Messenger.m(source, "g Carpet 29 Addition version: " + ModVersion.getVersion());
    }
}
