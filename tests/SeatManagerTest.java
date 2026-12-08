import dev.iceboat.physics.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.server.level.*;
public class SeatManagerTest {
 static int n;
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);n++;}
 static Boat boat(){Boat b=new Boat();b.addTag(NativeBoat.BOAT);b.addTag(SeatManager.MANAGED);return b;}
 static ServerPlayer player(){ServerPlayer p=new ServerPlayer();p.addTag("iceboat");return p;}
 public static void main(String[] args){
  ServerLevel level=new ServerLevel(); Boat b=boat(); ServerPlayer p=player(), q=player();
  check(!SeatManager.canMount(p,new Boat()),"ordinary boat ignored");
  check(!SeatManager.canMount(new ServerPlayer(),b),"unauthorized player");
  p.spectator=true;check(!SeatManager.canMount(p,b),"spectator");p.spectator=false;
  p.shift=true;check(!SeatManager.canMount(p,b),"sneaking");p.shift=false;
  check(SeatManager.mount(p,b,level,false),"center mount");
  check(b.getPassengers().size()==1,"one center seat");
  Entity seat=b.getPassengers().get(0);
  check(SeatManager.managedSeat(seat),"managed seat");
  check(p.getVehicle()==seat && NativeBoat.driver(b)==p,"native driver recognized");
  check(!SeatManager.mount(q,b,level,false),"second driver blocked");
  check(NativeBoat.driver(b)==p,"first driver retained");
  check(SeatManager.blockedPassenger(b,new Entity()),"mob blocked");
  check(!SeatManager.blockedPassenger(new Boat(),q),"ordinary boarding unchanged");
  check(!SeatManager.blockedPassenger(b,seat),"own seat allowed");
  p.stopRiding();check(NativeBoat.driver(b)==null,"dismount releases driver");
  check(SeatManager.mount(q,b,level,true),"seat reused");
  check(q.getVehicle()==seat && level.spawned.size()==1,"no duplicates; config only affects new seats");
  b.discard();SeatManager.cleanup(seat);check(seat.isRemoved()&&q.getVehicle()==null,"boat removal cleans seat and rider");
  Boat f=boat();ServerPlayer r=player();check(SeatManager.mount(r,f,level,true),"front mount");
  check(f.getPassengers().size()==2&&NativeBoat.driver(f)==r,"front recognized");
  check(f.getPassengers().get(1).entityTags().contains(NativeBoat.SPACER),"front spacer");
  f.removeTag(NativeBoat.BOAT);for(Entity e:java.util.List.copyOf(f.getPassengers())) SeatManager.cleanup(e);
  check(f.getPassengers().isEmpty()&&r.getVehicle()==null,"untag cleanup");
  ServerLevel fail=new ServerLevel();fail.limit=1;Boat fb=boat();ServerPlayer fp=player();
  check(!SeatManager.mount(fp,fb,fail,true),"second spawn failure");
  check(fb.getPassengers().isEmpty()&&fp.getVehicle()==null&&fail.spawned.get(0).isRemoved(),"spawn rollback");
  Boat occupied=boat();Entity mob=new Entity();mob.startRiding(occupied,true,true);
  check(!SeatManager.mount(player(),occupied,level,false)&&mob.getVehicle()==occupied,"unrelated passenger untouched");
  ServerLevel rl=new ServerLevel();Boat rb=boat();ServerPlayer rp=player();rp.denyRide=true;
  check(!SeatManager.mount(rp,rb,rl,false)&&rb.getPassengers().isEmpty()&&rl.spawned.get(0).isRemoved(),"failed player ride rollback");
  ArmorStand manual=new ArmorStand(level,0,0,0);manual.addTag(NativeBoat.ANCHOR);SeatManager.cleanup(manual);check(!manual.isRemoved(),"legacy manual seat untouched");
  Boat dead=boat();dead.discard();check(!SeatManager.canMount(player(),dead),"removed boat blocked");
  System.out.println(n+"/"+n+" simulated seat lifecycle assertions passed");
 }
}
