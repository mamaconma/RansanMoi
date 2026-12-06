package com.snakearcade.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGameView extends View {
    private final Paint p=new Paint(3);private final SharedPreferences prefs;private final Random rng=new Random(22);
    private int x=20,z=12,y=0,hp=10,maxHp=20,exp=0,water=100,newItems=0,block=1;private boolean bag=false;
    private final ArrayList<int[]> apples=new ArrayList<>();private final RectF[] controls=new RectF[10];
    private final Runnable autosave=new Runnable(){public void run(){saveNow(true);postDelayed(this,60000);}};
    public SnakeGameView(Context c){super(c);prefs=c.getSharedPreferences("snake-v22",0);load();for(int i=0;i<40;i++)apples.add(new int[]{rng.nextInt(40),rng.nextInt(24)});postDelayed(autosave,60000);setFocusable(true);}
    private void load(){x=prefs.getInt("x",20);z=prefs.getInt("z",12);y=prefs.getInt("y",0);hp=prefs.getInt("hp",10);exp=prefs.getInt("exp",0);water=prefs.getInt("water",100);block=prefs.getInt("block",1);}
    public void saveNow(boolean auto){prefs.edit().putInt("x",x).putInt("z",z).putInt("y",y).putInt("hp",hp).putInt("exp",exp).putInt("water",water).putInt("block",block).apply();
        File root=getContext().getExternalFilesDir(null);if(root==null)return;File dir=new File(root,auto?"Auto Save":"Save"),data=new File(root,"Data");dir.mkdirs();data.mkdirs();
        String json="{\"version\":22,\"x\":"+x+",\"z\":"+z+",\"y\":"+y+",\"hp\":"+hp+",\"exp\":"+exp+",\"water\":"+water+",\"block\":"+block+"}";
        try(FileOutputStream out=new FileOutputStream(new File(dir,"android-save.json"))){out.write(json.getBytes(StandardCharsets.UTF_8));}catch(Exception ignored){}
    }
    private void txt(Canvas c,String s,float x,float y,float size,int color){p.setTextSize(size);p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);}
    private void button(Canvas c,int i,String label,float l,float t,float r,float b){controls[i]=new RectF(l,t,r,b);p.setColor(Color.rgb(54,91,76));c.drawRoundRect(controls[i],10,10,p);txt(c,label,l+8,(t+b)/2+6,16,Color.WHITE);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(Color.rgb(17,42,37));float cell=Math.min((getWidth()-250)/40f,(getHeight()-80)/24f),ox=18,oy=48;
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(Color.rgb(50,82,71));for(int i=0;i<=40;i++)c.drawLine(ox+i*cell,oy,ox+i*cell,oy+24*cell,p);for(int i=0;i<=24;i++)c.drawLine(ox,oy+i*cell,ox+40*cell,oy+i*cell,p);p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(224,72,65));for(int[]a:apples)c.drawCircle(ox+(a[0]+.5f)*cell,oy+(a[1]+.5f)*cell,cell*.28f,p);
        p.setColor(Color.rgb(120,214,91));c.drawRoundRect(new RectF(ox+x*cell+2,oy+z*cell+2,ox+(x+1)*cell-2,oy+(z+1)*cell-2),8,8,p);
        txt(c,"RẮN SĂN MỒI V22 · X="+x+" Z="+z+" Y="+y,18,28,19,Color.rgb(241,226,184));txt(c,"♥ "+hp+"/"+maxHp+"   EXP "+exp+"   Nước "+water,380,28,17,Color.WHITE);
        float bx=getWidth()-215,by=58;button(c,0,"↑",bx+62,by,bx+122,by+54);button(c,1,"←",bx,by+60,bx+60,by+114);button(c,2,"→",bx+124,by+60,bx+184,by+114);button(c,3,"↓",bx+62,by+120,bx+122,by+174);
        button(c,4,"🎒 Balo",bx,by+195,bx+184,by+239);button(c,5,"Cắn",bx,by+247,bx+88,by+291);button(c,6,"Nhặt cỏ",bx+96,by+247,bx+184,by+291);
        button(c,7,"Y -30/0/15",bx,by+299,bx+184,by+343);button(c,8,"Đặt khối "+block,bx,by+351,bx+184,by+395);button(c,9,"Uống nước",bx,by+403,bx+184,by+447);
        if(newItems>0){p.setColor(Color.RED);c.drawCircle(bx+178,by+196,13,p);txt(c,""+Math.min(99,newItems),bx+170,by+201,11,Color.WHITE);}
        if(bag){p.setColor(Color.argb(235,24,61,52));c.drawRoundRect(new RectF(100,80,getWidth()-260,getHeight()-70),18,18,p);txt(c,"INVENTORY",125,115,25,Color.WHITE);txt(c,"Táo đã ăn · EXP "+exp,125,160,19,Color.rgb(220,235,203));txt(c,"Khối đang chọn "+block+" / 1400",125,195,19,Color.rgb(220,235,203));txt(c,"Bấm Balo để đóng",125,235,17,Color.LTGRAY);}
    }
    private void move(int dx,int dz){x=Math.floorMod(x+dx,40);z=Math.floorMod(z+dz,24);for(int i=apples.size()-1;i>=0;i--){int[]a=apples.get(i);if(a[0]==x&&a[1]==z){apples.remove(i);hp=Math.min(maxHp,hp+1);exp++;newItems++;apples.add(new int[]{rng.nextInt(40),rng.nextInt(24)});break;}}water=Math.max(0,water-1);invalidate();}
    @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;for(int i=0;i<controls.length;i++)if(controls[i]!=null&&controls[i].contains(e.getX(),e.getY())){if(i==0)move(0,-1);else if(i==1)move(-1,0);else if(i==2)move(1,0);else if(i==3)move(0,1);else if(i==4){bag=!bag;newItems=0;}else if(i==7)y=y==-30?0:y==0?15:-30;else if(i==8)block=block%1400+1;else if(i==9)water=Math.min(100,water+20);invalidate();return true;}return true;}
}
