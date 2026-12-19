//? if <26.3{
/*package Carpet29Addition.mixins;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import static Carpet29Addition.RegistrationRules.correctMiningFatigue3;

@Mixin(Player.class)
public class CorrectMiningFatigue3Mixin
{
    @ModifyConstant(method = "getDestroySpeed", constant = @Constant(floatValue = 0.0027F))
    public float correctMiningSpeed(float constant){return correctMiningFatigue3 ? constant * 10 : constant;}
}
*///? }
