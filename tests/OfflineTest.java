import dev.iceboat.physics.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;
public class OfflineTest {
 static int n;
 static void check(boolean v,String s){if(!v)throw new AssertionError(s); n++;}
 static class E extends Entity {Set<String> t; List<Entity> p; E(Set<String> t,Entity... p){this.t=t;this.p=List.of(p);} public Set<String> entityTags(){return t;} public List<Entity> getPassengers(){return p;}}
 static class P extends ServerPlayer {boolean enabled; P(boolean e){enabled=e;} public Set<String> entityTags(){return enabled?Set.of("iceboat"):Set.of();} public List<Entity> getPassengers(){return List.of();}}
 static class B extends AbstractBoat {boolean auth; List<Entity> p; boolean tag=true; B(boolean a,Entity... p){auth=a;this.p=List.of(p);} public Set<String> entityTags(){return tag?Set.of("iceboat_native"):Set.of();} public List<Entity> getPassengers(){return p;} public boolean isLocalInstanceAuthoritative(){return auth;}}
 public static void main(String[] a){
 P p=new P(true), off=new P(false); E anchor=new E(Set.of("iceboat_anchor")); E nested=new E(Set.of("iceboat_anchor"),p); E spacer=new E(Set.of("iceboat_seat_spacer"));
 check(NativeBoat.driver(new B(true,anchor,p))==p,"legacy");
 check(NativeBoat.driver(new B(true,nested))==p,"center");
 check(NativeBoat.driver(new B(true,nested,spacer))==p,"front");
 check(NativeBoat.driver(new B(false,nested,spacer))==null,"authority");
 check(NativeBoat.driver(new B(true,p))==null,"direct front rejected");
 check(NativeBoat.driver(new B(true,anchor,off))==null,"untagged driver");
 check(NativeBoat.driver(new B(true,nested,new E(Set.of())))==null,"unrelated rear");
 check(NativeBoat.driver(new B(true,nested,p))==null,"two drivers");
 check(NativeBoat.driver(new B(true,new E(Set.of("iceboat_anchor"),p,off)))==null,"two nested");
 check(NativeBoat.driver(new B(true,anchor))==null,"empty");
 B b=new B(true,nested);b.tag=false;check(NativeBoat.driver(b)==null,"untagged boat");
 check(YawPrediction.delta(-179,179)==2,"wrap positive");
 check(YawPrediction.delta(179,-179)==-2,"wrap negative");
 check(YawPrediction.lead(4,139,true)>YawPrediction.lead(4,0,true),"adaptive");
 check(YawPrediction.lead(20,139,true)==12,"cap");
 check(YawPrediction.lead(-20,139,true)==-12,"negative cap");
 check(YawPrediction.lead(4,139,false)==0,"release");
 check(YawPrediction.lead(40,139,true)==0,"snap");
 check(YawPrediction.lead(Float.NaN,139,true)==0,"nan");
 check(YawPrediction.offset((byte)127,2)==(byte)-127,"byte wrap");
 check(YawPrediction.offset((byte)14,0)==14,"restore");
 System.out.println(n+"/"+n+" offline logic assertions passed");}
}
