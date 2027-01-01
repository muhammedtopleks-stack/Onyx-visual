package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/** Independently positioned HUD widgets. Press F8 to drag them with the mouse. */
public final class MuhaHud {
    private static net.minecraft.class_243 trailPosition;
    private static final java.util.ArrayDeque<TrailDot> TRAIL = new java.util.ArrayDeque<>();
    private static long particleLastUpdate;
    private static final float[] PARTICLE_X = new float[26];
    private static final float[] PARTICLE_Y = new float[26];
    private static final float[] PARTICLE_SPEED = new float[26];
    private static boolean particlesInitialized;
    private static long killEffectUntil;
    private static net.minecraft.class_1309 trackedKillTarget;
    private static boolean trackedTargetDeathHandled;
    private record TrailDot(float x, float y, long createdAt) {}
    private MuhaHud(){}
    public static void register(){
        HudElementRegistry.addLast(class_2960.method_60655("muha_client","info_hud"),(g,delta)->{
            class_310 c=class_310.method_1551();MuhaHudLayout.beginFrame();
            if(c.field_1724==null||(c.field_1690.field_1842&&!MuhaHudLayout.editing()))return;
            if(MuhaModules.enabled("hud_fps")){String t="FPS: "+c.method_47599();draw(c,g,"fps",t,0xFFFFFFFF,c.field_1772.method_1727(t),10);}
            if(MuhaModules.enabled("hud_ping")){var con=c.method_1562();var info=con==null?null:con.method_2871(c.field_1724.method_5667());String t=info==null?"PING: --":"PING: "+info.method_2959()+" ms";draw(c,g,"ping",t,0xFFFFFFFF,c.field_1772.method_1727(t),10);}
            if(MuhaModules.enabled("hud_coordinates")){var p=c.field_1724.method_73189();String t=String.format(java.util.Locale.ROOT,"XYZ: %.1f / %.1f / %.1f",p.field_1352,p.field_1351,p.field_1350);draw(c,g,"coordinates",t,0xFFFFFFFF,c.field_1772.method_1727(t),10);}
            if(MuhaModules.enabled("hud_clock")){String t="TIME: "+java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));draw(c,g,"clock",t,0xFFBFA0FF,c.field_1772.method_1727(t),10);}
            if(MuhaModules.enabled("hud_armor"))drawArmor(c,g);
            if(MuhaModules.enabled("hud_hotkeys"))drawHotkeys(c,g);
            if(MuhaModules.enabled("target_hud"))drawTargetHealth(c,g);
            if(MuhaModules.enabled("hud_potions"))drawPotions(c,g);
            if(MuhaModules.enabled("hud_cooldowns"))drawCooldowns(c,g,delta);
            if(MuhaModules.enabled("hud_crosshair")&&c.field_1755==null)drawCustomCrosshair(c,g);
            if(MuhaModules.enabled("hud_inventory"))drawInventory(c,g);
            if(MuhaModules.enabled("hud_music"))drawMusic(c,g);
            if(MuhaModules.enabled("hud_watermark"))drawWatermark(c,g);
            if(MuhaModules.jumpCirclesActive()&&!c.field_1724.method_24828())drawJumpCircles(c,g);
            if(MuhaModules.animationsActive())drawAnimations(c,g);
            if(MuhaModules.trailsActive())drawTrails(c,g);
            if(MuhaModules.worldParticlesActive())drawWorldParticles(c,g);
            if(MuhaModules.killEffectActive())drawKillEffect(c,g);
            if(MuhaWaypoint.exists()){String t=MuhaWaypoint.distanceText();draw(c,g,"waypoint",t,0xFFFFD66B,c.field_1772.method_1727(t),10);}
            if(MuhaModules.enabled("better_near")&&c.field_1687!=null)drawNear(c,g);
            if(MuhaHudLayout.editing())g.method_51433(c.field_1772,"HUD EDIT: перетаскивайте ЛКМ • F8 — выход",8,8,0xFFFFD66B,true);
        });
    }
    /** Compact target panel shown while the crosshair is on a living player or mob. */
    private static void drawTargetHealth(class_310 c,class_332 g){
        if(!(c.field_1765 instanceof net.minecraft.class_3966 hit))return;
        if(!(hit.method_17782() instanceof net.minecraft.class_1309 target))return;
        float health=Math.max(0.0F,target.method_6032());
        float max=Math.max(1.0F,target.method_6063());
        float ratio=Math.max(0.0F,Math.min(1.0F,health/max));
        String name=target.method_5477().getString();
        String hp=String.format(java.util.Locale.ROOT,"%.1f / %.1f HP",health,max);
        int nameW=c.field_1772.method_1727(name),hpW=c.field_1772.method_1727(hp);
        int width=Math.max(126,Math.max(nameW,hpW)+22),height=38;
        int x=(c.method_22683().method_4486()-width)/2;
        int y=c.method_22683().method_4502()/2+28;
        g.method_25294(x,y,x+width,y+height,0xD9161922);
        g.method_25294(x+1,y+1,x+width-1,y+height-1,0xB8202430);
        g.method_51433(c.field_1772,name,x+9,y+6,0xFFF4F2F8,true);
        g.method_51433(c.field_1772,hp,x+width-hpW-9,y+6,0xFFE5E1EC,true);
        int bx=x+9,by=y+23,bw=width-18;
        g.method_25294(bx,by,bx+bw,by+6,0xFF45434F);
        int barColor=ratio>0.6F?0xFF72D69A:ratio>0.3F?0xFFFFC45C:0xFFFF6969;
        if(ratio>0.0F)g.method_25294(bx,by,bx+Math.max(1,Math.round(bw*ratio)),by+6,barColor);
    }
    /** Compact armor HUD with the actual armor item icons and durability, instead of text labels. */
    private static void drawArmor(class_310 c,class_332 g){
        net.minecraft.class_1799[] items={
            c.field_1724.method_6118(net.minecraft.class_1304.field_6166),
            c.field_1724.method_6118(net.minecraft.class_1304.field_6172),
            c.field_1724.method_6118(net.minecraft.class_1304.field_6174),
            c.field_1724.method_6118(net.minecraft.class_1304.field_6169)
        };
        int x=MuhaHudLayout.x("armor"),y=MuhaHudLayout.y("armor");
        int width=58,height=62;
        g.method_25294(x-3,y-3,x+width+3,y+height+3,0x99101825);
        g.method_25294(x-2,y-2,x+width+2,y+12,0xB8202430);
        g.method_51433(c.field_1772,"ARMOR",x+4,y,0xFFBFA0FF,true);
        for(int i=0;i<items.length;i++){
            var stack=items[i];
            int yy=y+15+i*11;
            g.method_25294(x+3,yy-2,x+17,yy+11,0x662B3040);
            if(!stack.method_7960())g.method_51427(stack,x+2,yy-3);
            int max=stack.method_7936();
            int damage=stack.method_7919();
            String pct=max<=0?"--":Math.max(0,100-damage*100/max)+"%";
            int color=max<=0?0xFF8993A4:(damage*100/max>=70?0xFFFF7777:damage*100/max>=35?0xFFFFD36A:0xFF8BE0A1);
            g.method_51433(c.field_1772,pct,x+25,yy,stack.method_7960()?0xFF8993A4:color,true);
        }
        MuhaHudLayout.bounds("armor",width+6,height+6);
        if(MuhaHudLayout.editing())g.method_25294(x-4,y-4,x+width+4,y+height+4,0x665C3C91);
    }
    private static void draw(class_310 c,class_332 g,String id,String t,int color,int width,int height){int x=MuhaHudLayout.x(id),y=MuhaHudLayout.y(id);MuhaHudLayout.bounds(id,width+4,height+4);if(MuhaHudLayout.editing())g.method_25294(x-2,y-2,x+width+2,y+height+2,0x995C3C91);g.method_51433(c.field_1772,t,x,y,color,true);}
    private static void drawHotkeys(class_310 c,class_332 g){int x=MuhaHudLayout.x("hotkeys"),y=MuhaHudLayout.y("hotkeys");long w=c.method_22683().method_4490();drawKey(g,c,w,"W",GLFW.GLFW_KEY_W,x+26,y);drawKey(g,c,w,"A",GLFW.GLFW_KEY_A,x,y+26);drawKey(g,c,w,"S",GLFW.GLFW_KEY_S,x+26,y+26);drawKey(g,c,w,"D",GLFW.GLFW_KEY_D,x+52,y+26);drawKey(g,c,w,"JUMP",GLFW.GLFW_KEY_SPACE,x,y+52);drawKey(g,c,w,"SHIFT",GLFW.GLFW_KEY_LEFT_SHIFT,x+40,y+52);drawKey(g,c,w,"CTRL",GLFW.GLFW_KEY_LEFT_CONTROL,x+80,y+52);MuhaHudLayout.bounds("hotkeys",126,74);if(MuhaHudLayout.editing())g.method_25294(x-2,y-2,x+128,y+76,0x995C3C91);}
    private static void drawKey(class_332 g,class_310 c,long w,String label,int key,int x,int y){boolean pressed=GLFW.glfwGetKey(w,key)==GLFW.GLFW_PRESS;int width=label.length()>2?label.length()*6+10:22;g.method_25294(x,y,x+width,y+20,pressed?0xFFE0C8FF:0xFF59657A);g.method_25294(x+1,y+1,x+width-1,y+19,pressed?0xFF7046B8:0xCC202939);int tw=c.field_1772.method_1727(label);g.method_51433(c.field_1772,label,x+(width-tw)/2,y+6,0xFFFFFFFF,true);}
    private static void drawNear(class_310 c,class_332 g){List<net.minecraft.class_742> near=new ArrayList<>();for(var p:c.field_1687.method_18456()){if(p==c.field_1724||!p.method_5805()||p.method_5767())continue;if(c.field_1724.method_5739(p)<=64.0f&&c.field_1724.method_6057(p))near.add(p);}near.sort(Comparator.comparingDouble(c.field_1724::method_5739));int x=MuhaHudLayout.x("near"),y=MuhaHudLayout.y("near"),width=c.field_1772.method_1727("BETTER NEAR");g.method_51433(c.field_1772,"BETTER NEAR",x,y,0xFFB98BFF,true);y+=12;int shown=0;for(var p:near){if(shown++>=5)break;String line=(MuhaFriends.isFriend(p.method_5667())?"★ ":"")+p.method_5477().getString()+"  "+Math.round(c.field_1724.method_5739(p))+"m";g.method_51433(c.field_1772,line,x,y,0xFFFFFFFF,true);width=Math.max(width,c.field_1772.method_1727(line));y+=11;}if(near.isEmpty()){String e="Никого рядом";g.method_51433(c.field_1772,e,x,y,0xFF9BA7BB,true);width=Math.max(width,c.field_1772.method_1727(e));y+=11;}MuhaHudLayout.bounds("near",width+4,y-MuhaHudLayout.y("near")+2);if(MuhaHudLayout.editing())g.method_25294(x-2,MuhaHudLayout.y("near")-2,x+width+2,y+2,0x995C3C91);}

    private static void drawJumpCircles(class_310 c,class_332 g){
        int cx=c.method_22683().method_4486()/2,cy=c.method_22683().method_4502()/2+42;
        double phase=(System.nanoTime()/1_000_000_000.0)*3.2;
        int color=MuhaModules.accentColor();
        for(int ring=0;ring<2;ring++){
            double radius=12+ring*8+Math.sin(phase+ring)*2.5;
            for(int i=0;i<40;i++){
                double a=(Math.PI*2*i/40.0)+phase*(ring==0?1:-0.65);
                int x=cx+(int)Math.round(Math.cos(a)*radius);
                int y=cy+(int)Math.round(Math.sin(a)*radius*0.48);
                g.method_25294(x,y,x+2,y+2,(color&0x00FFFFFF)|0xCC000000);
            }
        }
    }


    private static void drawAnimations(class_310 c,class_332 g){
        double pulse=(Math.sin(System.nanoTime()/260_000_000.0)+1.0)*0.5;
        int alpha=100+(int)(130*pulse);
        int color=(alpha<<24)|(MuhaModules.accentColor()&0x00FFFFFF);
        int cx=c.method_22683().method_4486()/2;
        g.method_25294(cx-34,8,cx+34,10,color);
    }
    private static void drawTrails(class_310 c,class_332 g){
        long now=System.nanoTime();
        net.minecraft.class_243 pos=c.field_1724.method_73189();
        if(trailPosition==null){trailPosition=pos;return;}
        double dx=pos.field_1352-trailPosition.field_1352;
        double dz=pos.field_1350-trailPosition.field_1350;
        trailPosition=pos;
        int cx=c.method_22683().method_4486()/2,cy=c.method_22683().method_4502()/2+58;
        // Store movement samples so the trail persists and fades instead of flashing for one frame.
        if((dx*dx+dz*dz)>0.000004){
            float sx=(float)Math.max(-90,Math.min(90,-dx*34.0));
            float sy=(float)Math.max(-60,Math.min(60,dz*24.0));
            TRAIL.addFirst(new TrailDot(cx+sx,cy+sy,now));
        }
        while(!TRAIL.isEmpty()&&(now-TRAIL.peekLast().createdAt())>850_000_000L)TRAIL.removeLast();
        while(TRAIL.size()>28)TRAIL.removeLast();
        int color=MuhaModules.accentColor();
        for(TrailDot dot:TRAIL){
            float age=Math.min(1.0F,(now-dot.createdAt())/850_000_000.0F);
            int alpha=Math.max(0,(int)(190*(1.0F-age)));
            int size=2+(int)(2*(1.0F-age));
            g.method_25294((int)dot.x(),(int)dot.y(),(int)dot.x()+size,(int)dot.y()+size,(alpha<<24)|(color&0x00FFFFFF));
        }
    }
    private static void drawWorldParticles(class_310 c,class_332 g){
        long now=System.nanoTime();
        if(!particlesInitialized){
            for(int i=0;i<PARTICLE_X.length;i++){
                PARTICLE_X[i]=(float)(((i*37)%97)/97.0);
                PARTICLE_Y[i]=(float)(((i*61+13)%89)/89.0);
                PARTICLE_SPEED[i]=0.000018F+(i%5)*0.000006F;
            }
            particlesInitialized=true;
            particleLastUpdate=now;
        }
        float dt=Math.min(0.05F,Math.max(0.0F,(now-particleLastUpdate)/1_000_000_000.0F));
        particleLastUpdate=now;
        int sw=c.method_22683().method_4486(),sh=c.method_22683().method_4502();
        int color=MuhaModules.accentColor();
        for(int i=0;i<PARTICLE_X.length;i++){
            PARTICLE_Y[i]-=PARTICLE_SPEED[i]*dt*60.0F;
            PARTICLE_X[i]+=(float)Math.sin(now/1_200_000_000.0+i*1.7)*dt*0.012F;
            if(PARTICLE_Y[i]<0.015F){PARTICLE_Y[i]=0.985F;PARTICLE_X[i]=(float)(((i*29+17)%97)/97.0);}
            if(PARTICLE_X[i]<0.01F)PARTICLE_X[i]=0.99F;
            if(PARTICLE_X[i]>0.99F)PARTICLE_X[i]=0.01F;
            int x=(int)(PARTICLE_X[i]*Math.max(1,sw-4));
            int y=(int)(PARTICLE_Y[i]*Math.max(1,sh-4));
            int alpha=75+(i*17%115);
            int size=i%7==0?3:2;
            g.method_25294(x,y,x+size,y+size,(alpha<<24)|(color&0x00FFFFFF));
        }
    }
    private static void drawKillEffect(class_310 c,class_332 g){
        net.minecraft.class_1309 current=null;
        if(c.field_1765 instanceof net.minecraft.class_3966 hit && hit.method_17782() instanceof net.minecraft.class_1309 target)current=target;
        if(trackedKillTarget!=null&&!trackedTargetDeathHandled
                &&(trackedKillTarget.method_6032()<=0.0F||!trackedKillTarget.method_5805())){
            killEffectUntil=System.nanoTime()+900_000_000L;
            trackedTargetDeathHandled=true;
        }
        if(current!=null){
            if(trackedKillTarget!=current){
                trackedKillTarget=current;
                trackedTargetDeathHandled=false;
            }
            if(!trackedTargetDeathHandled
                    &&(current.method_6032()<=0.0F||!current.method_5805())){
                killEffectUntil=System.nanoTime()+900_000_000L;
                trackedTargetDeathHandled=true;
            }
        }else if(trackedKillTarget==null||trackedKillTarget.method_6032()>0.0F&&trackedKillTarget.method_5805()){
            trackedKillTarget=null;
            trackedTargetDeathHandled=false;
        }
        long remaining=killEffectUntil-System.nanoTime();
        if(remaining<=0)return;
        double progress=1.0-remaining/900_000_000.0;
        int cx=c.method_22683().method_4486()/2,cy=c.method_22683().method_4502()/2;
        int radius=8+(int)(progress*42),color=MuhaModules.accentColor();
        int alpha=(int)(220*(1.0-progress));
        for(int i=0;i<48;i++){
            double a=Math.PI*2*i/48.0;
            int x=cx+(int)Math.round(Math.cos(a)*radius),y=cy+(int)Math.round(Math.sin(a)*radius);
            g.method_25294(x,y,x+3,y+3,(alpha<<24)|(color&0x00FFFFFF));
        }
    }


    private static void drawCooldowns(class_310 c,class_332 g,float tickDelta){
        int x=MuhaHudLayout.x("cooldowns"),y=MuhaHudLayout.y("cooldowns");
        g.method_51433(c.field_1772,"COOLDOWNS",x,y,MuhaModules.accentColor(),true);
        y+=13;int shown=0,width=c.field_1772.method_1727("COOLDOWNS");
        var manager=c.field_1724.method_7357();
        for(int slot=0;slot<9;slot++){
            var stack=c.field_1724.field_7514.method_5438(slot);
            if(stack.method_7960()||!manager.method_7904(stack))continue;
            float remaining=Math.max(0.0F,Math.min(1.0F,manager.method_7905(stack,tickDelta)));
            String label=stack.method_7964().getString()+"  "+Math.round(remaining*100.0F)+"%";
            g.method_51427(stack,x,y-2);
            g.method_51433(c.field_1772,label,x+20,y+2,0xFFFFFFFF,true);
            width=Math.max(width,20+c.field_1772.method_1727(label));
            int barW=Math.max(12,c.field_1772.method_1727(label));
            g.method_25294(x+20,y+12,x+20+barW,y+14,0xFF35313F);
            g.method_25294(x+20,y+12,x+20+Math.max(1,Math.round(barW*remaining)),y+14,MuhaModules.accentColor());
            y+=20;shown++;
        }
        if(shown==0){String none="Нет активных";g.method_51433(c.field_1772,none,x,y,0xFF9BA7BB,true);y+=11;width=Math.max(width,c.field_1772.method_1727(none));}
        MuhaHudLayout.bounds("cooldowns",width+4,y-MuhaHudLayout.y("cooldowns")+2);
    }

    private static void drawCustomCrosshair(class_310 c,class_332 g){
        int cx=c.method_22683().method_4486()/2,cy=c.method_22683().method_4502()/2;
        int color=MuhaModules.accentColor();
        g.method_25294(cx-7,cy-1,cx-3,cy+1,0xCC101018);
        g.method_25294(cx+3,cy-1,cx+7,cy+1,0xCC101018);
        g.method_25294(cx-1,cy-7,cx+1,cy-3,0xCC101018);
        g.method_25294(cx-1,cy+3,cx+1,cy+7,0xCC101018);
        g.method_25294(cx-6,cy,cx-3,cy+1,color);
        g.method_25294(cx+3,cy,cx+6,cy+1,color);
        g.method_25294(cx,cy-6,cx+1,cy-3,color);
        g.method_25294(cx,cy+3,cx+1,cy+6,color);
    }

    private static void drawInventory(class_310 c,class_332 g){
        int x=MuhaHudLayout.x("inventory"),y=MuhaHudLayout.y("inventory");
        int cell=18,gap=2,width=9*(cell+gap)+4,height=3*(cell+gap)+22;
        g.method_25294(x-4,y-4,x+width,y+height,0xCC10151F);
        g.method_25294(x-3,y-3,x+width-1,y+15,0xFF25232D);
        g.method_51433(c.field_1772,"INVENTORY",x+3,y,MuhaModules.accentColor(),true);
        for(int slot=0;slot<27;slot++){
            int col=slot%9,row=slot/9;
            int sx=x+col*(cell+gap),sy=y+18+row*(cell+gap);
            g.method_25294(sx,sy,sx+cell,sy+cell,0xFF303541);
            g.method_25294(sx+1,sy+1,sx+cell-1,sy+cell-1,0xFF1C222D);
            var stack=c.field_1724.field_7514.method_5438(slot+9);
            if(!stack.method_7960()){
                g.method_51427(stack,sx+1,sy+1);
                if(stack.method_7947()>1){
                    String count=Integer.toString(stack.method_7947());
                    g.method_51433(c.field_1772,count,sx+cell-c.field_1772.method_1727(count)-1,sy+cell-8,0xFFFFFFFF,true);
                }
            }
        }
        MuhaHudLayout.bounds("inventory",width+4,height+4);
    }

    private static void drawMusic(class_310 c,class_332 g){
        String key=c.method_1538().method_71934();
        String track="Нет музыки";
        if(key!=null&&!key.isBlank()){
            int dot=key.lastIndexOf('.');
            track=(dot>=0?key.substring(dot+1):key).replace('_',' ');
            if(!track.isEmpty())track=track.substring(0,1).toUpperCase(java.util.Locale.ROOT)+track.substring(1);
        }
        int x=MuhaHudLayout.x("music"),y=MuhaHudLayout.y("music");
        int width=c.field_1772.method_1727(track)+50;
        g.method_25294(x-5,y-4,x+width,y+15,0xCC10151F);
        g.method_51433(c.field_1772,"MUSIC",x,y,MuhaModules.accentColor(),true);
        g.method_51433(c.field_1772,track,x+42,y,0xFFF1EFF6,true);
        MuhaHudLayout.bounds("music",width+2,20);
    }

    private static void drawWatermark(class_310 c,class_332 g){
        String label="MUHA CLIENT  •  0.2.21";
        int x=MuhaHudLayout.x("watermark"),y=MuhaHudLayout.y("watermark");
        int width=c.field_1772.method_1727(label)+12;
        g.method_25294(x-5,y-4,x+width,y+15,0xCC10151F);
        g.method_25294(x-5,y-4,x+width,y-2,MuhaModules.accentColor());
        g.method_51433(c.field_1772,label,x,y,0xFFF3F1F7,true);
        MuhaHudLayout.bounds("watermark",width+2,20);
    }

    private static void drawPotions(class_310 c,class_332 g){
        int x=MuhaHudLayout.x("potions"),y=MuhaHudLayout.y("potions"),w=0;
        g.method_51433(c.field_1772,"POTIONS",x,y,0xFFBFA0FF,true);y+=12;
        int count=0;
        for(var effect:c.field_1724.method_6026()){
            if(count++>=8)break;
            String name=effect.method_5579().method_55840().toString();
            int ticks=effect.method_5584();
            String time=String.format(java.util.Locale.ROOT,"%d:%02d",ticks/1200,(ticks/20)%60);
            String line=name+"  "+time;
            g.method_51433(c.field_1772,line,x,y,0xFFFFFFFF,true);
            w=Math.max(w,c.field_1772.method_1727(line));y+=11;
        }
        if(count==0){g.method_51433(c.field_1772,"Нет эффектов",x,y,0xFF9BA7BB,true);y+=11;}
        MuhaHudLayout.bounds("potions",Math.max(w,c.field_1772.method_1727("POTIONS"))+4,y-MuhaHudLayout.y("potions")+2);
    }









}
