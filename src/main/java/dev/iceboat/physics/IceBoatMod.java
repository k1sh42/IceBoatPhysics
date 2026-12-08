package dev.iceboat.physics;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
public final class IceBoatMod implements ModInitializer {
    private static volatile boolean front=false;
    private static final System.Logger LOG=System.getLogger("IceBoatPhysics");
    public static boolean frontSeat(){return front;}
    private static boolean readConfig(){
        Path p=FabricLoader.getInstance().getConfigDir().resolve("iceboatphysics.properties");
        try {
            Files.createDirectories(p.getParent());
            if(!Files.exists(p)) Files.writeString(p,"# center or front; applies to newly created seats\nseat=center\n",StandardOpenOption.CREATE_NEW);
            Properties props=new Properties(); try(var reader=Files.newBufferedReader(p)){props.load(reader);}
            String v=props.getProperty("seat","center").trim();
            if(!v.equals("center")&&!v.equals("front")) throw new IOException("seat must be center or front");
            front=v.equals("front"); return true;
        } catch(IOException | RuntimeException ex){LOG.log(System.Logger.Level.WARNING,"Configuration not changed",ex);return false;}
    }
    @Override public void onInitialize(){
        readConfig();
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection)->dispatcher.register(
            Commands.literal("iceboat").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("enable").executes(c->toggle(c.getSource(),true)))
            .then(Commands.literal("disable").executes(c->toggle(c.getSource(),false)))
            .then(Commands.literal("summon").executes(c->summon(c.getSource())))
            .then(Commands.literal("reload").executes(c->{boolean ok=readConfig(); if(ok) c.getSource().sendSuccess(()->Component.literal("IceBoatPhysics: configuration reloaded (seat="+(front?"front":"center")+")"),false);else c.getSource().sendFailure(Component.literal("IceBoatPhysics: invalid configuration; previous settings retained"));return ok?1:0;}))
        ));
        LOG.log(System.Logger.Level.INFO,"IceBoatPhysics 0.1.0 loaded; native physics retained; seat="+(front?"front":"center"));
    }
    private static int toggle(CommandSourceStack src,boolean on){
        if(!(src.getEntity() instanceof ServerPlayer p)){src.sendFailure(Component.literal("Execute as a player; use /tag for groups."));return 0;}
        if(on){p.addTag("iceboat"); if(!p.entityTags().contains("iceboat")){src.sendFailure(Component.literal("Unable to enable iceboat tag"));return 0;}}
        else {p.removeTag("iceboat"); Entity v=p.getVehicle(); if(SeatManager.managedSeat(v)||NativeBoat.tagged(v)||NativeBoat.anchor(v)) p.stopRiding();}
        src.sendSuccess(()->Component.literal("IceBoatPhysics: "+(on?"enabled":"disabled")),false);return 1;
    }
    private static int summon(CommandSourceStack src){
        var boat=EntityTypes.OAK_BOAT.create(src.getLevel(),EntitySpawnReason.COMMAND);
        if(boat==null){src.sendFailure(Component.literal("Unable to create boat"));return 0;}
        boat.setPos(src.getPosition()); boat.setYRot(src.getRotation().y);
        if(!boat.addTag(NativeBoat.BOAT)||!boat.addTag(SeatManager.MANAGED)||!src.getLevel().addFreshEntity(boat)){
            boat.discard();src.sendFailure(Component.literal("Unable to summon boat"));return 0;
        }
        src.sendSuccess(()->Component.literal("IceBoatPhysics: racing boat summoned"),false);return 1;
    }
}
