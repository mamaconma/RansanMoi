package com.snakearcade.game;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public class NoonReceiver extends BroadcastReceiver {
    private static final String[] TIPS={"Táo tăng 1 máu và 1 EXP.","Mang cốc nước khi đi xa.","IQ chỉ nâng trong cây DNA.","Đào xuống Y=-30 để vào lòng đất.","Chim sống ở tầng Y=15.","Mẫu khối đuôi 1 là cửa.","Mẫu khối đuôi 2 là bậc.","Lò nung cần đủ nhiên liệu và mồi lửa.","Đất sét khô có thể nhúng lại.","Dân làng yếu sẽ bỏ chạy.","Mob chỉ sinh trong chunk đã tải.","Mở balo để xem vật phẩm mới.","Chấm đỏ báo nội dung mới.","Auto Save chạy mỗi 60 giây.","File xuất được mã hóa trên iOS.","Có 1.400 mẫu khối xây dựng.","Rắn có thể bước lên thân mình.","Mang xẻng để đào đất sét.","Nhiên liệu có nhiệt và thời gian khác nhau.","Vào chơi và khám phá các làng mới!"};
    @Override public void onReceive(Context c,Intent i){
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("noon","Nhắc chơi lúc 12 giờ",NotificationManager.IMPORTANCE_DEFAULT));
        int day=(int)(System.currentTimeMillis()/86400000L),tip=Math.floorMod(day,TIPS.length);
        android.app.Notification.Builder b=Build.VERSION.SDK_INT>=26?new android.app.Notification.Builder(c,"noon"):new android.app.Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Rắn Săn Mồi").setContentText(TIPS[tip]).setAutoCancel(true);
        nm.notify(220,b.build());
    }
    public static void schedule(Context c){
        Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,12);next.set(Calendar.MINUTE,0);next.set(Calendar.SECOND,0);if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);
        Intent i=new Intent(c,NoonReceiver.class);PendingIntent p=PendingIntent.getBroadcast(c,220,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).setInexactRepeating(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),AlarmManager.INTERVAL_DAY,p);
    }
}
