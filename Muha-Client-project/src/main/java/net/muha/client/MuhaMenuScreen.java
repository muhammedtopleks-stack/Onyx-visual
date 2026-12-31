package net.muha.client;

import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Pulse-inspired clean tabbed ClickGUI for Muha Client. */
public final class MuhaMenuScreen extends class_437 {
    private static final String[] CATEGORIES={"Визуалы","HUD","Утилиты","Метки","Друзья","Конфиги"};
    private static final String[] IDS={"fullbright","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_ping","hud_coordinates","hud_clock","better_near","hud_armor","hud_hotkeys"};
    private static final String[] NAMES={"Fullbright","Zoom","No View Bobbing","Auto Sprint","Auto Sneak","Hide HUD","No Auto Jump","FPS Counter","Ping","Coordinates","Clock","Better Near","Armor HUD","Hotkeys"};
    private static final String[] DESC={"Яркость мира","Приближение камеры","Убирает покачивание камеры","Автоматический бег","Автоматический шифт","Скрывает стандартный HUD","Отключает авто-прыжок","Счётчик кадров","Задержка до сервера","Координаты игрока","Локальное время","Ближайшие игроки","Состояние брони","Активные клавиши"};
    private static final String[] CATS={"Визуалы","Визуалы","Визуалы","Утилиты","Утилиты","HUD","Утилиты","HUD","HUD","HUD","HUD","HUD","HUD","HUD"};
    private static final String[] COLORS={"purple","blue","cyan","pink","red","green"};
    private static final int[] COLOR_VALUES={0xFF9B5CFF,0xFF579BFF,0xFF43D6D0,0xFFFF70B7,0xFFFF6868,0xFF71D69A};
    private int left,top,width,height,category,scroll;
    private boolean listening;
    private String bindId="";
    public MuhaMenuScreen(){super(class_2561.method_43470("Muha Client"));}
    @Override protected void method_25426(){
        width=Math.min(790,Math.max(360,field_22789-24));
        height=Math.min(480,Math.max(300,field_22790-24));
        left=(field_22789-width)/2;top=(field_22790-height)/2;scroll=0;
    }
    private int accent(){return MuhaModules.accentColor();}
    private void panel(class_332 g,int x,int y,int w,int h,int color){g.method_25294(x,y,x+w,y+h,color);}
    private void txt(class_332 g,String s,int x,int y,int color){g.method_51433(field_22793,s,x,y,color,false);}
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        panel(g,0,0,field_22789,field_22790,0x9903070D);
        panel(g,left+5,top+6,width,height,0xE8000000);
        panel(g,left,top,width,height,0xF20D121C);
        panel(g,left,top,width,2,accent());
        // Brand header
        panel(g,left+1,top+2,width-2,62,0xFF111824);
        panel(g,left+18,top+15,34,34,accent());
        txt(g,"M",left+29,top+25,0xFFFFFFFF);
        txt(g,"MUHA CLIENT",left+63,top+16,0xFFF5F6FB);
        txt(g,"VISUAL CLIENT  •  FABRIC 1.21.11",left+63,top+35,0xFF8794A8);
        txt(g,"RIGHT SHIFT",left+width-112,top+26,0xFF9AA6B8);
        // Horizontal navigation, like modern client ClickGUI
        int tabY=top+76,tabW=Math.max(48,(width-36)/CATEGORIES.length);
        for(int i=0;i<CATEGORIES.length;i++){
            int tx=left+18+i*tabW;boolean active=i==category;
            if(active)panel(g,tx,tabY,tabW-6,30,0xFF29243A);
            txt(g,CATEGORIES[i],tx+10,tabY+10,active?accent():0xFF9AA6B8);
            if(active)panel(g,tx+9,tabY+28,Math.min(tabW-24,48),2,accent());
        }
        panel(g,left+18,top+116,width-36,1,0xFF293241);
        int x=left+22,contentW=width-44;
        txt(g,CATEGORIES[category].toUpperCase(Locale.ROOT),x,top+132,0xFFF4F6FB);
        String subtitle=switch(category){
            case 0->"Настрой визуальные эффекты и отображение мира";
            case 1->"Включай HUD-элементы и перемещай их прямо в игре";
            case 2->"Управление и удобные игровые настройки";
            case 3->"Точка маршрута и её положение";
            case 4->"Список друзей";
            default->"Сохранение и загрузка настроек клиента";
        };
        txt(g,subtitle,x,top+150,0xFF8794A8);
        // Accent selector
        txt(g,"THEME",left+width-155,top+132,0xFF77869B);
        for(int i=0;i<COLORS.length;i++){
            int cx=left+width-103+(i%6)*16,cy=top+128;
            panel(g,cx,cy,11,11,COLOR_VALUES[i]);
            if(MuhaModules.accentName().equals(COLORS[i]))panel(g,cx-2,cy-3,15,2,0xFFFFFFFF);
        }
        if(category<=2){
            int yy=top+174,rowH=52,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int ry=yy+(shown-scroll-1)*rowH;
                if(ry+46>top+height-48)break;
                boolean on=MuhaModules.enabled(IDS[i]);
                boolean hover=mx>=x&&mx<=x+contentW&&my>=ry&&my<=ry+44;
                panel(g,x,ry,contentW,44,hover?0xFF252F40:0xFF1A2230);
                panel(g,x,ry,2,44,on?accent():0xFF303A49);
                txt(g,NAMES[i],x+14,ry+8,0xFFF0F2F8);
                txt(g,DESC[i],x+14,ry+25,0xFF8F9CAF);
                txt(g,MuhaModules.bindName(IDS[i]),x+contentW-132,ry+15,0xFF8996AA);
                int sx=x+contentW-48,sy=ry+12;
                panel(g,sx,sy,34,19,on?accent():0xFF414B5B);
                panel(g,on?sx+18:sx+3,sy+3,13,13,0xFFF5F6FA);
            }
        }else if(category==3){
            panel(g,x,top+178,contentW,94,0xFF1A2230);
            txt(g,"WAYPOINT",x+14,top+192,0xFFF0F2F8);
            txt(g,MuhaWaypoint.coordinates(),x+14,top+214,0xFF9AA6B8);
            txt(g,MuhaWaypoint.status(),x+14,top+237,0xFF9AA6B8);
            action(g,x+14,top+284,130,"Создать метку",mx,my);
            action(g,x+154,top+284,105,"Удалить",mx,my);
        }else if(category==4){
            panel(g,x,top+178,contentW,Math.min(220,height-235),0xFF1A2230);
            txt(g,"ДРУЗЬЯ",x+14,top+192,0xFFF0F2F8);
            txt(g,MuhaFriends.status(),x+14,top+214,0xFF9AA6B8);
            int yy=top+241;for(String n:MuhaFriends.names()){if(yy>top+height-92)break;txt(g,"•  "+n,x+16,yy,0xFFE2E7F0);yy+=19;}
            action(g,x+14,top+height-66,155,"Добавить рядом",mx,my);
            action(g,x+180,top+height-66,105,"Очистить",mx,my);
        }else{
            panel(g,x,top+178,contentW,94,0xFF1A2230);
            txt(g,"ПРОФИЛЬ КОНФИГУРАЦИИ",x+14,top+192,0xFFF0F2F8);
            txt(g,MuhaConfig.status(),x+14,top+216,0xFF9AA6B8);
            action(g,x+14,top+284,142,"Сохранить",mx,my);
            action(g,x+164,top+284,142,"Загрузить",mx,my);
        }
        panel(g,left+18,top+height-37,width-36,1,0xFF293241);
        if(listening)txt(g,"НАЖМИ КЛАВИШУ ДЛЯ "+bindId.toUpperCase(Locale.ROOT)+"  •  ESC — ОТМЕНА",x,top+height-23,0xFFFFD16A);
        else txt(g,"ЛКМ — ПЕРЕКЛЮЧИТЬ     ПКМ — НАЗНАЧИТЬ БИНД     F8 — РЕДАКТОР HUD",x,top+height-23,0xFF8491A5);
    }
    private void action(class_332 g,int x,int y,int w,String label,int mx,int my){
        panel(g,x,y,w,27,mx>=x&&mx<=x+w&&my>=y&&my<=y+27?accent():0xFF303A4A);
        txt(g,label,x+10,y+8,0xFFF5F6FA);
    }
    @Override public boolean method_25402(class_11909 event,boolean doubleClick){
        double mx=event.comp_4798(),my=event.comp_4799();int button=event.method_74245();
        int tabY=top+76,tabW=Math.max(48,(width-36)/CATEGORIES.length);
        if(button==0&&my>=tabY&&my<=tabY+32&&mx>=left+18&&mx<=left+width-18){
            int selected=(int)((mx-(left+18))/tabW);if(selected>=0&&selected<CATEGORIES.length){category=selected;scroll=0;return true;}
        }
        if(button==0&&my>=top+125&&my<=top+145&&mx>=left+width-106&&mx<=left+width-8){
            for(int i=0;i<COLORS.length;i++){int cx=left+width-103+i*16;if(mx>=cx-2&&mx<=cx+13){MuhaModules.setAccent(COLORS[i]);return true;}}
        }
        int x=left+22,contentW=width-44;
        if(category==3&&button==0&&my>=top+280&&my<=top+316){if(mx<x+140)MuhaWaypoint.createAtPlayer();else MuhaWaypoint.clear();return true;}
        if(category==4&&button==0&&my>=top+height-70&&my<=top+height-34){if(mx<x+170)MuhaFriends.addNearestPlayer();else MuhaFriends.clear();return true;}
        if(category==5&&button==0&&my>=top+280&&my<=top+316){if(mx<x+155)MuhaConfig.saveDefault();else MuhaConfig.loadDefault();return true;}
        if(category<=2&&(button==0||button==1)){
            int yy=top+174,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int ry=yy+(shown-scroll-1)*52;
                if(ry+46>top+height-48)break;
                if(mx>=x&&mx<=x+contentW&&my>=ry&&my<=ry+44){
                    if(button==1){listening=true;bindId=IDS[i];return true;}
                    MuhaModules.toggle(IDS[i]);return true;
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