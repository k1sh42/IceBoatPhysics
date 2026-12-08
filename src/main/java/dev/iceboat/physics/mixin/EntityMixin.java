package dev.iceboat.physics.mixin;
import com.google.common.collect.ImmutableList;
import dev.iceboat.physics.NativeBoat;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Entity.class,remap=false)
public abstract class EntityMixin {
    @Shadow private ImmutableList<Entity> passengers;
    // Vanilla may put a newly mounting player ahead of a mob. Keep our tagged dummy first.
    @Inject(method="addPassenger",at=@At("RETURN"),require=0)
    private void ibp$order(Entity passenger, CallbackInfo ci) {
        Entity self=(Entity)(Object)this;
        if(!NativeBoat.tagged(self)||passengers.size()!=2) return;
        Entity a=passengers.get(0), b=passengers.get(1);
        if(a instanceof ServerPlayer p && p.entityTags().contains("iceboat") && NativeBoat.anchor(b)) {
            passengers=ImmutableList.of(b,a);
        }
    }
    @Inject(method="maxUpStep",at=@At("HEAD"),cancellable=true,require=0)
    private void ibp$step(CallbackInfoReturnable<Float> ci) {
        Entity self=(Entity)(Object)this;
        ServerPlayer p=NativeBoat.driver(self);
        if(p!=null && !p.entityTags().contains("iceboat_nostep")) ci.setReturnValue(1.0f);
    }
}
