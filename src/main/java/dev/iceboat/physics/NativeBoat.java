package dev.iceboat.physics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import java.util.List;
public final class NativeBoat {
    public static final String BOAT="iceboat_native", ANCHOR="iceboat_anchor", SPACER="iceboat_seat_spacer";
    private NativeBoat() {}
    public static boolean tagged(Entity e) {return e instanceof AbstractBoat && e.entityTags().contains(BOAT);}
    public static boolean anchor(Entity e) {return e != null && !(e instanceof ServerPlayer) && e.entityTags().contains(ANCHOR);}
    public static ServerPlayer driver(Entity e) {
        if (!tagged(e)) return null;
        List<Entity> p=e.getPassengers();
        if(p.isEmpty() || p.size()>2 || !anchor(p.get(0)) || !e.isLocalInstanceAuthoritative()) return null;
        Entity seat=p.get(0);
        List<Entity> riders=seat.getPassengers();
        ServerPlayer player=null;
        // Legacy rear seat (0.0.4/0.0.5), no changes to physics.
        if(p.size()==2 && p.get(1) instanceof ServerPlayer direct && riders.isEmpty()) player=direct;
        // Nested seat: one invisible non-controlling anchor, optionally a rear spacer.
        else if(riders.size()==1 && riders.get(0) instanceof ServerPlayer nested &&
                (p.size()==1 || (!(p.get(1) instanceof ServerPlayer) && p.get(1).entityTags().contains(SPACER) && p.get(1).getPassengers().isEmpty()))) player=nested;
        if(player==null || !player.entityTags().contains("iceboat")) return null;
        return player;
    }
}
