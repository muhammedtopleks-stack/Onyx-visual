package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_304;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

/** Client-only visual options. Original game settings are restored when a module is disabled. */
public final class MuhaModules {
    private static final Properties SETTINGS=new Properties();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("muha-client.properties");
    private static boolean aspectRatio,blockOverlay,chinaHat,chunkAnimator,customHand,customWorld,fullbright,hitColor,jumpCircles,animations,killEffect,timeChanger,trails,worldParticles,weather,floatingLyrics,zoom,noViewBobbing,autoSprint,autoSneak,hideHud,disableAutoJump,hudFps,hudCoordinates,hudPing,betterNear,hudArmor,hudClock,hudHotkeys,targetHud,hudPotions,hudCrosshair,hudInventory,hudMusic,hudWatermark;
    private static Boolean previousHideGui,previousAutoJump,previousViewBobbing;
    private static String accentName="purple";
    private static int fullbrightLevel=100;
    private static int previousFov=-1;
    private static boolean sprintKeyForced,sneakKeyForced;
    private static final Map<String,Integer> BINDS=new HashMap<>();
    private static final Map<String,Boolean> KEY_STATES=new HashMap<>();
    private static final String[] IDS={"aspect_ratio","block_overlay","china_hat","chunk_animator","custom_hand","custom_world","fullbright","hit_color","jump_circles","animations","kill_effect","time_changer","trails","world_particles","weather","floating_lyrics","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_coordinates","hud_ping","better_near","hud_armor","hud_clock","hud_hotkeys","target_hud","hud_potions","hud_crosshair","hud_inventory","hud_music","hud_watermark"};
    private MuhaModules(){}
    public static void load(){
        SETTINGS.clear();BINDS.clear();KEY_STATES.clear();
        if(Files.exists(FILE))try(var in=Files.newInputStream(FILE)){SETTINGS.load(in);}catch(IOException ignored){}
        aspectRatio=Boolean.parseBoolean(SETTINGS.getProperty("aspect_ratio","false"));blockOverlay=Boolean.parseBoolean(SETTINGS.getProperty("block_overlay","false"));chinaHat=Boolean.parseBoolean(SETTINGS.getProperty("china_hat","false"));chunkAnimator=Boolean.parseBoolean(SETTINGS.getProperty("chunk_animator","false"));customHand=Boolean.parseBoolean(SETTINGS.getProperty("custom_hand","false"));customWorld=Boolean.parseBoolean(SETTINGS.getProperty("custom_world","false"));hitColor=Boolean.parseBoolean(SETTINGS.getProperty("hit_color","false"));jumpCircles=Boolean.parseBoolean(SETTINGS.getProperty("jump_circles","false"));animations=Boolean.parseBoolean(SETTINGS.getProperty("animations","false"));killEffect=Boolean.parseBoolean(SETTINGS.getProperty("kill_effect","false"));timeChanger=Boolean.parseBoolean(SETTINGS.getProperty("time_changer","false"));trails=Boolean.parseBoolean(SETTINGS.getProperty("trails","false"));worldParticles=Boolean.parseBoolean(SETTINGS.getProperty("world_particles","false"));weather=Boolean.parseBoolean(SETTINGS.getProperty("weather","false"));floatingLyrics=Boolean.parseBoolean(SETTINGS.getProperty("floating_lyrics","false"));fullbright=Boolean.parseBoolean(SETTINGS.getProperty("fullbright","false"));try{fullbrightLevel=Math.max(1,Math.min(100,Integer.parseInt(SETTINGS.getProperty("fullbright_level","100"))));}catch(NumberFormatException ignored){fullbrightLevel=100;}zoom=Boolean.parseBoolean(SETTINGS.getProperty("zoom","false"));
        noViewBobbing=Boolean.parseBoolean(SETTINGS.getProperty("no_view_bobbing","false"));autoSprint=Boolean.parseBoolean(SETTINGS.getProperty("auto_sprint","false"));
        autoSneak=Boolean.parseBoolean(SETTINGS.getProperty("auto_sneak","false"));hideHud=Boolean.parseBoolean(SETTINGS.getProperty("hide_hud","false"));
        disableAutoJump=Boolean.parseBoolean(SETTINGS.getProperty("disable_auto_jump","false"));hudFps=Boolean.parseBoolean(SETTINGS.getProperty("hud_fps","false"));
        hudCoordinates=Boolean.parseBoolean(SETTINGS.getProperty("hud_coordinates","false"));hudPing=Boolean.parseBoolean(SETTINGS.getProperty("hud_ping","false"));
        betterNear=Boolean.parseBoolean(SETTINGS.getProperty("better_near","false"));hudArmor=Boolean.parseBoolean(SETTINGS.getProperty("hud_armor","false"));
        hudClock=Boolean.parseBoolean(SETTINGS.getProperty("hud_clock","false"));hudHotkeys=Boolean.parseBoolean(SETTINGS.getProperty("hud_hotkeys","false"));targetHud=Boolean.parseBoolean(SETTINGS.getProperty("target_hud","true"));
        hudPotions=Boolean.parseBoolean(SETTINGS.getProperty("hud_potions","false"));
        hudCrosshair=Boolean.parseBoolean(SETTINGS.getProperty("hud_crosshair","false"));
        hudInventory=Boolean.parseBoolean(SETTINGS.getProperty("hud_inventory","false"));
        hudMusic=Boolean.parseBoolean(SETTINGS.getProperty("hud_music","false"));
        hudWatermark=Boolean.parseBoolean(SETTINGS.getProperty("hud_watermark","false"));
        accentName=SETTINGS.getProperty("accent_color","purple");if(!java.util.Set.of("purple","blue","cyan","pink","red","green").contains(accentName))accentName="purple";
        java.util.Set<Integer> used=new java.util.HashSet<>();
        for(String id:IDS){int key=-1;try{key=Integer.parseInt(SETTINGS.getProperty("bind."+id,"-1"));}catch(NumberFormatException ignored){}
            if(key<GLFW.GLFW_KEY_SPACE||key>GLFW.GLFW_KEY_LAST||key==GLFW.GLFW_KEY_RIGHT_SHIFT||!used.add(key))key=-1;
            BINDS.put(id,key);SETTINGS.setProperty("bind."+id,Integer.toString(key));}
        apply(class_310.method_1551());
    }
    public static void tick(class_310 c){
        if(c==null||c.field_1690==null)return;long window=c.method_22683().method_4490();
        for(String id:IDS){int key=bind(id);if(key<0)continue;boolean down=GLFW.glfwGetKey(window,key)==GLFW.GLFW_PRESS,was=KEY_STATES.getOrDefault(id,false);KEY_STATES.put(id,down);if(down&&!was&&c.field_1755==null)toggle(id);}
        if(zoom){if(previousFov<0)previousFov=c.field_1690.method_41808().method_41753();c.field_1690.method_41808().method_41748(30);}else if(previousFov>=0){c.field_1690.method_41808().method_41748(previousFov);previousFov=-1;}
        boolean drive=c.field_1724!=null&&c.field_1755==null;
        if(autoSprint&&drive){c.field_1690.field_1867.method_23481(true);sprintKeyForced=true;}else if(sprintKeyForced){class_304.method_1424();sprintKeyForced=false;}
        if(autoSneak&&drive){c.field_1690.field_1832.method_23481(true);sneakKeyForced=true;}else if(sneakKeyForced){class_304.method_1424();sneakKeyForced=false;}
        if(hideHud){if(previousHideGui==null)previousHideGui=c.field_1690.field_1842;c.field_1690.field_1842=true;}else if(previousHideGui!=null){c.field_1690.field_1842=previousHideGui;previousHideGui=null;}
        if(disableAutoJump){if(previousAutoJump==null)previousAutoJump=c.field_1690.method_42423().method_41753();c.field_1690.method_42423().method_41748(false);}else if(previousAutoJump!=null){c.field_1690.method_42423().method_41748(previousAutoJump);previousAutoJump=null;}
        if(noViewBobbing){if(previousViewBobbing==null)previousViewBobbing=c.field_1690.method_42448().method_41753();c.field_1690.method_42448().method_41748(false);}else if(previousViewBobbing!=null){c.field_1690.method_42448().method_41748(previousViewBobbing);previousViewBobbing=null;}
    }
    public static void restoreTemporarySettings(class_310 c){
        if(c==null||c.field_1690==null)return;
        if(previousFov>=0){c.field_1690.method_41808().method_41748(previousFov);previousFov=-1;}
        if(previousHideGui!=null){c.field_1690.field_1842=previousHideGui;previousHideGui=null;}
        if(previousAutoJump!=null){c.field_1690.method_42423().method_41748(previousAutoJump);previousAutoJump=null;}
        if(previousViewBobbing!=null){c.field_1690.method_42448().method_41748(previousViewBobbing);previousViewBobbing=null;}
        if(sprintKeyForced||sneakKeyForced){class_304.method_1424();sprintKeyForced=false;sneakKeyForced=false;}
    }
    private static void apply(class_310 c){tick(c);}
    public static boolean aspectRatioActive(){return aspectRatio;} public static boolean blockOverlayActive(){return blockOverlay;} public static boolean customHandActive(){return customHand;} public static boolean customWorldActive(){return customWorld;} public static boolean hitColorActive(){return hitColor;} public static boolean jumpCirclesActive(){return jumpCircles;} public static boolean chinaHatActive(){return chinaHat;} public static boolean chunkAnimatorActive(){return chunkAnimator;} public static boolean fullbrightActive(){return fullbright;} public static boolean animationsActive(){return animations;} public static boolean killEffectActive(){return killEffect;} public static boolean timeChangerActive(){return timeChanger;} public static boolean trailsActive(){return trails;} public static boolean worldParticlesActive(){return worldParticles;}
    public static int fullbrightLevel(){return fullbrightLevel;}
    public static void setFullbrightLevel(int level){fullbrightLevel=Math.max(1,Math.min(100,level));SETTINGS.setProperty("fullbright_level",Integer.toString(fullbrightLevel));save();}
    public static boolean enabled(String id){return switch(id){
        case "aspect_ratio"->aspectRatio;case "block_overlay"->blockOverlay;case "china_hat"->chinaHat;case "chunk_animator"->chunkAnimator;case "custom_hand"->customHand;case "custom_world"->customWorld;case "fullbright"->fullbright;case "hit_color"->hitColor;case "jump_circles"->jumpCircles;case "animations"->animations;case "kill_effect"->killEffect;case "time_changer"->timeChanger;case "trails"->trails;case "world_particles"->worldParticles;case "weather"->weather;case "floating_lyrics"->floatingLyrics;case "zoom"->zoom;case "no_view_bobbing"->noViewBobbing;case "auto_sprint"->autoSprint;case "auto_sneak"->autoSneak;case "hide_hud"->hideHud;case "disable_auto_jump"->disableAutoJump;case "hud_fps"->hudFps;case "hud_coordinates"->hudCoordinates;case "hud_ping"->hudPing;case "better_near"->betterNear;case "hud_armor"->hudArmor;case "hud_clock"->hudClock;case "hud_hotkeys"->hudHotkeys;case "target_hud"->targetHud;case "hud_potions"->hudPotions;case "hud_crosshair"->hudCrosshair;case "hud_inventory"->hudInventory;case "hud_music"->hudMusic;case "hud_watermark"->hudWatermark;default->false;};}
    public static boolean toggle(String id){
        switch(id){case "aspect_ratio"->aspectRatio=!aspectRatio;case "block_overlay"->blockOverlay=!blockOverlay;case "china_hat"->chinaHat=!chinaHat;case "chunk_animator"->chunkAnimator=!chunkAnimator;case "custom_hand"->customHand=!customHand;case "custom_world"->customWorld=!customWorld;case "fullbright"->fullbright=!fullbright;case "hit_color"->hitColor=!hitColor;case "jump_circles"->jumpCircles=!jumpCircles;case "animations"->animations=!animations;case "kill_effect"->killEffect=!killEffect;case "time_changer"->timeChanger=!timeChanger;case "trails"->trails=!trails;case "world_particles"->worldParticles=!worldParticles;case "weather"->weather=!weather;case "floating_lyrics"->floatingLyrics=!floatingLyrics;case "zoom"->zoom=!zoom;case "no_view_bobbing"->noViewBobbing=!noViewBobbing;case "auto_sprint"->autoSprint=!autoSprint;case "auto_sneak"->autoSneak=!autoSneak;case "hide_hud"->hideHud=!hideHud;case "disable_auto_jump"->disableAutoJump=!disableAutoJump;case "hud_fps"->hudFps=!hudFps;case "hud_coordinates"->hudCoordinates=!hudCoordinates;case "hud_ping"->hudPing=!hudPing;case "better_near"->betterNear=!betterNear;case "hud_armor"->hudArmor=!hudArmor;case "hud_clock"->hudClock=!hudClock;case "hud_hotkeys"->hudHotkeys=!hudHotkeys;case "target_hud"->targetHud=!targetHud;case "hud_potions"->hudPotions=!hudPotions;case "hud_crosshair"->hudCrosshair=!hudCrosshair;case "hud_inventory"->hudInventory=!hudInventory;case "hud_music"->hudMusic=!hudMusic;case "hud_watermark"->hudWatermark=!hudWatermark;default->{return false;}}
        SETTINGS.setProperty(id,Boolean.toString(enabled(id)));save();tick(class_310.method_1551());return true;
    }
    public static int bind(String id){return BINDS.getOrDefault(id,-1);}
    public static String bindName(String id){int key=bind(id);if(key<0)return "НЕТ";String name=GLFW.glfwGetKeyName(key,0);if(key==GLFW.GLFW_KEY_SPACE)return "ПРОБЕЛ";if(key==GLFW.GLFW_KEY_LEFT_SHIFT)return "ЛЕВ. SHIFT";if(key==GLFW.GLFW_KEY_RIGHT_SHIFT)return "ПРАВ. SHIFT";if(key==GLFW.GLFW_KEY_LEFT_CONTROL)return "ЛЕВ. CTRL";if(key==GLFW.GLFW_KEY_RIGHT_CONTROL)return "ПРАВ. CTRL";return name==null?"КЛАВИША "+key:name.toUpperCase(java.util.Locale.ROOT);}
    public static boolean setBind(String id,int key){
        if(!java.util.Set.of(IDS).contains(id))return false;if(key!=-1&&(key<GLFW.GLFW_KEY_SPACE||key>GLFW.GLFW_KEY_LAST))return false;if(key==GLFW.GLFW_KEY_RIGHT_SHIFT)return false;
        if(key>=0)for(var e:BINDS.entrySet())if(!e.getKey().equals(id)&&e.getValue()==key){e.setValue(-1);SETTINGS.setProperty("bind."+e.getKey(),"-1");KEY_STATES.remove(e.getKey());}
        BINDS.put(id,key);SETTINGS.setProperty("bind."+id,Integer.toString(key));KEY_STATES.remove(id);save();return true;
    }
    public static String accentName(){return accentName;}
    public static int accentColor(){return switch(accentName){case "blue"->0xFF579BFF;case "cyan"->0xFF43D6D0;case "pink"->0xFFFF70B7;case "red"->0xFFFF6868;case "green"->0xFF71D69A;default->0xFF9B5CFF;};}
    public static void setAccent(String color){if(!java.util.Set.of("purple","blue","cyan","pink","red","green").contains(color))return;accentName=color;SETTINGS.setProperty("accent_color",color);save();}
    public static void saveNow(){save();}
    private static void save(){Path temp=FILE.resolveSibling(FILE.getFileName()+".tmp");try{Files.createDirectories(FILE.getParent());try(var out=Files.newOutputStream(temp)){SETTINGS.store(out,"Muha Client settings");}try{Files.move(temp,FILE,java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException ex){Files.move(temp,FILE,java.nio.file.StandardCopyOption.REPLACE_EXISTING);}}catch(IOException ignored){try{Files.deleteIfExists(temp);}catch(IOException ignoredAgain){}}}
}
