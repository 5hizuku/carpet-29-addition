//? if >= 26.4{
/*package Carpet29Addition.mixins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.snowGolemShootIceBalls;

@Mixin(SnowGolem.class)
public class SnowGolemShootIceBallsMixin extends AbstractGolem
{
    protected SnowGolemShootIceBallsMixin(EntityType<? extends AbstractGolem> type, Level level){super(type, level);}
    @Inject(method ="performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void replaceIceBallWithSnowBall(LivingEntity target, float power, CallbackInfo ci)
    {
        if(!snowGolemShootIceBalls)return;
        double xd = target.getX() - this.getX();
        double yd = target.getEyeY() - (double)1.1F;
        double zd = target.getZ() - this.getZ();
        double yo = Math.sqrt(xd * xd + zd * zd) * (double)0.2F;
        Level var12 = this.level();
        if (var12 instanceof ServerLevel serverLevel)
        {
            ItemStack itemStack = new ItemStack(Items.ICE_BALL);
            Projectile.spawnProjectile(new IceBall(serverLevel, this, itemStack), serverLevel, itemStack, (projectile) -> projectile.shoot(xd, yd + yo - projectile.getY(), zd, 1.6F, this.rangedAttackUncertainty(serverLevel)));
        }
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        ci.cancel();
    }
    @Unique
    public float rangedAttackUncertainty(final Level level){return 12.0F;}
}
*///? }