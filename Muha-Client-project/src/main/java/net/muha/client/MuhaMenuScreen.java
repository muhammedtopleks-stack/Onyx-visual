package net.muha.client;

import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

/** Pulse-inspired compact two-column click GUI. */
public final class MuhaMenuScreen extends class_437 {
    private static final String[] TABS={"Визуалы","HUD","Утилиты"};
    private static final String[] IDS={"aspect_ratio","block_overlay","china_hat","chunk_animator","custom_hand","custom_world","fullbright","hit_color","jump_circles","animations","kill_effect","time_changer","trails","world_particles","weather","floating_lyrics","zoom","no_view_bobbing","auto_sprint","auto_sneak","hide_hud","disable_auto_jump","hud_fps","hud_ping","hud_coordinates","hud_clock","better_near","hud_armor","hud_hotkeys","target_hud","hud_potions","hud_crosshair","hud_inventory","hud_music","hud_watermark"};
    private static final String[] NAMES={"AspectRatio","BlockOverlay","ChinaHat","ChunkAnimator","CustomHand","CustomWorld","Fullbright","HitColor","JumpCircles","Animations","KillEffect","TimeChanger","Trails","WorldParticles","Weather","FloatingLyrics","Zoom","No View Bobbing","Auto Sprint","Auto Sneak","Hide HUD","No Auto Jump","FPS Counter","Ping","Coordinates","Clock","Better Near","Armor HUD","Hotkeys","Target HUD","Potion HUD","Crosshair","Inventory HUD","Music/Media","Watermark"};
    private static final String[] DESC={"Соотношение сторон 4:3","Подсветка контура выбранного блока","Конусная шляпа над игроками","Плавное появление загруженных секций мира","Масштаб руки и предмета от первого лица","Цвет неба в мире","Повышенная яркость мира","Цветная вспышка при получении урона","Круговой индикатор прыжка","Плавные анимационные эффекты","Визуальный эффект при победе над целью","Визуальный оттенок неба под вечернее время","След движения игрока на экране","Плавающие декоративные частицы на экране","Локальный визуальный дождь поверх экрана","Парящее название текущего музыкального трека","Приближение камеры","Отключить покачивание","Автоматический бег","Автоматический шифт","Скрыть интерфейс","Отключить авто-прыжок","Счётчик FPS","Задержка сервера","Координаты игрока","Часы","Ближайшие игроки","Индикатор брони","Отображение клавиш","Здоровье цели под прицелом","Эффекты и время действия","Кастомный прицел по центру экрана","Сетка предметов из инвентаря","Текущий трек музыки Minecraft","Название клиента и версия"};
    private static final int[] TAB={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2,2,2,2,2,2,1,1,1,1,1,1,1,1,1,1,1,1,1};
    private static final String[] COLOR_NAMES={"purple","blue","cyan","pink","red","green"};
    private static final int[] COLORS={0xFF9B5CFF,0xFF579BFF,0xFF43D6D0,0xFFFF70B7,0xFFFF6868,0xFF71D69A};
    private int left,top,width,height,tab,scroll;
    private String selectedId="";
    private boolean settingsView,listening,friendInput;
    private String friendName="";
    public MuhaMenuScreen(){super(class_2561.method_43470("Muha Client"));}
    @Override protected void method_25426(){
        width=Math.min(660,Math.max(420,field_22789-28));
        height=Math.min(410,Math.max(280,field_22790-28));
        left=(field_22789-width)/2;top=(field_22790-height)/2;scroll=0;
    }
    private int accent(){return MuhaModules.accentColor();}
    private void fill(class_332 g,int x,int y,int w,int h,int c){g.method_25294(x,y,x+w,y+h,c);}
    private void txt(class_332 g,String s,int x,int y,int c){g.method_51433(field_22793,s,x,y,c,false);}
    private void rounded(class_332 g,int x,int y,int w,int h,int c){
        if(w<4||h<4)return;
        fill(g,x+9,y,w-18,h,c);fill(g,x,y+9,w,h-18,c);
        fill(g,x+3,y+2,w-6,5,c);fill(g,x+3,y+h-7,w-6,5,c);
        fill(g,x+6,y+1,w-12,1,c);fill(g,x+6,y+h-2,w-12,1,c);
    }
    @Override public void method_25394(class_332 g,int mx,int my,float delta){
        fill(g,0,0,field_22789,field_22790,0x99030810);
        rounded(g,left+4,top+5,width,height,0xB8000000);
        rounded(g,left,top,width,height,0xF20D0E13);
        // Compact Pulse-style header and left icon rail
        fill(g,left+1,top+1,width-2,2,accent());
        txt(g,"MUHA CLIENT",left+58,top+19,0xFFF3F3F7);
        txt(g,"1.21.11",left+width-68,top+19,0xFF777985);
        int railX=left+12,railY=top+82;
        rounded(g,railX,railY,34,height-142,0xFF17191F);
        String[] railIcons={"◈","▦","⌘"};
        for(int i=0;i<railIcons.length;i++){
            int iy=railY+12+i*43;
            if(tab==i)rounded(g,railX+4,iy-5,26,29,0xFF34323D);
            txt(g,railIcons[i],railX+11,iy+3,tab==i?accent():0xFF96949F);
        }
        int tabY=top+39,tabW=76,tabGap=8,tabX=left+58;
        for(int i=0;i<TABS.length;i++){
            int x=tabX+i*(tabW+tabGap);boolean active=i==tab;
            if(active)rounded(g,x,tabY,tabW,25,0xFF34323D);
            txt(g,TABS[i],x+12,tabY+8,active?0xFFF7F4FC:0xFF85848F);
        }
        // Theme color selector
        int colorX=left+width-116;
        for(int i=0;i<COLOR_NAMES.length;i++){
            int x=colorX+i*15;
            fill(g,x,top+47,9,9,COLORS[i]);
            if(MuhaModules.accentName().equals(COLOR_NAMES[i]))fill(g,x-1,top+44,11,1,0xFFFFFFFF);
        }
        fill(g,left+56,top+73,width-74,1,0xFF292A32);
        if(settingsView){if(tab<2)drawModules(g,mx,my);drawSettings(g,mx,my);}
        else if(tab<2)drawModules(g,mx,my);
        else drawUtilities(g,mx,my);
        if(friendInput)drawFriendDialog(g,mx,my);
        fill(g,left+18,top+height-50,width-36,1,0xFF292A32);
        txt(g,listening?"НАЖМИ КЛАВИШУ  ·  ESC ОТМЕНА":(settingsView?"НАСТРОЙКИ МОДУЛЯ  ·  ПКМ НАЗАД":"RIGHT SHIFT — ЗАКРЫТЬ  ·  ПКМ — НАСТРОЙКИ"),
            left+22,top+height-22,listening?0xFFFFD16A:0xFF777985);
    }
    private void drawModules(class_332 g,int mx,int my){
        int x0=left+58,y0=top+87,gap=8;
        int moduleArea=settingsView?width-266:width-78;
        int colW=Math.max(112,(moduleArea-12)/2),rowH=39,visible=Math.max(1,(height-139)/rowH);
        int[] counts=new int[2];int[] shown={0,0};
        for(int i=0;i<IDS.length;i++)if(TAB[i]==tab)counts[i%2]++;
        for(int i=0;i<IDS.length;i++){
            if(TAB[i]!=tab)continue;
            int col=shown[0]%2; // visual order alternates left/right
            int row=shown[0]/2;
            shown[0]++;
            if(row<scroll||row>=scroll+visible)continue;
            int x=x0+col*(colW+gap),y=y0+(row-scroll)*rowH;
            boolean on=MuhaModules.enabled(IDS[i]);
            boolean hover=mx>=x&&mx<=x+colW&&my>=y&&my<=y+33;
            rounded(g,x,y,colW,33,hover?0xFF292A32:0xFF202127);
            txt(g,NAMES[i],x+9,y+6,on?0xFFF5F3F8:0xFFE0DFE5);
            txt(g,MuhaModules.bindName(IDS[i]),x+9,y+20,0xFF777985);
            int sx=x+colW-36,sy=y+9;
            rounded(g,sx,sy,27,14,on?accent():0xFF44454E);
            rounded(g,on?sx+15:sx+2,sy+2,10,10,0xFFF4F3F7);
        }
        if(counts[0]+counts[1]==0)txt(g,"Здесь пока нет модулей",x0, y0+12,0xFF8A8993);
    }
    private void drawUtilities(class_332 g,int mx,int my){
        int x=left+20,y=top+94,w=width-40;
        rounded(g,x,y,w,67,0xFF202127);
        txt(g,"МЕТКИ",x+14,y+12,0xFFF0EFF4);
        txt(g,MuhaWaypoint.coordinates()+"  ·  "+MuhaWaypoint.status(),x+14,y+34,0xFF8B8995);
        action(g,x+w-313,y+20,48,"+",mx,my);
        action(g,x+w-262,y+20,48,"←",mx,my);
        action(g,x+w-211,y+20,48,"→",mx,my);
        action(g,x+w-160,y+20,48,"Ближ.",mx,my);
        action(g,x+w-109,y+20,48,"Вид",mx,my);
        action(g,x+w-58,y+20,48,"Уд.",mx,my);
        rounded(g,x,y+78,w,67,0xFF202127);
        txt(g,"ДРУЗЬЯ",x+14,y+90,0xFFF0EFF4);
        String friendLine=MuhaFriends.names().isEmpty()?MuhaFriends.status():String.join(", ",MuhaFriends.names());
        if(friendLine.length()>34)friendLine=friendLine.substring(0,31)+"...";
        txt(g,friendLine,x+14,y+112,0xFF8B8995);
        action(g,x+w-108,y+98,94,"Добавить",mx,my);
        rounded(g,x,y+156,w,67,0xFF202127);
        txt(g,"КОНФИГ",x+14,y+168,0xFFF0EFF4);
        txt(g,MuhaConfig.status(),x+14,y+190,0xFF8B8995);
        action(g,x+w-108,y+176,94,"Сохранить",mx,my);
    }
    private void drawFriendDialog(class_332 g,int mx,int my){
        int w=300,h=142,x=left+(width-w)/2,y=top+(height-h)/2;
        fill(g,0,0,field_22789,field_22790,0x99000000);
        rounded(g,x,y,w,h,0xFF17191F);
        txt(g,"ДОБАВИТЬ ДРУГА",x+16,y+17,accent());
        txt(g,"Введи точный ник игрока онлайн:",x+16,y+43,0xFFB7B5C0);
        rounded(g,x+14,y+59,w-28,28,0xFF292B35);
        txt(g,friendName.isEmpty()?"Ник игрока...":friendName+((System.currentTimeMillis()/500%2==0)?"_":""),x+23,y+69,friendName.isEmpty()?0xFF777985:0xFFF3F1F6);
        action(g,x+14,y+101,126,"Добавить",mx,my);
        action(g,x+160,y+101,126,"Отмена",mx,my);
    }
    private void drawSettings(class_332 g,int mx,int my){
        int i=indexOf(selectedId),x=left+width-196,w=180,y=top+87;
        if(i<0)return;
        rounded(g,x,y,w,Math.min(300,height-112),0xFF17191F);
        rounded(g,x+1,y+1,w-2,32,0xFF25232D);
        txt(g,"НАСТРОЙКИ",x+11,y+11,accent());
        txt(g,NAMES[i],x+11,y+43,0xFFF3F1F6);
        txt(g,DESC[i],x+11,y+61,0xFF92919B);
        rounded(g,x+8,y+82,w-16,40,0xFF202127);
        txt(g,"СОСТОЯНИЕ",x+16,y+89,0xFF85848F);
        txt(g,MuhaModules.enabled(selectedId)?"ВКЛЮЧЕНО":"ВЫКЛЮЧЕНО",x+16,y+105,MuhaModules.enabled(selectedId)?accent():0xFFB2B0B9);
        rounded(g,x+8,y+129,w-16,40,0xFF202127);
        txt(g,"КЛАВИША",x+16,y+136,0xFF85848F);
        txt(g,listening?"НАЖМИ КЛАВИШУ":MuhaModules.bindName(selectedId),x+16,y+152,listening?0xFFFFD16A:0xFFF0EFF4);
        action(g,x+8,y+176,w-16,"Изменить бинд",mx,my);
        action(g,x+8,y+206,w-16,"Сбросить бинд",mx,my);
        if(selectedId.equals("fullbright")){
            rounded(g,x+8,y+242,w-16,42,0xFF202127);
            txt(g,"ЯРКОСТЬ  "+MuhaModules.fullbrightLevel()+"%",x+16,y+250,0xFFF0EFF4);
            int bx=x+16,by=y+270,bw=w-32;
            rounded(g,bx,by,bw,5,0xFF454650);
            rounded(g,bx,by,Math.max(3,bw*MuhaModules.fullbrightLevel()/100),5,accent());
        }
        action(g,x+8,y+Math.min(292,height-130),w-16,"Назад",mx,my);
    }
    private void action(class_332 g,int x,int y,int w,String label,int mx,int my){
        rounded(g,x,y,w,25,mx>=x&&mx<=x+w&&my>=y&&my<=y+25?accent():0xFF34343D);
        txt(g,label,x+10,y+8,0xFFF5F4F8);
    }
    private int indexOf(String id){for(int i=0;i<IDS.length;i++)if(IDS[i].equals(id))return i;return -1;}
    @Override public boolean method_25402(class_11909 event,boolean doubleClick){
        double mx=event.comp_4798(),my=event.comp_4799();int button=event.method_74245();
        if(friendInput){
            if(button==0){
                int dw=300,dh=142,dx=left+(width-dw)/2,dy=top+(height-dh)/2;
                if(mx>=dx+14&&mx<=dx+140&&my>=dy+101&&my<=dy+126){
                    if(MuhaFriends.addByName(friendName)){friendName="";friendInput=false;}
                    return true;
                }
                if(mx>=dx+160&&mx<=dx+286&&my>=dy+101&&my<=dy+126){friendInput=false;friendName="";return true;}
            }
            return true;
        }
        if(!settingsView&&button==0&&my>=top+37&&my<=top+70){
            int start=left+58,tabW=76,gap=8,selected=(int)((mx-start)/(tabW+gap));
            if(selected>=0&&selected<TABS.length){tab=selected;scroll=0;return true;}
        }
        if(!settingsView&&button==0&&mx>=left+12&&mx<=left+46&&my>=top+82&&my<=top+height-60){
            int selected=(int)((my-(top+94))/43);
            if(selected>=0&&selected<TABS.length){tab=selected;scroll=0;return true;}
        }
        int x=left+24,w=width-48;
        if(settingsView){
            if(button==1){settingsView=false;listening=false;return true;}
            int sx=left+width-196+8;
            int panelX=left+width-196+8;
            int panelW=164;
            int backY=top+87+Math.min(292,height-130);
            if(button==0&&mx>=panelX&&mx<=panelX+panelW&&my>=backY&&my<=backY+25){settingsView=false;listening=false;return true;}
            if(button==0&&mx>=panelX&&mx<=panelX+panelW&&my>=top+87+82&&my<=top+87+122){MuhaModules.toggle(selectedId);return true;}
            if(button==0&&mx>=panelX&&mx<=panelX+panelW&&my>=top+87+176&&my<=top+87+201){listening=true;return true;}
            if(button==0&&mx>=panelX&&mx<=panelX+panelW&&my>=top+87+206&&my<=top+87+231){MuhaModules.setBind(selectedId,-1);return true;}
            if(button==0&&selectedId.equals("fullbright")&&mx>=panelX+8&&mx<=panelX+156&&my>=top+87+260&&my<=top+87+280){
                int p=(int)Math.round((mx-(panelX+8))*100.0/148.0);
                MuhaModules.setFullbrightLevel(Math.max(1,Math.min(100,p)));return true;
            }
            return true;
        }
        if(tab==2&&button==0){
            int y=top+94;
            if(my>=y&&my<=y+70){
                if(mx>=left+width-333&&mx<left+width-280)MuhaWaypoint.createAtPlayer();
                else if(mx>=left+width-282&&mx<left+width-229)MuhaWaypoint.previous();
                else if(mx>=left+width-231&&mx<left+width-178)MuhaWaypoint.next();
                else if(mx>=left+width-180&&mx<left+width-127)MuhaWaypoint.selectNearest();
                else if(mx>=left+width-129&&mx<left+width-76)MuhaWaypoint.toggleVisibility();
                else if(mx>=left+width-78&&mx<left+width-25)MuhaWaypoint.removeSelected();
                return true;
            }
            if(my>=y+78&&my<=y+148){if(mx>left+width-140){friendInput=true;friendName="";}return true;}
            if(my>=y+156&&my<=y+226){MuhaConfig.saveDefault();return true;}
        }
        if(tab<2&&(button==0||button==1)){
            int x0=left+58,y0=top+87,gap=8;
            int moduleArea=settingsView?width-266:width-78;
            int colW=Math.max(112,(moduleArea-12)/2),rowH=39;
            int visible=Math.max(1,(height-139)/rowH),n=0;
            for(int i=0;i<IDS.length;i++){
                if(TAB[i]!=tab)continue;
                int row=n/2,col=n%2;n++;
                if(row<scroll||row>=scroll+visible)continue;
                int xx=x0+col*(colW+gap),yy=y0+(row-scroll)*rowH;
                if(mx>=xx&&mx<=xx+colW&&my>=yy&&my<=yy+33){
                    if(button==1){selectedId=IDS[i];settingsView=true;listening=false;return true;}
                    MuhaModules.toggle(IDS[i]);return true;
                }
            }
        }
        return super.method_25402(event,doubleClick);
    }
    @Override public boolean method_25404(class_11908 event){
        int key=event.comp_4795();
        if(friendInput){
            if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){friendInput=false;friendName="";return true;}
            if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE&&!friendName.isEmpty()){friendName=friendName.substring(0,friendName.length()-1);return true;}
            if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER){if(MuhaFriends.addByName(friendName)){friendName="";friendInput=false;}return true;}
            return true;
        }
        if(listening){
            if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){listening=false;return true;}
            if(MuhaModules.setBind(selectedId,key))listening=false;
            return true;
        }
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE&&settingsView){settingsView=false;listening=false;return true;}
        return super.method_25404(event);
    }
    @Override public boolean method_25400(net.minecraft.class_11905 input){
        if(friendInput){
            int codepoint=input.comp_4793();
            if((codepoint>='a'&&codepoint<='z')||(codepoint>='A'&&codepoint<='Z')||(codepoint>='0'&&codepoint<='9')||codepoint=='_'){
                if(friendName.length()<16)friendName+=Character.toString(codepoint);
            }
            return true;
        }
        return super.method_25400(input);
    }
    @Override public boolean method_25401(double mx,double my,double horizontal,double vertical){
        if(!settingsView&&tab<2)scroll=Math.max(0,scroll-(int)Math.signum(vertical));
        return true;
    }
    @Override public boolean method_25421(){return false;}
}