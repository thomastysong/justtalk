package dev.justtalk;

import android.app.*;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.*;
import android.widget.Toast;

/** Started from the visible setup screen only. Standby never starts speech capture. */
public final class Session extends Service {
    static boolean armed;
    static final String CHANGE="dev.justtalk.STATUS";
    static void signal(android.content.Context ctx) {
        ctx.sendBroadcast(new Intent(CHANGE).setPackage(ctx.getPackageName()));
    }
    public int onStartCommand(Intent i,int flags,int id) {
        if (i==null || "stop".equals(i.getAction()) || !Voice.allowed(this)) {
            stopSelf();return START_NOT_STICKY;
        }
        String channel="mic_session";
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(channel,"Floating microphone",NotificationManager.IMPORTANCE_LOW));
        PendingIntent home=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class)
            .setAction("bubble"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,Session.class)
            .setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,channel)
            .setSmallIcon(R.drawable.mark).setContentTitle("Just Talk bubble")
            .setContentText("Tap the bubble to dictate in chosen apps.").setOngoing(true)
            .setContentIntent(home).addAction(new Notification.Action.Builder(null,"Turn off",stop).build()).build();
        try {
            startForeground(39,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            armed=true;
            BubbleService.refresh();
            signal(this);
        } catch(RuntimeException ex) {
            Toast.makeText(this,"Keep Just Talk visible and check microphone permission.",Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    public void onDestroy() {
        armed=false;
        BubbleService.refresh();
        signal(this);
        super.onDestroy();
    }
    public IBinder onBind(Intent i) { return null; }
}
