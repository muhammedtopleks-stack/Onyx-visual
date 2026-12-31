package net.muha.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Lightweight custom menu opened with Right Shift. */
public final class MuhaMenuScreen extends class_437 {
    private static final String[] CATEGORIES={"Визуалы","HUD","Утилиты","Метки","Друзья","Конфиги"};
    private static final String[] IDS={"fullbright","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_ping","hud_coordinates","hud_clock","better_near","hud_armor","hud_hotkeys"};
    private static final String[] NAMES={"Полная яркость","Приближение","Без покачивания камеры","Авто-бег","Авто-шифт","Скрыть интерфейс","Отключить авто-прыжок","FPS","Пинг","Координаты","Часы","Better Near","Armor","Hotkeys"};
    private static final String[] CATS={"Визуалы","Визуалы","Визуалы","Утилиты","Утилиты","HUD","Утилиты","HUD","HUD","HUD","HUD","HUD","HUD","HUD"};
    private int left,top,width,height,category;
    private int scroll;
    private boolean listening;
    private String bindId;
    private String message="";
    public MuhaMenuScreen(){super(class_2561.method_43470("Muha Client"));}
    @Override protected void method_25426(){
        width=Math.max(320,Math.min(650,field_22789-24));height=Math.max(280,Math.min(410,field_22790-24));
        left=(field_22789-width)/2;top=(field_22790-height)/2;scroll=0;
    }
    private int accent(){return MuhaModules.accentColor();}
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        g.method_25294(0,0,field_22789,field_22790,0x99060A12);
        g.method_25294(left,top,left+width,top+height,0xF5101420);
        g.method_25294(left+10,top+10,left+14,top+42,accent());
        g.method_51433(field_22793,"MUHA CLIENT",left+24,top+13,0xFFF5F1FF,false);
        g.method_51433(field_22793,"v0.2.21 • FABRIC",left+24,top+29,0xFF9BA7BD,false);
        g.method_51433(field_22793,"RIGHT SHIFT — закрыть",left+width-170,top+22,0xFF9BA7BD,false);
        int navX=left+12,navY=top+58;
        for(int i=0;i<CATEGORIES.length;i++){
            int y=navY+i*35;
            if(i==category)g.method_25294(navX,y,navX+132,y+28,0xFF303047);
            g.method_51433(field_22793,CATEGORIES[i],navX+10,y+8,i==category?0xFFFFFFFF:0xFF9DA8BB,false);
        }
        int x=left+158,y=top+65,row=35,shown=0;
        g.method_51433(field_22793,CATEGORIES[category].toUpperCase(Locale.ROOT),x,y-12,accent(),false);
        if(category==3){
            g.method_51433(field_22793,"ЛИЧНАЯ МЕТКА",x,y+12,0xFFFFFFFF,false);
            g.method_51433(field_22793,MuhaWaypoint.coordinates(),x,y+34,0xFFE9EAF2,false);
            g.method_51433(field_22793,MuhaWaypoint.status(),x,y+54,0xFF9BA7BD,false);
            g.method_51433(field_22793,"Создать здесь",x,y+88,accent(),false);
            g.method_51433(field_22793,"Удалить",x+150,y+88,0xFFFF8888,false);
        }else if(category==4){
            g.method_51433(field_22793,"ДРУЗЬЯ (локальный список UUID)",x,y+12,0xFFFFFFFF,false);
            g.method_51433(field_22793,MuhaFriends.status(),x,y+32,0xFF9BA7BD,false);
            int yy=y+52;for(String n:MuhaFriends.names()){if(shown++>=8)break;g.method_51433(field_22793,"• "+n,x,yy,0xFFE9EAF2,false);yy+=17;}
            g.method_51433(field_22793,"Добавить ближайшего",x,y+210,accent(),false);
            g.method_51433(field_22793,"Очистить",x+175,y+210,0xFFFF8888,false);
        }else if(category==5){
            g.method_51433(field_22793,"ЛОКАЛЬНЫЙ ПРОФИЛЬ",x,y+12,0xFFFFFFFF,false);
            g.method_51433(field_22793,MuhaConfig.status(),x,y+34,0xFF9BA7BD,false);
            g.method_51433(field_22793,"Сохранить профиль",x,y+78,accent(),false);
            g.method_51433(field_22793,"Загрузить профиль",x+170,y+78,0xFF8DB8FF,false);
        }else{
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int yy=y+(shown-scroll-1)*row;if(yy>top+height-45)break;
                boolean on=MuhaModules.enabled(IDS[i]);
                g.method_25294(x,yy,x+width-176,yy+29,mx>=x&&mx<=x+width-176&&my>=yy&&my<=yy+29?0xFF30394C:0xFF202939);
                g.method_51433(field_22793,NAMES[i],x+10,yy+9,0xFFF0F1F7,false);
                g.method_51433(field_22793,on?"ВКЛ":"ВЫКЛ",x+width-238,yy+9,on?0xFF78D6A3:0xFF9BA7BB,false);
                g.method_51433(field_22793,"ПКМ: бинд",x+width-176,yy+9,0xFF9BA7BD,false);
            }
        }
        if(listening)g.method_51433(field_22793,"Нажми клавишу для "+bindId+" • ESC отмена",x,top+height-28,0xFFFFD66B,false);
        else g.method_51433(field_22793,"ЛКМ — переключить • ПКМ — назначить клавишу • F8 — настройка HUD",x,top+height-25,0xFF77849B,false);
    }
    @Override public boolean method_25402(class_11909 event,boolean doubleClick){
        double mx=event.comp_4798(),my=event.comp_4799();int button=event.method_74245();
        int navX=left+12,navY=top+58;
        if(button==0&&mx>=navX&&mx<=navX+132){for(int i=0;i<CATEGORIES.length;i++){int y=navY+i*35;if(my>=y&&my<=y+28){category=i;scroll=0;return true;}}}
        int x=left+158,y=top+65,row=35;
        if(category==3&&button==0){if(my>=y+76&&my<=y+110&&mx<=x+145){MuhaWaypoint.createAtPlayer();return true;}if(my>=y+76&&my<=y+110&&mx>x+145){MuhaWaypoint.clear();return true;}}
        if(category==4&&button==0){if(my>=y+196&&my<=y+230){if(mx<x+170)MuhaFriends.addNearestPlayer();else MuhaFriends.clear();return true;}}
        if(category==5&&button==0){if(my>=y+65&&my<=y+105){if(mx<x+165)MuhaConfig.saveDefault();else MuhaConfig.loadDefault();return true;}}
        if(category<3&&button==0||category<3&&button==1){
            int shown=0;for(int i=0;i<IDS.length;i++){if(!CATS[i].equals(CATEGORIES[category]))continue;if(shown++<scroll)continue;int yy=y+(shown-scroll-1)*row;if(yy>top+height-45)break;
                if(mx>=x&&mx<=left+width-20&&my>=yy&&my<=yy+29){
                    if(button==1){listening=true;bindId=IDS[i];message="";return true;}
                    MuhaModules.toggle(IDS[i]);return true;
                }
            }
        }
        return super.method_25402(event,doubleClick);
    }
    @Override public boolean method_25404(class_11908 event){
        int key=event.comp_4795();
        if(listening){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){listening=false;message="Назначение отменено";return true;}
            if(MuhaModules.setBind(bindId,key)){listening=false;message="Клавиша назначена";}else message="Клавиша не поддерживается или зарезервирована";return true;}
        return super.method_25404(event);
    }
    @Override public boolean method_25401(double mx,double my,double horizontal,double vertical){scroll=Math.max(0,scroll-(int)Math.signum(vertical));return true;}
    @Override public boolean method_25421(){return false;}
}
