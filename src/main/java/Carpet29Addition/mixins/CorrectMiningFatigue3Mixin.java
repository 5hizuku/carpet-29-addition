//? if <26.3{
/*package Carpet29Addition.mixins;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import static Carpet29Addition.RegistrationRules.correctMiningFatigue3;

@Mixin(Player.class)
public class CorrectMiningFatigue3Mixin
{
    //? if > 26.1{
    @ModifyVariable(method = "getDestroySpeed", at = @At(value = "STORE", ordinal = 0), name = "scale")
    private float correctMiningSpeed(float scale){return correctMiningFatigue3 && scale == 0.0027F ? 0.027F : scale;}
    //? }else{
    /^@ModifyVariable(method = "getDestroySpeed", at = @At("STORE"), index = 3)
    private float correctMiningSpeed(float scale){return correctMiningFatigue3 && scale == 0.0027F ? 0.027F : scale;}
    ^///? }
    //直接改的话会跟REMS冲突，判断他是不是错误的数据，如果是错的话就改成对的，如果是对的话，说明被REMS改了，就不改了

}
*///? }
