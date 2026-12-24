package dev.justtalk;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.atomic.*;

/**
 * Runs only in the disposable CI emulator, with a newly installed app.
 * Does not grant Accessibility, activate a microphone or interact with real apps.
 */
public final class Smoke extends Instrumentation {
    private MainActivity ui;
    private File reports;
    private void check(boolean result,String message) {
        if(!result) throw new AssertionError(message);
    }
    private void onUi(Runnable body){
        AtomicReference<Throwable> failure=new AtomicReference<>();
        runOnMainSync(()->{
            try{body.run();}catch(Throwable ex){failure.set(ex);}
        });
        if(failure.get()!=null)throw new AssertionError(failure.get());
        waitForIdleSync();
    }
    private void capture(String name){
        SystemClock.sleep(450);
        onUi(()->{
            View view=ui.viewport;
            check(view.getWidth()>0&&view.getHeight()>0,"No activity layout for "+name);
            Bitmap bmp=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
            view.draw(new Canvas(bmp));
            try(FileOutputStream f=new FileOutputStream(new File(reports,name+".png"))){
                bmp.compress(Bitmap.CompressFormat.PNG,100,f);
            }catch(IOException ex){throw new AssertionError(ex);}
            if(name.equals("home")||name.equals("bubble")){
                Bitmap thumb=Bitmap.createScaledBitmap(bmp,360,Math.round(360f*bmp.getHeight()/bmp.getWidth()),true);
                try(FileOutputStream f=new FileOutputStream(new File(reports,name+".jpg"))){
                    thumb.compress(Bitmap.CompressFormat.JPEG,82,f);
                }catch(IOException ex){throw new AssertionError(ex);}
                thumb.recycle();
            }
            bmp.recycle();
        });
    }
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle reply=new Bundle();
        try{
            Context target=getTargetContext();
            if(!Build.FINGERPRINT.contains("generic")&&!Build.MODEL.contains("sdk")&&!Build.HARDWARE.startsWith("ranchu"))
                throw new AssertionError("Use a fresh disposable Android emulator");
            reports=new File(target.getFilesDir(),"ui-test");reports.mkdirs();
            ui=(MainActivity)startActivitySync(new Intent(target,MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
            waitForIdleSync();
            capture("home");
            onUi(()->{
                check(ui.db.history().length()==0&&ui.db.allowedCount()==0,"Expected a clean test profile");
                check(!Session.armed,"Unexpected microphone session");
                ui.sample();
                check(ui.sheet!=null&&ui.sheet.isShowing(),"Sample review did not open");
                check(ui.db.history().length()==0,"Sample must not enter history");
                ui.show(1);
            });
            capture("bubble");
            onUi(()->{ui.setup();check(ui.sheet.isShowing(),"Missing consent");ui.show(2);});
            capture("tools");
            onUi(()->{
                ui.show(7);
                check(ui.db.update("dictionary",null,"post grass","PostgreSQL"),"Add vocabulary");
                check(new Store(ui).formatter().render("use post grass","Formal","en-US").equals("Use PostgreSQL."),"Rule round trip");
                check(!ui.db.s("dictionary","").contains("PostgreSQL"),"Plaintext dictionary");
                ui.show(8);ui.show(4);ui.show(5);ui.show(0);
                check(ui.db.save("","um meet at 4 pm actually 3 pm","Meet at 3 pm.","Natural",2150,"Note"),"Encrypted save");
                check(ui.db.save("","the staging database is ready","The staging database is ready.","Formal",3220,"Note"),"Second note");
                check(new Store(ui).history().length()==2,"History round trip");
                check(!ui.db.s("history","").contains("staging"),"Plaintext history");
                ui.show(3);
            });
            capture("history");
            onUi(()->{ui.db.put("theme",2);ui.show(0);});
            capture("night");
            onUi(()->{
                ui.db.remove(-1);
                check(ui.db.history().length()==0,"History clear");
                ui.db.put("days",0);
                check(!ui.db.save("","private","private","Formal",2000,"Note"),"Opt-out");
                check(ui.db.history().length()==0,"Private history");
                ui.finish();
            });
            reply.putString("stream","JUST_TALK_SMOKE_OK\n");
            finish(Activity.RESULT_OK,reply);
        }catch(Throwable e){
            reply.putString("stream",android.util.Log.getStackTraceString(e));
            finish(Activity.RESULT_CANCELED,reply);
        }
    }
}
