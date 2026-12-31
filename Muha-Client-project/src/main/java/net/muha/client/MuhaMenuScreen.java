package net.muha.client;

import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Clean compact client menu inspired by modern PvP client layouts. */
public final class MuhaMenuScreen extends class_437 {
    private static final String[] CATEGORIES={"Визуалы","HUD","Утилиты","Метки","Друзья","Конфиги"};
    private static final String[] ICONS={"◈","▦","⚙","⌖","♙","☷"};
    private static final String[] IDS={"fullbright","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_ping","hud_coordinates","hud_clock","better_near","hud_armor","hud_hotkeys"};
    private static final String[] NAMES={"Fullbright","Zoom","No View Bobbing","Auto Sprint","Auto Sneak","Hide HUD","No Auto Jump","FPS Counter","Ping","Coordinates","Clock","Better Near","Armor HUD","Hotkeys"};
    private static final String[] DESC={"Максимальная яркость мира","Приближение камеры при удержании клавиши","Убирает покачивание камеры","Автоматически включает бег","Автоматически удерживает шифт","Скрывает стандартный интерфейс","Отключает автоматический прыжок","Показывает текущий FPS","Показывает задержку до сервера","Координаты игрока на экране","Локальное время в HUD","Улучшенное отображение ближайших игроков","Показывает надетую броню","Отображает активные бинды"};
    private static final String[] CATS={"Визуалы","Визуалы","Визуалы","Утилиты","Утилиты","HUD","Утилиты","HUD","HUD","HUD","HUD","HUD","HUD","HUD"};
    private int left,top,width,height,category,scroll;
    private boolean listening;
    private String bindId="";
    private boolean accentPicker;
    private static final String[] COLORS={"purple","blue","cyan","pink","red","green"};
    private static final int[] COLOR_VALUES={0xFF9B5CFF,0xFF579BFF,0xFF43D6D0,0xFFFF70B7,0xFFFF6868,0xFF71D69A};
    public MuhaMenuScreen(){super(class_2561.method_43470("Muha Client"));}
    @Override protected void method_25426(){
        width=Math.min(760,Math.max(360,field_22789-28));
        height=Math.min(470,Math.max(300,field_22790-28));
        left=(field_22789-width)/2;top=(field_22790-height)/2;scroll=0;
    }
    private int accent(){return MuhaModules.accentColor();}
    private void panel(class_332 g,int x,int y,int w,int h,int color){g.method_25294(x,y,x+w,y+h,color);}
    private void txt(class_332 g,String s,int x,int y,int color){g.method_51433(field_22793,s,x,y,color,false);}
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        panel(g,0,0,field_22789,field_22790,0xA6000000);
        panel(g,left+4,top+5,width,height,0xF0080B12);
        panel(g,left,top,width,height,0xF5141822);
        panel(g,left,top,left+width,top+1,accent());
        // Header
        panel(g,left+1,top+1,width-2,54,0xFF111722);
        txt(g,"MUHA",left+22,top+13,accent());
        txt(g,"CLIENT",left+66,top+13,0xFFF1F3FA);
        txt(g,"1.21.11  /  FABRIC",left+22,top+32,0xFF778397);
        txt(g,"RIGHT SHIFT",left+width-112,top+22,0xFF8793A8);
        // Sidebar
        int sideW=158;
        panel(g,left+1,top+55,sideW,height-56,0xFF10151E);
        txt(g,"МЕНЮ",left+18,top+73,0xFF69768A);
        for(int i=0;i<CATEGORIES.length;i++){
            int yy=top+92+i*43;
            boolean active=i==category;
            if(active){panel(g,left+10,yy,left+sideW-8,yy+34,0xFF252638);panel(g,left+10,yy,3,34,accent());}
            txt(g,ICONS[i],left+23,yy+10,active?accent():0xFF7E899C);
            txt(g,CATEGORIES[i],left+48,yy+11,active?0xFFF6F4FF:0xFFADB6C6);
        }
        panel(g,left+sideW,top+55,1,height-56,0xFF252D3A);
        // Main content header
        int x=left+sideW+22, contentW=width-sideW-42;
        txt(g,CATEGORIES[category].toUpperCase(Locale.ROOT),x,top+76,0xFFF4F5FA);
        txt(g,category==0?"Визуальные настройки клиента":category==1?"Настройка элементов интерфейса":category==2?"Удобство управления":"Управление функциями клиента",x,top+95,0xFF8490A4);
        // Accent picker
        txt(g,"ЦВЕТ",left+width-144,top+77,0xFF78859A);
        for(int i=0;i<COLORS.length;i++){
            int cx=left+width-96+(i%3)*22,cy=top+69+(i/3)*18;
            panel(g,cx,cy,cx+12,cy+12,COLOR_VALUES[i]);
            if(MuhaModules.accentName().equals(COLORS[i])){panel(g,cx-3,cy-3,cx+15,cy-2,0xFFFFFFFF);panel(g,cx-3,cy+13,cx+15,cy+14,0xFFFFFFFF);}
        }
        if(category==3){
            tile(g,x,top+126,contentW,94,"ТОЧКА МАРШРУТА",MuhaWaypoint.coordinates(),mx,my);
            txt(g,MuhaWaypoint.status(),x+14,top+169,0xFF9AA6B8);
            action(g,x+14,top+190,126,"Создать метку",mx,my);
            action(g,x+148,top+190,100,"Удалить",mx,my);
        }else if(category==4){
            tile(g,x,top+126,contentW,Math.min(230,height-190),"СПИСОК ДРУЗЕЙ",MuhaFriends.status(),mx,my);
            int yy=top+170;for(String n:MuhaFriends.names()){if(yy>top+height-95)break;txt(g,"•  "+n,x+16,yy,0xFFE2E7F0);yy+=19;}
            action(g,x+14,top+height-62,155,"Добавить рядом",mx,my);
            action(g,x+180,top+height-62,105,"Очистить",mx,my);
        }else if(category==5){
            tile(g,x,top+126,contentW,112,"ПРОФИЛЬ КОНФИГУРАЦИИ",MuhaConfig.status(),mx,my);
            action(g,x+14,top+184,142,"Сохранить",mx,my);
            action(g,x+164,top+184,142,"Загрузить",mx,my);
        }else{
            int yy=top+119,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int ry=yy+(shown-scroll-1)*51;
                if(ry+45>top+height-43)break;
                boolean on=MuhaModules.enabled(IDS[i]);
                boolean hover=mx>=x&&mx<=x+contentW&&my>=ry&&my<=ry+44;
                panel(g,x,ry,contentW,44,hover?0xFF252E3D:0xFF1C2430);
                txt(g,NAMES[i],x+13,ry+8,0xFFF0F2F7);
                txt(g,DESC[i],x+13,ry+25,0xFF8E9BAD);
                txt(g,MuhaModules.bindName(IDS[i]),x+contentW-112,ry+16,0xFF8996AA);
                int sx=x+contentW-48,sy=ry+12;
                panel(g,sx,sy,sx+34,sy+19,on?accent():0xFF414B5B);
                panel(g,on?sx+17:sx+3,sy+3,on?sx+31:sx+17,sy+16,0xFFF5F6FA);
            }
        }
        panel(g,left+sideW+1,top+height-34,width-sideW-2,1,0xFF252D3A);
        if(listening)txt(g,"НАЖМИ КЛАВИШУ ДЛЯ "+bindId.toUpperCase(Locale.ROOT)+"  •  ESC — ОТМЕНА",x,top+height-22,0xFFFFD16A);
        else txt(g,"ЛКМ — ВКЛ/ВЫКЛ     ПКМ — БИНД     F8 — ПЕРЕМЕЩЕНИЕ HUD",x,top+height-22,0xFF758399);
        if(accentPicker)txt(g,"Выбери акцентный цвет в верхнем правом углу",x,top+112,accent());
    }
    private void tile(class_332 g,int x,int y,int w,int h,String title,String sub,int mx,int my){
        panel(g,x,y,w,h,0xFF1C2430);txt(g,title,x+14,y+14,0xFFE9EDF5);txt(g,sub,x+14,y+36,0xFF96A2B4);
    }
    private void action(class_332 g,int x,int y,int w,String label,int mx,int my){
        panel(g,x,y,w,27,mx>=x&&mx<=x+w&&my>=y&&my<=y+27?accent():0xFF303A4A);
        txt(g,label,x+10,y+8,0xFFF5F6FA);
    }
    @Override public boolean method_25402(class_11909 event,boolean doubleClick){
        double mx=event.comp_4798(),my=event.comp_4799();int button=event.method_74245();
        int sideW=158;
        if(button==0&&mx>=left+10&&mx<=left+sideW-8){
            for(int i=0;i<CATEGORIES.length;i++){int yy=top+92+i*43;if(my>=yy&&my<=yy+34){category=i;scroll=0;return true;}}
        }
        // Six accent swatches
        if(button==0&&my>=top+66&&my<=top+100&&mx>=left+width-102&&mx<=left+width-24){
            for(int i=0;i<COLORS.length;i++){int cx=left+width-96+(i%3)*22,cy=top+69+(i/3)*18;if(mx>=cx-3&&mx<=cx+15&&my>=cy-3&&my<=cy+15){MuhaModules.setAccent(COLORS[i]);return true;}}
        }
        int x=left+sideW+22,contentW=width-sideW-42;
        if(category==3&&button==0){if(my>=top+188&&my<=top+220){if(mx<x+140)MuhaWaypoint.createAtPlayer();else MuhaWaypoint.clear();return true;}}
        if(category==4&&button==0&&my>=top+height-66&&my<=top+height-30){if(mx<x+170)MuhaFriends.addNearestPlayer();else MuhaFriends.clear();return true;}
        if(category==5&&button==0&&my>=top+181&&my<=top+220){if(mx<x+155)MuhaConfig.saveDefault();else MuhaConfig.loadDefault();return true;}
        if(category<=2&&(button==0||button==1)){
            int yy=top+119,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int ry=yy+(shown-scroll-1)*51;
                if(ry+45>top+height-43)break;
                if(mx>=x&&mx<=x+contentW&&my>=ry&&my<=ry+44){
                    if(button==1){listening=true;bindId=IDS[i];return true;}
                    if(mx>=x+contentW-58)MuhaModules.toggle(IDS[i]);else MuhaModules.toggle(IDS[i]);
                    return true;
                }
            }
        }
        return super.method_25402(event,doubleClick);
    }
    @Override public boolean method_25404(class_11908 event){
        int key=event.comp_4795();
        if(listening){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){listening=false;return true;}if(MuhaModules.setBind(bindId,key))listening=false;return true;}
        return super.method_25404(event);
    }
    @Override public boolean method_25401(double mx,double my,double horizontal,double vertical){
        if(category<=2)scroll=Math.max(0,scroll-(int)Math.signum(vertical));
        return true;
    }
    @Override public boolean method_25421(){return false;}
}