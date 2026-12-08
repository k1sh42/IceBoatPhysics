package dev.iceboat.physics;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

/** Server-only seat lifecycle, separate from the tested physics. */
public final class SeatManager {
    public static final String MANAGED="iceboat_managed", OWNED="iceboat_auto_seat";
    private SeatManager() {}
    public static boolean managedSeat(Entity e) {
        return e instanceof ArmorStand && e.entityTags().contains(OWNED);
    }
    public static boolean canMount(ServerPlayer player, AbstractBoat boat) {
        return NativeBoat.tagged(boat) && player.entityTags().contains("iceboat")
            && !player.isSpectator() && !player.isShiftKeyDown() && player.getVehicle()==null
            && !boat.isRemoved();
    }
    /** Reuse an empty, compatible seat; never evict a player or unrelated passenger. */
    public static Entity emptySeat(AbstractBoat boat) {
        List<Entity> p=boat.getPassengers();
        if(p.isEmpty() || p.size()>2 || !(p.get(0) instanceof ArmorStand)
           || !NativeBoat.anchor(p.get(0)) || !p.get(0).getPassengers().isEmpty()) return null;
        if(p.size()==2 && (!p.get(1).entityTags().contains(NativeBoat.SPACER)
           || p.get(1) instanceof ServerPlayer || !p.get(1).getPassengers().isEmpty())) return null;
        return p.get(0);
    }
    private static void flag(ArmorStand stand,String name) throws ReflectiveOperationException {
        Method m=ArmorStand.class.getDeclaredMethod(name,boolean.class);
        m.setAccessible(true); m.invoke(stand,true);
    }
    private static ArmorStand create(ServerLevel level,AbstractBoat boat,String role) throws ReflectiveOperationException {
        ArmorStand stand=new ArmorStand(level,boat.getX(),boat.getY(),boat.getZ());
        flag(stand,"setSmall"); flag(stand,"setMarker");
        stand.setInvisible(true); stand.setNoGravity(true); stand.setSilent(true);
        if(!stand.addTag(OWNED)||!stand.addTag(role)) throw new IllegalStateException("Cannot tag seat");
        return stand;
    }
    public static boolean mount(ServerPlayer player,AbstractBoat boat,ServerLevel level,boolean front) {
        if(!canMount(player,boat)) return false;
        Entity existing=emptySeat(boat);
        if(existing!=null) return player.startRiding(existing,true,true);
        if(!boat.getPassengers().isEmpty()) return false;
        List<ArmorStand> created=new ArrayList<>(); boolean success=false;
        try {
            ArmorStand seat=create(level,boat,NativeBoat.ANCHOR); created.add(seat);
            if(!level.addFreshEntity(seat)||!seat.startRiding(boat,true,true)) return false;
            if(front) {
                ArmorStand spacer=create(level,boat,NativeBoat.SPACER); created.add(spacer);
                if(!level.addFreshEntity(spacer)||!spacer.startRiding(boat,true,true)) return false;
            }
            if(!player.startRiding(seat,true,true)) return false;
            if(!boat.addTag(MANAGED) && !boat.entityTags().contains(MANAGED)) return false;
            success=true; return true;
        } catch(ReflectiveOperationException | RuntimeException | LinkageError ex) {
            System.getLogger("IceBoatPhysics").log(System.Logger.Level.WARNING,"Automatic seat creation failed",ex);
            return false;
        } finally {
            if(!success) for(ArmorStand s:created) {
                if(player.getVehicle()==s) player.stopRiding();
                s.discard();
            }
        }
    }
    public static void cleanup(Entity e) {
        if(!managedSeat(e)) return;
        Entity boat=e.getVehicle();
        if(!NativeBoat.tagged(boat) || boat.isRemoved()) {
            e.ejectPassengers(); e.discard();
        }
    }
    public static boolean blockedPassenger(Entity boat, Entity p) {
        return NativeBoat.tagged(boat) && boat.entityTags().contains(MANAGED) && !managedSeat(p);
    }
}
