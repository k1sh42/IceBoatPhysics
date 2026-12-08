package dev.iceboat.physics.mixin;
import dev.iceboat.physics.NativeBoat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=AbstractBoat.class,remap=false)
public abstract class AbstractBoatMixin {
    @Shadow private void controlBoat(){throw new AssertionError();}
    @Unique private boolean ibp$ran;
    @Unique private int ibp$debug;
    @Unique private boolean ibp$warned;
    @Inject(method="tick",at=@At("HEAD"),require=0)
    private void ibp$begin(CallbackInfo ci){ibp$ran=false;}
    // Use original steering after original flotation/friction and before original move/collision.
    @Inject(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;floatBoat()V",shift=At.Shift.AFTER),require=0)
    private void ibp$drive(CallbackInfo ci){
        AbstractBoat b=(AbstractBoat)(Object)this;
        if(!NativeBoat.tagged(b)) return;
        ServerPlayer p=NativeBoat.driver(b);
        if(p==null){b.setInput(false,false,false,false);return;}
        Input in=p.getLastClientInput();
        b.setInput(in.left(),in.right(),in.forward(),in.backward());
        controlBoat();
        ibp$ran=true;
    }
    @Inject(method="tick",at=@At("TAIL"),require=0)
    private void ibp$end(CallbackInfo ci){
        AbstractBoat b=(AbstractBoat)(Object)this;
        if(!NativeBoat.tagged(b)) return;
        ServerPlayer p=NativeBoat.driver(b);
        if(p==null){
            if(!ibp$warned && b.getPassengers().size()==2){ibp$warned=true; System.getLogger("IceBoatPhysics").log(System.Logger.Level.WARNING,"Native test not active: check seat order, player tag and authority");}
            return;
        }
        if(!ibp$ran && !ibp$warned){ibp$warned=true; System.getLogger("IceBoatPhysics").log(System.Logger.Level.WARNING,"Native control hook did not execute");}
        if(p.entityTags().contains("iceboat_debug") && ++ibp$debug%10==0){
            var v=b.getDeltaMovement();
            System.getLogger("IceBoatPhysics").log(System.Logger.Level.INFO,String.format(java.util.Locale.ROOT,"native ran=%s step=%.1f speed=%.2f blocks/s y=%.3f yaw=%.1f",ibp$ran,b.maxUpStep(),Math.hypot(v.x(),v.z())*20,b.getY(),b.getYRot()));
        }
    }
}
