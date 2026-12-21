package Carpet29Addition.mixins;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import static Carpet29Addition.RegistrationRules.fixWaterPushRange;

@Mixin(Entity.class)
public class FixWaterPushRangeMixin
{
    /*
    @Inject(method = "getFluidInteractionBox", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getVehicle()Lnet/minecraft/world/entity/Entity;"))
    private void fixWaterPushRange(CallbackInfoReturnable<AABB> cir)
    {
        if(!fixWaterPushRange)return;
        AABB box = this.bb.deflate(0.0000001);
    }*/
    @ModifyConstant(method = "getFluidInteractionBox", constant = @Constant(doubleValue = 0.001))
    private double fixWaterPushRange(double original)
    {
        if(original != 0.001 || !fixWaterPushRange)return original;
        return 0.0000001;
    }
}
