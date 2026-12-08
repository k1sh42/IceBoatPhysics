package dev.iceboat.physics.mixin;
import dev.iceboat.physics.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=AbstractBoat.class,remap=false)
public abstract class ManagedBoatMixin {
    @Inject(method="interact",at=@At("HEAD"),cancellable=true,require=0)
    private void ibp$interact(Player player,InteractionHand hand,Vec3 location,CallbackInfoReturnable<InteractionResult> ci) {
        AbstractBoat b=(AbstractBoat)(Object)this;
        if(!NativeBoat.tagged(b) || !(player instanceof ServerPlayer p)) return;
        // Legacy pig / manual rear-seat vessels keep their original vanilla interaction.
        var passengers=b.getPassengers();
        if(!b.entityTags().contains(SeatManager.MANAGED) && !passengers.isEmpty()
           && NativeBoat.anchor(passengers.get(0)) && !(passengers.get(0) instanceof net.minecraft.world.entity.decoration.ArmorStand)) return;
        if(p.isSpectator()) return;
        // Consume all ordinary clicks on a dedicated racer; don't let a player mount the boat itself.
        if(b.level() instanceof ServerLevel level && SeatManager.mount(p,b,level,IceBoatMod.frontSeat()))
            ci.setReturnValue(InteractionResult.SUCCESS);
        else ci.setReturnValue(InteractionResult.FAIL);
    }
    @Inject(method="canAddPassenger",at=@At("HEAD"),cancellable=true,require=0)
    private void ibp$oneDriver(Entity p,CallbackInfoReturnable<Boolean> ci) {
        if(SeatManager.blockedPassenger((Entity)(Object)this,p)) ci.setReturnValue(false);
    }
}
