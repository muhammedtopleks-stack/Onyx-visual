package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_742;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

/** Local-only friend list. */
public final class MuhaFriends {
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("muha-friends.properties");
    private static final Map<UUID,String> FRIENDS=new LinkedHashMap<>();
    private static String status="Список друзей пуст";
    private MuhaFriends(){}
    static Path file(){return FILE;}
    public static void load(){
        FRIENDS.clear();status="Список друзей пуст";Properties data=new Properties();if(!Files.isRegularFile(FILE))return;
        try(InputStream in=Files.newInputStream(FILE)){
            data.load(in);int count=Math.max(0,Math.min(100,Integer.parseInt(data.getProperty("count","0"))));
            for(int i=0;i<count;i++){String raw=data.getProperty("friend."+i+".uuid",""),name=data.getProperty("friend."+i+".name","").trim();try{UUID id=UUID.fromString(raw);if(!name.isBlank()&&name.length()<=32)FRIENDS.put(id,name);}catch(IllegalArgumentException ignored){}}
            status=FRIENDS.isEmpty()?"Список друзей пуст":"Загружено: "+FRIENDS.size();
        }catch(IOException|NumberFormatException ex){FRIENDS.clear();status="Не удалось прочитать список друзей";}
    }
    /** Adds an online player by an exact case-insensitive username. */
    public static boolean addByName(String requested){
        String wanted=requested==null?"":requested.trim();
        if(wanted.isBlank()||wanted.length()>16){status="Введи ник (до 16 символов)";return false;}
        class_310 c=class_310.method_1551();
        if(c==null||c.field_1724==null||c.field_1687==null){status="Войди в мир или на сервер";return false;}
        class_742 player=c.field_1687.method_18456().stream()
            .filter(p->p!=c.field_1724&&p.method_5805())
            .filter(p->p.method_5477().getString().equalsIgnoreCase(wanted))
            .findFirst().orElse(null);
        if(player==null){status="Игрок не найден онлайн: "+wanted;return false;}
        UUID id=player.method_5667();
        if(FRIENDS.containsKey(id)){status=wanted+" уже в друзьях";return false;}
        if(FRIENDS.size()>=100){status="Достигнут лимит 100 друзей";return false;}
        FRIENDS.put(id,player.method_5477().getString());
        if(!save()){FRIENDS.remove(id);return false;}
        status="Добавлен: "+wanted;return true;
    }
    public static boolean addNearestPlayer(){
        class_310 c=class_310.method_1551();if(c==null||c.field_1724==null||c.field_1687==null){status="Войди в мир или на сервер";return false;}
        class_742 p=c.field_1687.method_18456().stream().filter(q->q!=c.field_1724&&q.method_5805()).min(Comparator.comparingDouble(c.field_1724::method_5739)).orElse(null);
        if(p==null){status="Рядом нет игроков";return false;}UUID id=p.method_5667();String name=p.method_5477().getString(),old=FRIENDS.get(id);
        if(old!=null){if(!old.equals(name)){FRIENDS.put(id,name);if(!save()){FRIENDS.put(id,old);return false;}status="Имя обновлено: "+name;return true;}status=name+" уже в друзьях";return false;}
        if(FRIENDS.size()>=100){status="Достигнут лимит 100 друзей";return false;}
        FRIENDS.put(id,name);if(!save()){FRIENDS.remove(id);return false;}status="Добавлен: "+name;return true;
    }
    public static boolean removeAt(int index){
        if(index<0||index>=FRIENDS.size()){status="Друг не найден";return false;}Map<UUID,String> old=new LinkedHashMap<>(FRIENDS);var it=FRIENDS.entrySet().iterator();
        for(int i=0;it.hasNext();i++){var e=it.next();if(i==index){String name=e.getValue();it.remove();if(!save()){restore(old);return false;}status="Удалён: "+name;return true;}}
        status="Друг не найден";return false;
    }
    public static void clear(){Map<UUID,String> old=new LinkedHashMap<>(FRIENDS);FRIENDS.clear();try{Files.deleteIfExists(FILE);status="Список очищен";}catch(IOException ex){restore(old);status="Не удалось очистить список";}}
    private static void restore(Map<UUID,String> old){FRIENDS.clear();FRIENDS.putAll(old);}
    public static boolean isFriend(UUID id){return FRIENDS.containsKey(id);}
    public static List<String> names(){return new ArrayList<>(FRIENDS.values());}
    public static String status(){return status;}
    private static boolean save(){
        Properties d=new Properties();d.setProperty("count",Integer.toString(FRIENDS.size()));int i=0;
        for(var e:FRIENDS.entrySet()){d.setProperty("friend."+i+".uuid",e.getKey().toString());d.setProperty("friend."+i+".name",e.getValue());i++;}
        Path temp=FILE.resolveSibling(FILE.getFileName()+".tmp");
        try{
            Files.createDirectories(FILE.getParent());try(OutputStream out=Files.newOutputStream(temp)){d.store(out,"Muha Client local friends");}
            try{Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException ex){Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING);}
            return true;
        }catch(IOException ex){status="Ошибка сохранения списка друзей";return false;}finally{try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
}
