package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_408;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.DoubleBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import org.lwjgl.BufferUtils;

/** Independent, persistent positions and drag editing for every Muha HUD widget. */
public final class MuhaHudLayout {
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("muha-hud-layout.properties");
    private static final Properties DATA=new Properties();
    private static final Map<String,Point> POINTS=new LinkedHashMap<>();
    private static final Map<String,Size> SIZES=new LinkedHashMap<>();
    private static boolean editMode,wasF8,wasLeft;private static String dragging;private static double dragX,dragY;
    private record Point(int x,int y){} private record Size(int w,int h){}
    private MuhaHudLayout(){}
    public static void load(){DATA.clear();POINTS.clear();SIZES.clear();dragging=null;editMode=false;wasF8=false;wasLeft=false;if(Files.exists(FILE))try(var in=Files.newInputStream(FILE)){DATA.load(in);}catch(IOException ignored){DATA.clear();}
        putDefault("fps",8,8);putDefault("ping",8,22);putDefault("coordinates",8,36);putDefault("clock",8,50);putDefault("armor",8,64);putDefault("hotkeys",8,90);putDefault("near",8,170);putDefault("waypoint",8,196);putDefault("potions",8,220);putDefault("direction",8,320);putDefault("biome",8,334);putDefault("durability_alert",8,348);putDefault("totems",8,400);putDefault("health",8,414);putDefault("speed",8,428);putDefault("mainhand",8,442);putDefault("offhand",8,456);putDefault("food",8,470);}
    private static void putDefault(String id,int x,int y){POINTS.put(id,new Point(parse(id+".x",x),parse(id+".y",y)));}
    private static int parse(String k,int d){try{return clamp(Integer.parseInt(DATA.getProperty(k,Integer.toString(d))),0,100000);}catch(NumberFormatException e){return d;}}
    public static int x(String id){return POINTS.getOrDefault(id,new Point(8,8)).x();}public static int y(String id){return POINTS.getOrDefault(id,new Point(8,8)).y();}public static boolean editing(){return editMode;}
    public static void beginFrame(){SIZES.clear();}public static void bounds(String id,int w,int h){SIZES.put(id,new Size(Math.max(1,w),Math.max(1,h)));}
    public static void tick(class_310 c){
        if(c==null||c.field_1724==null){if(dragging!=null||editMode)save();dragging=null;wasLeft=false;wasF8=false;editMode=false;return;}
        if(c.field_1755!=null&&!(c.field_1755 instanceof class_408)){if(dragging!=null)save();dragging=null;wasLeft=false;return;}
        long window=c.method_22683().method_4490();
        if(GLFW.glfwGetWindowAttrib(window,GLFW.GLFW_FOCUSED)==GLFW.GLFW_FALSE){if(dragging!=null)save();dragging=null;wasLeft=false;wasF8=false;return;}
        boolean f8=GLFW.glfwGetKey(window,GLFW.GLFW_KEY_F8)==GLFW.GLFW_PRESS;if(f8&&!wasF8){if(editMode)save();editMode=!editMode;dragging=null;wasLeft=false;if(editMode&&c.field_1755==null)c.method_1507(new class_408("",false));}wasF8=f8;
        // Editing requires an unlocked cursor. F8 now opens chat automatically as a transparent mouse surface.
        // Closing chat ends edit mode so the game never gets stuck in a hidden-cursor editor state.
        if(editMode&&c.field_1755==null){editMode=false;save();dragging=null;wasLeft=false;}
        if(editMode&&c.field_1755!=null&&!(c.field_1755 instanceof class_408)){editMode=false;save();dragging=null;wasLeft=false;}
        if(!editMode){wasLeft=GLFW.glfwGetMouseButton(window,GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS;return;}
        DoubleBuffer mxBuf=BufferUtils.createDoubleBuffer(1),myBuf=BufferUtils.createDoubleBuffer(1);GLFW.glfwGetCursorPos(window,mxBuf,myBuf);
        IntBuffer ww=BufferUtils.createIntBuffer(1),wh=BufferUtils.createIntBuffer(1);GLFW.glfwGetWindowSize(window,ww,wh);
        int sw=c.method_22683().method_4486(),sh=c.method_22683().method_4502();boolean moved=false;
        for(var e:new java.util.ArrayList<>(POINTS.entrySet())){Size s=SIZES.get(e.getKey());if(s==null)continue;Point p=e.getValue();int nx=clamp(p.x(),0,Math.max(0,sw-s.w())),ny=clamp(p.y(),0,Math.max(0,sh-s.h()));if(nx!=p.x()||ny!=p.y()){POINTS.put(e.getKey(),new Point(nx,ny));moved=true;}}
        if(moved)save();double sx=ww.get(0)<=0?1:(double)sw/ww.get(0),sy=wh.get(0)<=0?1:(double)sh/wh.get(0);double mx=mxBuf.get(0)*sx,my=myBuf.get(0)*sy;
        boolean left=GLFW.glfwGetMouseButton(window,GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS;
        if(left&&!wasLeft){String[] ids={"potions","durability_alert","totems","health","speed","mainhand","offhand","food","biome","direction","waypoint","near","hotkeys","armor","clock","coordinates","ping","fps"};for(String id:ids){Point p=POINTS.get(id);Size s=SIZES.get(id);if(p!=null&&s!=null&&mx>=p.x()&&mx<=p.x()+s.w()&&my>=p.y()&&my<=p.y()+s.h()){dragging=id;dragX=mx-p.x();dragY=my-p.y();break;}}}
        if(dragging!=null){Size s=SIZES.get(dragging);if(s==null)dragging=null;else if(left){int maxX=Math.max(0,c.method_22683().method_4486()-s.w()),maxY=Math.max(0,c.method_22683().method_4502()-s.h());POINTS.put(dragging,new Point(clamp((int)Math.round(mx-dragX),0,maxX),clamp((int)Math.round(my-dragY),0,maxY)));}}
        if(!left&&wasLeft&&dragging!=null){save();dragging=null;}wasLeft=left;
    }
    private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
    public static void saveNow(){save();}
    private static void save(){for(var e:POINTS.entrySet()){DATA.setProperty(e.getKey()+".x",Integer.toString(e.getValue().x()));DATA.setProperty(e.getKey()+".y",Integer.toString(e.getValue().y()));}
        Path temp=FILE.resolveSibling(FILE.getFileName()+".tmp");try{Files.createDirectories(FILE.getParent());try(var out=Files.newOutputStream(temp)){DATA.store(out,"Muha Client HUD positions");}try{Files.move(temp,FILE,java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException ex){Files.move(temp,FILE,java.nio.file.StandardCopyOption.REPLACE_EXISTING);}}catch(IOException ignored){try{Files.deleteIfExists(temp);}catch(IOException ignoredAgain){}}}
}