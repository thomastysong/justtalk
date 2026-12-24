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
 * The isolated fixture mode uses a separate synthetic editor and fixed speech results.
 */
public final class Smoke extends Instrumentation {
    private MainActivity ui;
    private File reports;
    private boolean checkBubble;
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
    /** A pause between steps, and unhidden windows, so a run can be filmed. Off by default. */
    private long pace;
    private void capture(String name){
        SystemClock.sleep(450+pace);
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
    @Override public void onCreate(Bundle args){super.onCreate(args);checkBubble="1".equals(args.getString("fixture"));
        pace=Long.parseLong(args.getString("pace","0"));if(pace>0)try{new File(getTargetContext().getFilesDir(),"ui-test").mkdirs();new File(getTargetContext().getFilesDir(),"ui-test/capture").createNewFile();}catch(IOException ignored){}start();}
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
            onUi(()->{
                if(!BubbleService.connected()){ui.setup();check(ui.sheet.isShowing(),"Missing consent");}
                ui.show(2);
            });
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
                ui.show(1);
            });
            if(checkBubble)exerciseBubble();
            onUi(()->ui.finish());
            reply.putString("stream","JUST_TALK_SMOKE_OK\n");
            finish(Activity.RESULT_OK,reply);
        }catch(Throwable e){
            reply.putString("stream",android.util.Log.getStackTraceString(e));
            finish(Activity.RESULT_CANCELED,reply);
        }
    }
    private void until(String stage,java.util.function.BooleanSupplier ready) {
        long deadline=SystemClock.elapsedRealtime()+18000;
        AtomicBoolean value=new AtomicBoolean();
        while(SystemClock.elapsedRealtime()<deadline){
            onUi(()->value.set(ready.getAsBoolean()));
            if(value.get()){SystemClock.sleep(pace);return;}
            SystemClock.sleep(180);
        }
        throw new AssertionError("Timed out at "+stage);
    }
    private View bubbleRoot(){return overlay("root");}
    private View overlay(String name){
        try {
            java.lang.reflect.Field live=BubbleService.class.getDeclaredField("live");
            java.lang.reflect.Field root=BubbleService.class.getDeclaredField(name);
            live.setAccessible(true);root.setAccessible(true);
            return live.get(null)==null?null:(View)root.get(live.get(null));
        }catch(Exception ex){throw new AssertionError(ex);}
    }
    private View named(View current,String label){
        if(current==null)return null;
        if(label.equals(current.getContentDescription()))return current;
        if(current instanceof ViewGroup group){
            for(int i=0;i<group.getChildCount();i++){
                View match=named(group.getChildAt(i),label);
                if(match!=null)return match;
            }
        }
        return null;
    }
    private void exerciseBubble(){
        String pkg="dev.justtalk.fixture";
        AtomicInteger count=new AtomicInteger();AtomicBoolean correct=new AtomicBoolean();
        java.util.concurrent.atomic.AtomicReference<String> text=new java.util.concurrent.atomic.AtomicReference<>("");
        BroadcastReceiver delivered=new BroadcastReceiver(){
            public void onReceive(Context ctx,Intent i){
                count.incrementAndGet();correct.set(i.getBooleanExtra("correct",false));
                text.set(i.getStringExtra("text"));
            }
        };
        ui.registerReceiver(delivered,new IntentFilter("dev.justtalk.fixture.DELIVERED"),Context.RECEIVER_EXPORTED);
        try{
            try{new File(reports,"ready").createNewFile();}catch(IOException error){throw new AssertionError(error);}
            until("accessibility input method ready",BubbleService::connected);
            onUi(()->{
                ui.db.put("local",false);
                ui.db.put("allow."+pkg,true);ui.db.put("language","en-US");
                ui.db.put("review",true);ui.db.put("shrink",0);ui.db.put("spaces."+pkg,true);
                ui.setup();
            });
            until("microphone foreground session",()->Session.armed);
            onUi(()->ui.startActivity(new Intent().setClassName(pkg,pkg+".Editor")));
            until("bubble in an allowed text editor",()->bubbleRoot()!=null && bubbleRoot().isShown());
            SystemClock.sleep(950); // Let the editor finish its first keyboard configuration change.
            onUi(()->bubbleRoot().performClick());
            until("speech result in review strip",()->named(bubbleRoot(),"Insert text")!=null);
            onUi(()->{
                View toggle=named(bubbleRoot(),"Switch original and formatted text");
                check(toggle!=null,"Missing original button");
                toggle.performClick();
                toggle.performClick();
            });
            check(count.get()==0,"No insertion before approval");
            onUi(()->named(bubbleRoot(),"Insert text").performClick());
            until("delivery via accessibility input connection",()->count.get()>0);
            SystemClock.sleep(550);
            check(count.get()==1&&correct.get(),"Expected one cleaned delivery");
            check(named(overlay("note"),"Undo last insertion")!=null,"Missing Undo after insertion");
            // A second dictation straight after the first is separated by a space, without reading the editor.
            until("bubble back after insertion",()->bubbleRoot()!=null&&named(bubbleRoot(),"Insert text")==null);
            onUi(()->bubbleRoot().performClick());
            until("second result in review strip",()->named(bubbleRoot(),"Insert text")!=null);
            onUi(()->named(bubbleRoot(),"Insert text").performClick());
            until("second delivery",()->"Meet at 3 pm. Meet at 3 pm.".equals(text.get()));
            check(count.get()==2,"Expected exactly two deliveries");
            until("Undo offered",()->named(overlay("note"),"Undo last insertion")!=null);
            onUi(()->named(overlay("note"),"Undo last insertion").performClick());
            until("Undo removes only the last insertion",()->"Meet at 3 pm.".equals(text.get()));
            check(ui.db.history().length()==0,"History is off in this profile");
            onUi(()->{ui.db.put("allow."+pkg,false);BubbleService.refresh();});
            until("deny after app removal",()->bubbleRoot()==null);
            Bundle ok=new Bundle();ok.putString("stream","JUST_TALK_FIXTURE_OK\n");sendStatus(1,ok);
        }finally{
            ui.unregisterReceiver(delivered);
            ui.stopService(new Intent(ui,Session.class));
        }
    }
}
