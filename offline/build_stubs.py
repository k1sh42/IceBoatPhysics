# Compile-only signature models. Never packaged in the mod jar.
from pathlib import Path
import subprocess, shutil, sys
root=Path(__file__).resolve().parent.parent
out=root/'offline-build'; out.mkdir(exist_ok=True)
stubs=out/'stubs'; classes=out/'classes'; stubclasses=out/'stubclasses'
for p in (stubs,classes,stubclasses):
    if p.exists(): shutil.rmtree(p)
    p.mkdir()
def add(name, body):
    pkg,cls=name.rsplit('.',1); f=stubs.joinpath(*pkg.split('.'),cls+'.java'); f.parent.mkdir(parents=True,exist_ok=True); f.write_text('package '+pkg+';\n'+body+'\n')
for annotation,body in {
'Mixin':'Class<?>[] value() default {}; boolean remap() default true;',
'Final':'', 'Shadow':'boolean remap() default true;', 'Unique':'boolean silent() default false;'}.items():
    add('org.spongepowered.asm.mixin.'+annotation,'import java.lang.annotation.*; @Retention(RetentionPolicy.'+('CLASS' if annotation=='Mixin' else 'RUNTIME')+') public @interface '+annotation+' { '+body+' }')
add('org.spongepowered.asm.mixin.injection.At','import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface At { String value(); String target() default ""; Shift shift() default Shift.NONE; enum Shift { BEFORE, AFTER, BY, NONE } }')
add('org.spongepowered.asm.mixin.injection.ModifyArgs','import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface ModifyArgs { String[] method(); At at(); int require() default -1; }')
add('org.spongepowered.asm.mixin.injection.invoke.arg.Args','public abstract class Args {public <T> T get(int index){return null;} public abstract <T> void set(int index,T value);}')
add('org.spongepowered.asm.mixin.injection.Redirect','import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface Redirect { String[] method(); At at(); int require() default -1; }')
add('org.spongepowered.asm.mixin.injection.Inject','import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface Inject { String[] method(); At[] at(); boolean cancellable() default false; int require() default -1; }')
add('org.spongepowered.asm.mixin.injection.callback.CallbackInfo','public class CallbackInfo { public void cancel() {} }')
add('org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable','public class CallbackInfoReturnable<T> extends CallbackInfo {public void setReturnValue(T value) {}}')
add('com.google.common.collect.ImmutableList','public abstract class ImmutableList<E> extends java.util.AbstractList<E> { public static <E> ImmutableList<E> of(E a,E b){return null;} }')
add('net.minecraft.world.phys.Vec3','public class Vec3 {public double x(){return 0;} public double z(){return 0;}}')
add('net.minecraft.world.entity.Entity','''import java.util.*; import net.minecraft.world.phys.Vec3; import net.minecraft.world.level.Level;
public class Entity {private Set<String> tags=new HashSet<>(); private List<Entity> riders=new ArrayList<>(); private Entity vehicle; private boolean removed; public boolean spectator,shift,denyRide; public Level world;
public Set<String> entityTags(){return tags;} public boolean addTag(String s){return tags.add(s);} public boolean removeTag(String s){return tags.remove(s);} public List<Entity> getPassengers(){return List.copyOf(riders);} public boolean isLocalInstanceAuthoritative(){return true;} public float maxUpStep(){return 0;} public Vec3 getDeltaMovement(){return null;} public double getX(){return 0;} public double getY(){return 0;} public double getZ(){return 0;} public float getYRot(){return 0;} public void setYRot(float f){} public void setPos(Vec3 v){} public Level level(){return world;} public boolean isSpectator(){return spectator;} public boolean isShiftKeyDown(){return shift;} public boolean isRemoved(){return removed;} public Entity getVehicle(){return vehicle;} public boolean startRiding(Entity e,boolean force,boolean events){if(denyRide)return false; stopRiding(); vehicle=e; e.riders.add(this);return true;} public void stopRiding(){if(vehicle!=null){vehicle.riders.remove(this);vehicle=null;}} public void ejectPassengers(){for(Entity e:List.copyOf(riders))e.stopRiding();} public void discard(){stopRiding();ejectPassengers();removed=true;} public void setNoGravity(boolean v){} public void setSilent(boolean v){} }''')
add('net.minecraft.world.entity.UpdateInterval','public interface UpdateInterval {boolean test(int tick);}')
add('net.minecraft.server.level.ServerEntity','public class ServerEntity {}')
add('net.minecraft.world.entity.LivingEntity','public class LivingEntity extends Entity {}')
add('net.minecraft.world.entity.vehicle.boat.AbstractBoat','public abstract class AbstractBoat extends net.minecraft.world.entity.Entity {public void setInput(boolean left,boolean right,boolean up,boolean down){} }')
add('net.minecraft.world.entity.player.Input','public record Input(boolean forward,boolean backward,boolean left,boolean right,boolean jump,boolean shift,boolean sprint) {}')
add('net.minecraft.server.network.ServerCommonPacketListenerImpl','public class ServerCommonPacketListenerImpl {public int latency(){return 0;}}')
add('net.minecraft.server.network.ServerGamePacketListenerImpl','public class ServerGamePacketListenerImpl extends ServerCommonPacketListenerImpl {}')
add('net.minecraft.server.level.ServerPlayer','public class ServerPlayer extends net.minecraft.world.entity.player.Player {public net.minecraft.server.network.ServerGamePacketListenerImpl connection; public net.minecraft.world.entity.player.Input getLastClientInput(){return null;} }')
add('net.minecraft.world.entity.player.Player','public class Player extends net.minecraft.world.entity.LivingEntity {}')
add('net.minecraft.world.level.Level','public class Level {}')
add('net.minecraft.server.level.ServerLevel','import net.minecraft.world.entity.Entity; import java.util.*; public class ServerLevel extends net.minecraft.world.level.Level {public List<Entity> spawned=new ArrayList<>(); public int limit=99; public boolean addFreshEntity(Entity e){if(spawned.size()>=limit)return false;spawned.add(e);return true;}}')
add('net.minecraft.world.entity.decoration.ArmorStand','public class ArmorStand extends net.minecraft.world.entity.LivingEntity {public ArmorStand(net.minecraft.world.level.Level l,double x,double y,double z){world=l;} private void setSmall(boolean v){} private void setMarker(boolean v){} public void setInvisible(boolean v){} }')
add('net.minecraft.world.entity.vehicle.boat.Boat','public class Boat extends AbstractBoat {}')
add('net.minecraft.world.entity.EntitySpawnReason','public enum EntitySpawnReason {COMMAND}')
add('net.minecraft.world.entity.EntityType','public class EntityType<T extends Entity> {public T create(net.minecraft.world.level.Level l,EntitySpawnReason r){return null;}}')
add('net.minecraft.world.entity.EntityTypes','public class EntityTypes {public static final EntityType<net.minecraft.world.entity.vehicle.boat.Boat> OAK_BOAT=new EntityType<>();}')
add('net.minecraft.world.InteractionHand','public enum InteractionHand {MAIN_HAND, OFF_HAND}')
add('net.minecraft.world.InteractionResult','public interface InteractionResult {record Success() implements InteractionResult{} record Fail() implements InteractionResult{} Success SUCCESS=new Success(); Fail FAIL=new Fail();}')
add('net.minecraft.world.phys.Vec2','public class Vec2 {public final float y=0;}')
add('net.fabricmc.api.ModInitializer','public interface ModInitializer {void onInitialize();}')
add('net.fabricmc.loader.api.FabricLoader','public interface FabricLoader {static FabricLoader getInstance(){return null;} java.nio.file.Path getConfigDir();}')
add('net.fabricmc.fabric.api.event.Event','public abstract class Event<T> {public abstract void register(T t);}')
add('net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback','import net.fabricmc.fabric.api.event.Event; import net.minecraft.commands.*; import com.mojang.brigadier.CommandDispatcher; public interface CommandRegistrationCallback {Event<CommandRegistrationCallback> EVENT=null; void register(CommandDispatcher<CommandSourceStack> dispatcher,CommandBuildContext context,Commands.CommandSelection selection);}')
add('com.mojang.brigadier.Command','public interface Command<S>{int run(com.mojang.brigadier.context.CommandContext<S> c);}')
add('com.mojang.brigadier.context.CommandContext','public class CommandContext<S>{public S getSource(){return null;}}')
add('com.mojang.brigadier.builder.ArgumentBuilder','public abstract class ArgumentBuilder<S,T extends ArgumentBuilder<S,T>> {public T requires(java.util.function.Predicate<S> p){return null;} public T then(ArgumentBuilder<S,?> b){return null;} public T executes(com.mojang.brigadier.Command<S> c){return null;}}')
add('com.mojang.brigadier.builder.LiteralArgumentBuilder','public class LiteralArgumentBuilder<S> extends ArgumentBuilder<S,LiteralArgumentBuilder<S>> {}')
add('com.mojang.brigadier.tree.LiteralCommandNode','public class LiteralCommandNode<S> {}')
add('com.mojang.brigadier.CommandDispatcher','public class CommandDispatcher<S>{public com.mojang.brigadier.tree.LiteralCommandNode<S> register(com.mojang.brigadier.builder.LiteralArgumentBuilder<S> b){return null;}}')
add('net.minecraft.server.permissions.PermissionCheck','public interface PermissionCheck {}')
add('net.minecraft.server.permissions.PermissionSetSupplier','public interface PermissionSetSupplier {}')
add('net.minecraft.server.permissions.PermissionProviderCheck','public class PermissionProviderCheck<T extends PermissionSetSupplier> implements java.util.function.Predicate<T>{public boolean test(T t){return true;}}')
add('net.minecraft.commands.CommandBuildContext','public interface CommandBuildContext {}')
add('net.minecraft.commands.Commands','import net.minecraft.server.permissions.*; public class Commands {public enum CommandSelection {ALL} public static final PermissionCheck LEVEL_GAMEMASTERS=null; public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> hasPermission(PermissionCheck p){return null;} public static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> literal(String s){return null;}}')
add('net.minecraft.commands.CommandSourceStack','import net.minecraft.world.entity.Entity; import net.minecraft.server.level.ServerLevel; import net.minecraft.world.phys.*; import net.minecraft.network.chat.Component; public class CommandSourceStack implements net.minecraft.server.permissions.PermissionSetSupplier {public Entity getEntity(){return null;} public ServerLevel getLevel(){return null;} public Vec3 getPosition(){return null;} public Vec2 getRotation(){return null;} public void sendFailure(Component c){} public void sendSuccess(java.util.function.Supplier<Component> s,boolean b){}}')
add('net.minecraft.network.chat.Component','public interface Component {static MutableComponent literal(String s){return null;}}')
add('net.minecraft.network.chat.MutableComponent','public class MutableComponent implements Component {}')
subprocess.run(['javac','--release','21','-d',str(stubclasses),*map(str,stubs.rglob('*.java'))],check=True)
subprocess.run(['javac','--release','21','-proc:none','-cp',str(stubclasses),'-d',str(classes),*map(str,(root/'src/main/java').rglob('*.java'))],check=True)
jar=out/'IceBoatPhysics-0.1.0.jar'
subprocess.run(['jar','--create','--file',str(jar),'-C',str(classes),'.','-C',str(root/'src/main/resources'),'.'],check=True)
print(jar)
