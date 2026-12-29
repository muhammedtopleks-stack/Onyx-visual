package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MuhaMenuScreen extends Screen {
    private static final String[] CATEGORIES = {"Visuals", "HUD", "Utils", "Markers", "Friends", "Configs"};
    private final List<Module> modules = new ArrayList<>();
    private EditBox search;
    private int left, top, panelWidth, panelHeight, scroll;
    private String category = "Visuals";
    private String hoveredDescription = "Выберите функцию или наведите на неё курсор.";

    private record Module(String id, String name, String description, String category, boolean ready) {}

    public MuhaMenuScreen() {
        super(Component.literal("Muha Client"));
        add("fullbright","Fullbright","Делает игровой мир ярче.","Visuals",true);
        add("zoom","Zoom","Приближает изображение камеры.","Visuals",true);
        add("no_view_bobbing","No View Bobbing","Отключает покачивание камеры при ходьбе.","Visuals",true);
        add("animations","Animations","Плавные анимации чата, Tab, хотбара и камеры.","Visuals",false);
        add("aspect_ratio","AspectRatio","Настройка соотношения сторон изображения.","Visuals",false);
        add("block_overlay","BlockOverlay","Настройка обводки блока под прицелом.","Visuals",false);
        add("china_hat","ChinaHat","Декоративная шляпа над собственным персонажем.","Visuals",false);
        add("chunk_animator","ChunkAnimator","Плавное появление загружаемых чанков.","Visuals",false);
        add("cooldown_visualizer","CooldownVisualizer","Визуальная индикация времени перезарядки предметов.","Visuals",false);
        add("crosshair","Crosshair","Настройка формы и цвета прицела.","Visuals",false);
        add("crystal_color","CrystalColor","Настройка цвета кристаллов Энда.","Visuals",false);
        add("custom_hand","CustomHand","Настройка положения и размера рук.","Visuals",false);
        add("custom_world","CustomWorld","Настройка визуального времени суток, неба и тумана.","Visuals",false);
        add("hit_sounds","HitSounds","Звуковой эффект для локальных игровых событий.","Visuals",false);
        add("item_physics","ItemPhysics","Изменяет отображение выпавших предметов.","Visuals",false);
        add("jump_circles","JumpCircles","Декоративные круги при прыжке.","Visuals",false);
        add("no_fog","NoFog","Отключает визуальный туман.","Visuals",false);
        add("render_tweaks","RenderTweaks","Настройки отображения дождя, огня и тряски камеры.","Visuals",false);
        add("self_name","SelfName","Показывает собственный ник в режиме от третьего лица.","Visuals",false);
        add("trails","Trails","Декоративный след за собственным персонажем.","Visuals",false);

        add("armor_hud","ArmorHUD","Показывает надетую броню и её прочность.","HUD",false);
        add("cooldowns","Cooldowns","Показывает оставшееся время перезарядки предметов.","HUD",false);
        add("hotkeys","Hotkeys","Показывает включённые функции и назначенные клавиши.","HUD",false);
        add("inventory","Inventory","Показывает миниатюру собственного инвентаря.","HUD",false);
        add("music","Music","Панель управления поддерживаемым музыкальным плеером.","HUD",false);
        add("potions","Potions","Показывает активные эффекты и время их действия.","HUD",false);
        add("watermark","Watermark","Показывает имя клиента, FPS, пинг и координаты.","HUD",false);

        add("auto_sprint","AutoSprint","Автоматически включает обычный игровой бег.","Utils",false);
        add("helper","Helper","Локальные подсказки и инструменты для чата.","Utils",false);
        add("mouse_tweaks","MouseTweaks","Удобное перемещение предметов в инвентаре.","Utils",false);
        add("pvp_safe","PvPSafe","Предупреждает перед отправкой выбранных команд в бою.","Utils",false);

        add("waypoints","Waypoints","Создание, редактирование и удаление личных точек на карте.","Markers",false);
        add("friends_list","Список друзей","Локальный список друзей с ручным добавлением ников.","Friends",false);
        add("gui_settings","Настройки меню","Масштаб, акцентный цвет и звуки интерфейса.","Configs",false);
        add("profiles","Профили","Сохранение и загрузка локальных профилей настроек.","Configs",false);
    }

    private void add(String id, String name, String description, String category, boolean ready) {
        modules.add(new Module(id, name, description, category, ready));
    }

    @Override protected void init() {
        panelWidth = Math.min(940, width - 24);
        panelHeight = Math.min(560, height - 24);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        search = new EditBox(font, left + 198, top + 58, panelWidth - 220, 28, Component.literal("Поиск"));
        search.setHint(Component.literal("Поиск функций..."));
        addRenderableWidget(search);
        scroll = 0;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0,0,width,height,0xB8000000);
        g.fill(left,top,left+panelWidth,top+panelHeight,0xFF0D1018);
        g.fill(left,top,left+178,top+panelHeight,0xFF111622);
        g.fill(left,top,left+panelWidth,top+46,0xFF171D2A);
        g.fill(left+1,top+45,left+panelWidth-1,top+47,0xFF713BDB);
        g.drawString(font,"MUHA CLIENT",left+18,top+16,0xFFF5F1FF,false);
        g.drawString(font,"FABRIC  •  VISUAL CLIENT",left+154,top+18,0xFF9A91B2,false);
        g.drawString(font,"РАЗДЕЛЫ",left+18,top+62,0xFFB77CFF,false);

        for (int i=0;i<CATEGORIES.length;i++) {
            int y=top+88+i*42;
            boolean selected=category.equals(CATEGORIES[i]);
            g.fill(left+12,y,left+166,y+34,selected?0xFF39235F:0xFF1A2231);
            g.drawString(font,CATEGORIES[i],left+24,y+12,selected?0xFFFFFFFF:0xFFB8C0D0,false);
        }

        int cx=left+196, cy=top+100, cw=panelWidth-218;
        g.drawString(font,category,cx,top+94,0xFFB77CFF,false);
        g.fill(cx,cy,cx+cw,top+panelHeight-48,0xFF121824);
        List<Module> visible=new ArrayList<>();
        String q=search==null?"":search.getValue().toLowerCase(Locale.ROOT).trim();
        for(Module m:modules) if(m.category.equals(category) && (q.isEmpty() || (m.name+" "+m.description).toLowerCase(Locale.ROOT).contains(q))) visible.add(m);
        int rowY=cy+10;
        int rowH=38;
        int maxRows=Math.max(1,(panelHeight-174)/rowH);
        int maxScroll=Math.max(0,visible.size()-maxRows);
        scroll=Math.min(scroll,maxScroll);
        hoveredDescription="Выберите функцию или наведите на неё курсор.";
        for(int i=scroll;i<visible.size() && i<scroll+maxRows;i++) {
            Module m=visible.get(i);
            int y=rowY+(i-scroll)*rowH;
            boolean hover=mouseX>=cx+8 && mouseX<=cx+cw-8 && mouseY>=y && mouseY<=y+32;
            g.fill(cx+8,y,cx+cw-8,y+32,hover?0xFF283348:0xFF1B2432);
            String state=m.ready?(MuhaModules.enabled(m.id)?"ВКЛ":"ВЫКЛ"):"СКОРО";
            int color=m.ready?(MuhaModules.enabled(m.id)?0xFF75D6A0:0xFF9BA7BB):0xFF777F90;
            g.drawString(font,m.name,cx+18,y+11,0xFFE8EAF2,false);
            g.drawString(font,state,cx+cw-62,y+11,color,false);
            if(hover) hoveredDescription=m.description+(m.ready?"":"  •  Ещё не реализовано");
        }
        g.drawString(font,hoveredDescription,cx,top+panelHeight-34,0xFF9BA7BB,false);
        g.drawString(font,"ЛКМ — переключить доступную функцию  •  Колесо — прокрутка",cx,top+panelHeight-18,0xFF737F94,false);
        super.render(g,mouseX,mouseY,delta);
        if(mouseX>=left+panelWidth-34 && mouseY>=top+8 && mouseY<=top+38)
            g.drawString(font,"Закрыть",mouseX-48,mouseY+14,0xFFFFFFFF,false);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if(button==0) {
            if(mouseX>=left+panelWidth-40 && mouseY>=top+6 && mouseY<=top+42) { onClose(); return true; }
            if(mouseX>=left+12 && mouseX<=left+166) {
                for(int i=0;i<CATEGORIES.length;i++) {
                    int y=top+88+i*42;
                    if(mouseY>=y && mouseY<=y+34) { category=CATEGORIES[i]; scroll=0; return true; }
                }
            }
            int cx=left+196, cy=top+110, cw=panelWidth-218;
            if(mouseX>=cx+8 && mouseX<=cx+cw-8) {
                List<Module> visible=new ArrayList<>();
                String q=search.getValue().toLowerCase(Locale.ROOT).trim();
                for(Module m:modules) if(m.category.equals(category) && (q.isEmpty() || (m.name+" "+m.description).toLowerCase(Locale.ROOT).contains(q))) visible.add(m);
                int rowH=38, maxRows=Math.max(1,(panelHeight-174)/rowH);
                int index=scroll+(int)((mouseY-(cy+10))/rowH);
                if(mouseY>=cy+10 && index>=0 && index<visible.size() && index<scroll+maxRows) {
                    Module m=visible.get(index);
                    if(m.ready) MuhaModules.toggle(m.id);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount) {
        scroll=Math.max(0,scroll-(int)Math.signum(verticalAmount));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
