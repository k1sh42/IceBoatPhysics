package dev.iceboat.physics.mixin;

import dev.iceboat.physics.NativeBoat;
import dev.iceboat.physics.YawPrediction;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.UpdateInterval;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Open vanilla's existing movement-update gate each tick, not a custom packet sender. */
@Mixin(value=ServerEntity.class,remap=false)
public abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;
    @Unique private boolean ibp$reportedFast;
    @Unique private ServerPlayer ibp$lastDriver;
    @Unique private float ibp$lastYaw;
    @Unique private int ibp$lead;
    @Unique private int ibp$lastPacketLead;
    @Unique private boolean ibp$reportedPrediction;

    @Inject(method="sendChanges",at=@At("HEAD"),require=0)
    private void ibp$sample(CallbackInfo ci){
        ServerPlayer p=NativeBoat.driver(entity);
        if(p==null){ibp$lastDriver=null;ibp$lead=0;ibp$reportedPrediction=false;return;}
        float yaw=entity.getYRot();
        float rate=p==ibp$lastDriver?YawPrediction.delta(yaw,ibp$lastYaw):0f;
        ibp$lastDriver=p;ibp$lastYaw=yaw;
        if(!p.entityTags().contains("iceboat_predict")){ibp$lead=0;ibp$reportedPrediction=false;return;}
        var in=p.getLastClientInput();
        // No anticipatory input: only lead a turn already observed on the server.
        boolean sameDirection=(rate>0 && in.right() && !in.left()) || (rate<0 && in.left() && !in.right());
        ibp$lead=YawPrediction.quantized(YawPrediction.lead(rate,p.connection.latency(),sameDirection));
    }
    @ModifyArgs(method="sendChanges",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerEntity;createMovePacket(Lnet/minecraft/world/entity/PositionPath;BBZZ)Lnet/minecraft/network/protocol/game/MovementPacket;"),require=0)
    private void ibp$predict(Args args){
        if(ibp$lead==0 && ibp$lastPacketLead==0) return;
        // Ordinary tracker packets only. Preserve position/path and pitch exactly.
        byte actual=args.get(1);
        args.set(1,YawPrediction.offset(actual,ibp$lead));
        args.set(4,true); // also restore actual yaw when prediction stops
        ibp$lastPacketLead=ibp$lead;
        ServerPlayer p=NativeBoat.driver(entity);
        if(p!=null && !ibp$reportedPrediction && p.entityTags().contains("iceboat_debug")){
            ibp$reportedPrediction=true;
            System.getLogger("IceBoatPhysics").log(System.Logger.Level.INFO,"0.0.6 yaw prediction active: tracker rotation only");
        }
    }

    @Redirect(method="sendChanges",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/UpdateInterval;test(I)Z"),require=0)
    private boolean ibp$fastBoatUpdates(UpdateInterval interval,int tick){
        boolean original=interval.test(tick);
        ServerPlayer player=NativeBoat.driver(entity);
        if((player==null || player.entityTags().contains("iceboat_vanillasync")) && ibp$lastPacketLead==0){
            ibp$reportedFast=false;
            return original;
        }
        if(player!=null && !ibp$reportedFast && player.entityTags().contains("iceboat_debug")){
            ibp$reportedFast=true;
            System.getLogger("IceBoatPhysics").log(System.Logger.Level.INFO,"0.0.6 fast tracker active: native movement gate every tick");
        }
        return true;
    }
}
