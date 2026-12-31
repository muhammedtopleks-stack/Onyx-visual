package net.muha.client;

import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Compact, narrow Pulse-style click GUI with a dedicated module settings view. */
public final class MuhaMenuScreen extends class_437 {
    private static final String[] CATEGORIES={"Визуалы","HUD","Утилиты","Метки","Друзья","Конфиги"};
    private static final String[] IDS={"fullbright","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_ping","hud_coordinates","hud_clock","better_near","hud_armor","hud_hotkeys"};
    private static final String[] NAMES={"Fullbright","Zoom","No View Bobbing","Auto Sprint","Auto Sneak","Hide HUD","No Auto Jump","FPS Counter","Ping","Coordinates","Clock","Better Near","Armor HUD","Hotkeys"};
    private static final String[] DESC={"Полная яркость мира","Приближение камеры","Без покачивания камеры","Автоматический бег","Автоматический шифт","Скрыть стандартный HUD","Отключить авто-прыжок","Счётчик кадров","Задержка до сервера","Координаты игрока","Локальное время","Ближайшие игроки","Состояние брони","Активные клавиши"};
    private static final String[] CATS={"Визуалы","Визуалы","Визуалы","Утилиты","Утилиты","HUD","Утилиты","HUD","HUD","HUD","HUD","HUD","HUD","HUD"};
    private static final String[] COLORS={"purple","blue","cyan","pink","red","green"};
    private static final int[] COLOR_VALUES={0xFF9B5CFF,0xFF579BFF,0xFF43D6D0,0xFFFF70B7,0xFFFF6868,0xFF71D69A};
    private int left,top,width,height,category,scroll;
    private String selectedId="";
    private boolean settingsView,listening;
    public MuhaMenuScreen(){super(class_2561.method_43470("Muha Client"));}
    @Override protected void method_25426(){
        width=Math.min(500,Math.max(330,field_22789-24));
        height=Math.min(420,Math.max(280,field_22790-24));
        left=(field_22789-width)/2;top=(field_22790-height)/2;scroll=0;
    }
    private int accent(){return MuhaModules.accentColor();}
    private void fill(class_332 g,int x,int y,int w,int h,int color){g.method_25294(x,y,x+w,y+h,color);}
    private void txt(class_332 g,String s,int x,int y,int color){g.method_51433(field_22793,s,x,y,color,false);}
    private void rounded(class_332 g,int x,int y,int w,int h,int color){
        fill(g,x+3,y,w-6,h,color);fill(g,x,y+3,w,h-6,color);
    }
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        fill(g,0,0,field_22789,field_22790,0x9902070D);
        rounded(g,left+4,top+5,width,height,0xB8000000);
        rounded(g,left,top,width,height,0xF20D111A);
        fill(g,left+12,top+11,width-24,2,accent());
        // Slim brand strip
        txt(g,"MUHA",left+20,top+24,0xFFF5F6FB);
        txt(g,"CLIENT",left+70,top+24,accent());
        txt(g,"1.21.11",left+width-70,top+24,0xFF78869A);
        fill(g,left+14,top+45,width-28,1,0xFF293241);
        int navX=left+14,navY=top+58,navW=105,navH=30;
        for(int i=0;i<CATEGORIES.length;i++){
            int y=navY+i*34;boolean active=i==category&&!settingsView;
            if(active)rounded(g,navX,y,navW,navH,0xFF29243A);
            txt(g,CATEGORIES[i],navX+12,y+10,active?accent():0xFF9AA6B8);
            if(active)fill(g,navX,y+6,2,18,accent());
        }
        fill(g,left+130,top+55,1,height-94,0xFF293241);
        int cx=left+146,cw=width-162;
        if(settingsView){drawSettings(g,mx,my,cx,cw);}
        else if(category<=2){
            txt(g,CATEGORIES[category].toUpperCase(Locale.ROOT),cx,top+61,0xFFF3F5FA);
            txt(g,"ЛКМ ВКЛ/ВЫКЛ  ·  ПКМ НАСТРОЙКИ",cx,top+79,0xFF78869A);
            int y0=top+103,rowH=39,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int y=y0+(shown-scroll-1)*rowH;
                if(y+34>top+height-48)break;
                boolean on=MuhaModules.enabled(IDS[i]),hover=mx>=cx&&mx<=cx+cw&&my>=y&&my<=y+34;
                rounded(g,cx,y,cw,34,hover?0xFF252D3B:0xFF1A202B);
                txt(g,NAMES[i],cx+10,y+6,0xFFF0F2F7);
                txt(g,MuhaModules.bindName(IDS[i]),cx+10,y+21,0xFF77869A);
                int sx=cx+cw-36,sy=y+9;
                rounded(g,sx,sy,27,15,on?accent():0xFF414B59);
                rounded(g,on?sx+14:sx+2,sy+2,11,11,0xFFF5F6FA);
            }
        }else{
            txt(g,CATEGORIES[category].toUpperCase(Locale.ROOT),cx,top+61,0xFFF3F5FA);
            if(category==3){
                rounded(g,cx,top+103,cw,76,0xFF1A202B);
                txt(g,"WAYPOINT",cx+12,top+116,0xFFF0F2F7);
                txt(g,MuhaWaypoint.coordinates(),cx+12,top+137,0xFF9AA6B8);
                txt(g,MuhaWaypoint.status(),cx+12,top+155,0xFF9AA6B8);
                action(g,cx,top+190,110,"Создать метку",mx,my);
                action(g,cx+118,top+190,90,"Удалить",mx,my);
            }else if(category==4){
                rounded(g,cx,top+103,cw,Math.min(190,height-190),0xFF1A202B);
                txt(g,MuhaFriends.status(),cx+12,top+117,0xFF9AA6B8);
                int y=top+143;for(String n:MuhaFriends.names()){if(y>top+height-72)break;txt(g,"• "+n,cx+12,y,0xFFE2E7F0);y+=18;}
                action(g,cx,top+height-66,112,"Добавить рядом",mx,my);
                action(g,cx+120,top+height-66,90,"Очистить",mx,my);
            }else{
                rounded(g,cx,top+103,cw,76,0xFF1A202B);
                txt(g,"ПРОФИЛЬ",cx+12,top+116,0xFFF0F2F7);
                txt(g,MuhaConfig.status(),cx+12,top+140,0xFF9AA6B8);
                action(g,cx,top+190,100,"Сохранить",mx,my);
                action(g,cx+108,top+190,100,"Загрузить",mx,my);
            }
        }
        // Footer
        fill(g,left+14,top+height-34,width-28,1,0xFF293241);
        if(listening)txt(g,"НАЖМИ КЛАВИШУ  ·  ESC ОТМЕНА",left+20,top+height-22,0xFFFFD16A);
        else txt(g,settingsView?"ПКМ ПО МОДУЛЮ — НАЗАД":"RIGHT SHIFT — ЗАКРЫТЬ  ·  F8 — HUD",left+20,top+height-22,0xFF8491A5);
        // Small theme dots in the upper-right
        for(int i=0;i<COLORS.length;i++){
            int dx=left+width-116+i*15;
            fill(g,dx,top+20,9,9,COLOR_VALUES[i]);
            if(MuhaModules.accentName().equals(COLORS[i]))fill(g,dx-1,top+17,11,1,0xFFFFFFFF);
        }
    }
    private void drawSettings(class_332 g,int mx,int my,int x,int w){
        txt(g,"НАСТРОЙКИ",x,top+61,0xFFF3F5FA);
        int index=indexOf(selectedId);
        if(index<0)return;
        txt(g,NAMES[index],x,top+86,accent());
        txt(g,DESC[index],x,top+105,0xFF9AA6B8);
        rounded(g,x,top+132,w,54,0xFF1A202B);
        txt(g,"СОСТОЯНИЕ",x+12,top+143,0xFF8491A5);
        txt(g,MuhaModules.enabled(selectedId)?"ВКЛЮЧЕНО":"ВЫКЛЮЧЕНО",x+12,top+161,MuhaModules.enabled(selectedId)?accent():0xFFB0BAC8);
        rounded(g,x,top+197,w,52,0xFF1A202B);
        txt(g,"КЛАВИША АКТИВАЦИИ",x+12,top+207,0xFF8491A5);
        txt(g,listening?"НАЖМИ КЛАВИШУ":MuhaModules.bindName(selectedId),x+12,top+226,listening?0xFFFFD16A:0xFFF0F2F7);
        action(g,x,top+260,Math.max(90,(w-10)/2),"Изменить бинд",mx,my);
        action(g,x+Math.max(96,(w-2)/2),top+260,Math.max(80,(w-10)/2),"Сбросить",mx,my);
        if(selectedId.equals("fullbright")){
            rounded(g,x,top+302,w,48,0xFF1A202B);
            txt(g,"СИЛА ЯРКОСТИ: "+MuhaModules.fullbrightLevel()+"%",x+12,top+311,0xFFF0F2F7);
            int bx=x+12,by=top+334,bw=w-24;
            rounded(g,bx,by,bw,5,0xFF414B59);
            rounded(g,bx,by,Math.max(3,bw*MuhaModules.fullbrightLevel()/100),5,accent());
        }
        action(g,x,top+height-72,100,"← Назад",mx,my);
    }
    private void action(class_332 g,int x,int y,int w,String label,int mx,int my){
        rounded(g,x,y,w,25,mx>=x&&mx<=x+w&&my>=y&&my<=y+25?accent():0xFF303A4A);
        txt(g,label,x+9,y+8,0xFFF5F6FA);
    }
    private int indexOf(String id){for(int i=0;i<IDS.length;i++)if(IDS[i].equals(id))return i;return -1;}
    @Override public boolean method_25402(class_11909 event,boolean doubleClick){
        double mx=event.comp_4798(),my=event.comp_4799();int button=event.method_74245();
        int navX=left+14,navY=top+58;
        if(!settingsView&&button==0&&mx>=navX&&mx<=navX+105&&my>=navY&&my<=navY+CATEGORIES.length*34){
            int selected=(int)((my-navY)/34);if(selected>=0&&selected<CATEGORIES.length){category=selected;scroll=0;return true;}
        }
        int x=left+146,w=width-162;
        if(settingsView){
            if(button==0&&my>=top+height-76&&my<=top+height-44&&mx>=x&&mx<=x+115){settingsView=false;listening=false;return true;}
            if(button==0&&my>=top+260&&my<=top+288&&mx>=x&&mx<=x+w){
                if(mx<x+Math.max(96,(w-2)/2)){listening=true;return true;}
                MuhaModules.setBind(selectedId,-1);return true;
            }
            if(button==0&&selectedId.equals("fullbright")&&my>=top+330&&my<=top+346&&mx>=x&&mx<=x+w){
                int percent=(int)Math.round((mx-(x+12))*100.0/Math.max(1,w-24));
                MuhaModules.setFullbrightLevel(Math.max(1,Math.min(100,percent)));return true;
            }
            return true;
        }
        if(category==3&&button==0&&my>=top+186&&my<=top+220){if(mx<x+115)MuhaWaypoint.createAtPlayer();else MuhaWaypoint.clear();return true;}
        if(category==4&&button==0&&my>=top+height-70&&my<=top+height-34){if(mx<x+115)MuhaFriends.addNearestPlayer();else MuhaFriends.clear();return true;}
        if(category==5&&button==0&&my>=top+186&&my<=top+220){if(mx<x+105)MuhaConfig.saveDefault();else MuhaConfig.loadDefault();return true;}
        if(category<=2&&(button==0||button==1)){
            int y0=top+103,shown=0;
            for(int i=0;i<IDS.length;i++){
                if(!CATS[i].equals(CATEGORIES[category]))continue;
                if(shown++<scroll)continue;
                int y=y0+(shown-scroll-1)*39;
                if(y+34>top+height-48)break;
                if(mx>=x&&mx<=x+w&&my>=y&&my<=y+34){
                    if(button==1){selectedId=IDS[i];settingsView=true;listening=false;return true;}
                    MuhaModules.toggle(IDS[i]);return true;
                }
            }
        }
        return super.method_25402(event,doubleClick);
    }
    @Override public boolean method_25404(class_11908 event){
        int key=event.comp_4795();
        if(listening){
            if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){listening=false;return true;}
            if(MuhaModules.setBind(selectedId,key))listening=false;
            return true;
        }
        return super.method_25404(event);
    }
    @Override public boolean method_25401(double mx,double my,double horizontal,double vertical){
        if(!settingsView&&category<=2)scroll=Math.max(0,scroll-(int)Math.signum(vertical));
        return true;
    }
    @Override public boolean method_25421(){return false;}
}