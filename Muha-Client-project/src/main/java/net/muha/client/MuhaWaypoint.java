package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** Persistent list of personal coordinate markers. */
public final class MuhaWaypoint {
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("muha-waypoint.properties");
    private static final List<Marker> MARKERS=new ArrayList<>();
    private static int selected;
    private static String status="Метки не созданы";
    private static boolean visible=true;
    private record Marker(String name,double x,double y,double z){}
    public record MarkerView(String name,double x,double y,double z){}
    public static List<MarkerView> allMarkers(){
        List<MarkerView> copy=new ArrayList<>();
        for(Marker m:MARKERS)copy.add(new MarkerView(m.name(),m.x(),m.y(),m.z()));
        return List.copyOf(copy);
    }
    private MuhaWaypoint(){}
    static Path file(){return FILE;}

    public static void load(){
        MARKERS.clear();selected=0;status="Метки не созданы";
        if(!Files.isRegularFile(FILE))return;
        Properties p=new Properties();
        try(var in=Files.newInputStream(FILE)){
            p.load(in);int count=Math.max(0,Math.min(100,Integer.parseInt(p.getProperty("count","0"))));
            for(int i=0;i<count;i++){
                double x=Double.parseDouble(p.getProperty("marker."+i+".x"));
                double y=Double.parseDouble(p.getProperty("marker."+i+".y"));
                double z=Double.parseDouble(p.getProperty("marker."+i+".z"));
                String name=p.getProperty("marker."+i+".name","Метка "+(i+1)).trim();
                if(Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z))MARKERS.add(new Marker(name.isBlank()?"Метка "+(i+1):name,x,y,z));
            }
            status=MARKERS.isEmpty()?"Метки не созданы":"Загружено меток: "+MARKERS.size();
        }catch(IOException|NumberFormatException ex){MARKERS.clear();status="Не удалось прочитать метки";}
    }
    public static boolean createAtPlayer(){
        class_310 c=class_310.method_1551();
        if(c==null||c.field_1724==null){status="Войди в мир или на сервер";return false;}
        if(MARKERS.size()>=100){status="Достигнут лимит 100 меток";return false;}
        var p=c.field_1724.method_73189();
        int n=MARKERS.size()+1;
        MARKERS.add(new Marker("Метка "+n,Math.floor(p.field_1352),Math.floor(p.field_1351),Math.floor(p.field_1350)));
        selected=MARKERS.size()-1;
        if(!save()){MARKERS.remove(MARKERS.size()-1);selected=Math.max(0,MARKERS.size()-1);return false;}
        status="Создана метка "+n+" ("+MARKERS.size()+"/100)";return true;
    }
    public static boolean clear(){
        List<Marker> old=new ArrayList<>(MARKERS);MARKERS.clear();selected=0;
        try{Files.deleteIfExists(FILE);status="Все метки удалены";return true;}
        catch(IOException ex){MARKERS.addAll(old);status="Не удалось удалить метки";return false;}
    }
    public static boolean previous(){
        if(MARKERS.isEmpty()){status="Сначала создай метку";return false;}
        selected=(selected-1+MARKERS.size())%MARKERS.size();status="Выбрана: "+MARKERS.get(selected).name();return true;
    }
    public static boolean next(){
        if(MARKERS.isEmpty()){status="Сначала создай метку";return false;}
        selected=(selected+1)%MARKERS.size();status="Выбрана: "+MARKERS.get(selected).name();return true;
    }
    public static boolean removeSelected(){
        if(MARKERS.isEmpty()){status="Нет меток для удаления";return false;}
        Marker removed=MARKERS.remove(selected);selected=Math.max(0,Math.min(selected,MARKERS.size()-1));
        if(!save()){MARKERS.add(selected,removed);return false;}
        status="Удалена: "+removed.name();return true;
    }
    public static boolean toggleVisibility(){
        visible=!visible;status=visible?"Метки в мире показаны":"Метки в мире скрыты";return visible;
    }
    public static boolean visible(){return visible;}
    public static boolean selectNearest(){
        class_310 c=class_310.method_1551();
        if(c==null||c.field_1724==null||MARKERS.isEmpty()){status="Нет игрока или меток";return false;}
        var p=c.field_1724.method_73189();double best=Double.MAX_VALUE;int bestIndex=-1;
        for(int i=0;i<MARKERS.size();i++){Marker m=MARKERS.get(i);double dx=p.field_1352-m.x(),dy=p.field_1351-m.y(),dz=p.field_1350-m.z();double d=dx*dx+dy*dy+dz*dz;if(d<best){best=d;bestIndex=i;}}
        selected=bestIndex;status="Ближайшая: "+MARKERS.get(selected).name();return true;
    }
    public static int count(){return MARKERS.size();}
    public static boolean exists(){return !MARKERS.isEmpty();}
    public static double selectedX(){return MARKERS.isEmpty()?0.0:MARKERS.get(selected).x();}
    public static double selectedY(){return MARKERS.isEmpty()?0.0:MARKERS.get(selected).y();}
    public static double selectedZ(){return MARKERS.isEmpty()?0.0:MARKERS.get(selected).z();}
    public static String selectedName(){return MARKERS.isEmpty()?"":MARKERS.get(selected).name();}
    public static String status(){return status;}
    public static String coordinates(){
        if(MARKERS.isEmpty())return "Метки не созданы";
        Marker m=MARKERS.get(selected);
        return m.name()+"  X "+(int)m.x()+" Y "+(int)m.y()+" Z "+(int)m.z()+"  ["+(selected+1)+"/"+MARKERS.size()+"]";
    }
    public static String distanceText(){
        class_310 c=class_310.method_1551();if(c==null||c.field_1724==null||MARKERS.isEmpty())return "МЕТКА: НЕТ";
        Marker m=MARKERS.get(selected);var p=c.field_1724.method_73189();
        double dx=p.field_1352-m.x(),dy=p.field_1351-m.y(),dz=p.field_1350-m.z();
        return m.name()+": "+Math.round(Math.sqrt(dx*dx+dy*dy+dz*dz))+"м";
    }
    private static boolean save(){
        Properties p=new Properties();p.setProperty("count",Integer.toString(MARKERS.size()));
        for(int i=0;i<MARKERS.size();i++){Marker m=MARKERS.get(i);p.setProperty("marker."+i+".name",m.name());p.setProperty("marker."+i+".x",Double.toString(m.x()));p.setProperty("marker."+i+".y",Double.toString(m.y()));p.setProperty("marker."+i+".z",Double.toString(m.z()));}
        Path temp=FILE.resolveSibling(FILE.getFileName()+".tmp");
        try{
            Files.createDirectories(FILE.getParent());try(var out=Files.newOutputStream(temp)){p.store(out,"Muha Client waypoint list");}
            try{Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException ex){Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING);}
            return true;
        }catch(IOException ex){status="Ошибка сохранения меток";return false;}
        finally{try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
}