package dev.iceboat.physics.mixin;
import dev.iceboat.physics.SeatManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Entity.class,remap=false)
public abstract class ManagedSeatMixin {
    @Inject(method="baseTick",at=@At("TAIL"),require=0)
    private void ibp$cleanup(CallbackInfo ci){SeatManager.cleanup((Entity)(Object)this);}
}
