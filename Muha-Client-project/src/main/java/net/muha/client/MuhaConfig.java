package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** A transactional local profile for settings, HUD layout, friends and waypoint. */
public final class MuhaConfig {
    private static final Path PROFILE_DIR = FabricLoader.getInstance().getConfigDir().resolve("muha-client-profiles");
    private static final Path[] LIVE = {
            FabricLoader.getInstance().getConfigDir().resolve("muha-client.properties"),
            FabricLoader.getInstance().getConfigDir().resolve("muha-hud-layout.properties"),
            MuhaFriends.file(), MuhaWaypoint.file()
    };
    private static final String[] PROFILE_NAMES = {
            "default-settings.properties", "default-hud.properties",
            "default-friends.properties", "default-waypoint.properties"
    };
    private static String status = "Профиль ещё не сохранён";
    private MuhaConfig() {}
    public static boolean saveDefault() {
        try {
            MuhaModules.saveNow(); MuhaHudLayout.saveNow(); Files.createDirectories(PROFILE_DIR);
            for (int i=0;i<LIVE.length;i++) {
                Path destination=PROFILE_DIR.resolve(PROFILE_NAMES[i]);
                if (Files.isRegularFile(LIVE[i])) copyAtomically(LIVE[i],destination);
                else Files.deleteIfExists(destination);
            }
            status="Профиль сохранён: настройки, HUD, друзья и метка"; return true;
        } catch(IOException ex) { status="Ошибка сохранения профиля"; return false; }
    }
    public static boolean loadDefault() {
        boolean any=false; for(String name:PROFILE_NAMES) any|=Files.isRegularFile(PROFILE_DIR.resolve(name));
        if(!any){status="Сначала сохраните профиль";return false;}
        Path[] backups=new Path[LIVE.length]; boolean[] existed=new boolean[LIVE.length];
        boolean started=false, keep=false;
        try {
            Files.createDirectories(PROFILE_DIR);
            for(int i=0;i<LIVE.length;i++){
                existed[i]=Files.isRegularFile(LIVE[i]); backups[i]=LIVE[i].resolveSibling(LIVE[i].getFileName()+".rollback");
                if(existed[i])Files.copy(LIVE[i],backups[i],StandardCopyOption.REPLACE_EXISTING); else Files.deleteIfExists(backups[i]);
            }
            started=true;
            for(int i=0;i<LIVE.length;i++){Path src=PROFILE_DIR.resolve(PROFILE_NAMES[i]);if(Files.isRegularFile(src))copyAtomically(src,LIVE[i]);else Files.deleteIfExists(LIVE[i]);}
            reloadAll(); status="Профиль загружен: настройки, HUD, друзья и метка"; return true;
        } catch(IOException|RuntimeException ex) {
            if(started) try {
                for(int i=0;i<LIVE.length;i++){if(existed[i])copyAtomically(backups[i],LIVE[i]);else Files.deleteIfExists(LIVE[i]);}
                reloadAll(); status="Ошибка загрузки; прежний профиль восстановлен";
            } catch(IOException|RuntimeException rollback){keep=true;status="ОШИБКА восстановления! Файлы .rollback сохранены";}
            else status="Не удалось подготовить загрузку профиля";
            return false;
        } finally { if(!keep)for(Path b:backups)if(b!=null)try{Files.deleteIfExists(b);}catch(IOException ignored){} }
    }
    private static void reloadAll(){MuhaModules.load();MuhaHudLayout.load();MuhaFriends.load();MuhaWaypoint.load();}
    public static String status(){return status;}
    private static void copyAtomically(Path source,Path destination)throws IOException{
        Files.createDirectories(destination.getParent());Path temp=destination.resolveSibling(destination.getFileName()+".tmp");
        try{Files.copy(source,temp,StandardCopyOption.REPLACE_EXISTING);try{Files.move(temp,destination,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException ex){Files.move(temp,destination,StandardCopyOption.REPLACE_EXISTING);}}
        finally{Files.deleteIfExists(temp);}
    }
}
