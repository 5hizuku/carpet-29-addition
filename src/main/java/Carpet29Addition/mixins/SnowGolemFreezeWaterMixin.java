package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.snowGolemFreezeWater;

@Mixin(SnowGolem.class)
public abstract class SnowGolemFreezeWaterMixin extends AbstractGolem
{
    protected SnowGolemFreezeWaterMixin(EntityType<? extends AbstractGolem> type, Level level){super(type, level);}
    @Inject(method ="aiStep",at = @At(value = "INVOKE", target = "net/minecraft/core/BlockPos.<init>(III)V"))
    //? if >=26.3{
    private void WaterToIce(CallbackInfo ci, @Local(name = "xx") int x, @Local(name = "yy") int y, @Local(name = "zz") int z)
    //? }else{
    /*private void WaterToIce(CallbackInfo ci, @Local(name = "j") int x, @Local(name = "k") int y, @Local(name = "l") int z)
    *///? }
    {
        if(!snowGolemFreezeWater)return;
        BlockPos icePos = new BlockPos(x, y-1, z);
        if(level().getBlockState(icePos).is(Blocks.WATER))
        {
            level().setBlockAndUpdate(icePos, Blocks.ICE.defaultBlockState());
        }
    }
}
