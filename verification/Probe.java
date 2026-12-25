package test.ebe;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.core.registries.Registries;
import foundationgames.enhancedblockentities.*;
import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.config.gui.screen.EBEConfigScreen;

public class Probe implements ClientModInitializer {
    int ticks, wait;
    TitleScreen title;
    boolean started, done;
    java.util.concurrent.CompletableFuture<Void> reload;

    Object gui(Minecraft mc) throws Exception {
        try {return mc.gui.getClass().getMethod("screen").invoke(mc.gui);}
        catch(NoSuchMethodException e){return mc.getClass().getField("screen").get(mc);}
    }
    boolean ready(Minecraft mc) throws Exception {
        try {return mc.gui.getClass().getMethod("overlay").invoke(mc.gui)==null;}
        catch(NoSuchMethodException e){return mc.getClass().getMethod("getOverlay").invoke(mc)==null;}
    }
    void open(Minecraft mc, Screen screen) throws Exception {
        try {mc.gui.getClass().getMethod("setScreen", Screen.class).invoke(mc.gui,screen);}
        catch(NoSuchMethodException e){mc.getClass().getMethod("setScreen",Screen.class).invoke(mc,screen);}
    }
    void checkModels() {
        for (Block block:new Block[]{Blocks.CHEST,Blocks.ENDER_CHEST,Blocks.OAK_SIGN,Blocks.BELL,Blocks.SHULKER_BOX,Blocks.DECORATED_POT}) {
            if (!EnhancedBlockEntityRegistry.BLOCKS.contains(block) || block.defaultBlockState().getRenderShape()!=RenderShape.MODEL)
                throw new AssertionError(block);
        }
        if (ModelIdentifiers.getBakedModel(ModelIdentifiers.CHEST_CENTER_LID)==null)
            throw new AssertionError("chest lid missing");
        System.out.println("PROBE models "+EnhancedBlockEntityRegistry.BLOCKS.size());
    }
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc->{
            if(done)return;
            try {
                if(++wait>1800)throw new AssertionError("timeout "+gui(mc));
                if(!ready(mc))return;
                if(title==null && gui(mc) instanceof TitleScreen t){
                    title=t;
                    checkModels();
                    open(mc,new EBEConfigScreen(title));
                    return;
                }
                if(!started && gui(mc) instanceof EBEConfigScreen screen && ++ticks>10){
                    if(screen.children().isEmpty())throw new AssertionError("settings");
                    open(mc,title);
                    started=true;ticks=0;
                    var settings=new LevelSettings("ProbeWorld",GameType.CREATIVE,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT);
                    mc.createWorldOpenFlows().createFreshLevel("ProbeWorld",settings,new WorldOptions(123L,false,false),
                        r->r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),title);
                    return;
                }
                if(mc.player==null || mc.getSingleplayerServer()==null)return;
                if(++ticks==25){
                    mc.getConnection().sendCommand("tp @s ~ ~ ~ 0 20");
                    String[] names={"chest","ender_chest","oak_sign","bell","trapped_chest","shulker_box","decorated_pot"};
                    for(int i=0;i<names.length;i++)mc.getConnection().sendCommand("setblock ~"+(i-3)+" ~ ~4 "+names[i]);
                }
                if(ticks==100)reload=mc.reloadResourcePacks();
                if(ticks>180 && reload.isDone()){
                    reload.join();checkModels();
                    var pos=mc.player.blockPosition();
                    for(int i=-3;i<=3;i++)if(mc.level.getBlockEntity(pos.offset(i,0,4))==null)throw new AssertionError("missing "+i+" "+pos);
                    done=true;System.out.println("PROBE DONE");mc.stop();
                }
            }catch(Throwable e){done=true;e.printStackTrace();System.out.println("PROBE FAIL "+e);mc.stop();}
        });
    }
}
