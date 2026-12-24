package dev.justtalk;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import android.window.OnBackInvokedDispatcher;
import org.json.*;
import java.text.*;
import java.util.*;
import static dev.justtalk.Art.*;

public final class MainActivity extends Options {
    private Voice voice;
    private Waves waves;
    private Glyph mic;
    private TextView prompt,subprompt;
    private LinearLayout hero;
    private boolean configure,holdDown,pending;
    private String draft="",lastStatus="",take="";
    private long spoken;
    private int silences;
    private long began;
    private final Handler main=new Handler(Looper.getMainLooper());
    // The speech service needs a moment to let go of one session before it accepts the next.
    private final Runnable again=()->{if(voice==null)listen();};
    private final Runnable hold=()->{if(pending){holdDown=true;start();}};
    private final BroadcastReceiver changed=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i) {
            if(voice==null && (page==0||page==1) && (sheet==null||!sheet.isShowing())) show(page);
        }
    };
    private int previous=0;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        db=new Store(this);
        getWindow().setDecorFitsSystemWindows(false);
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,this::back);
        registerReceiver(changed,new IntentFilter(Session.CHANGE),RECEIVER_NOT_EXPORTED);
        int initial="bubble".equals(getIntent().getAction())?1:0;
        if(b!=null){
            previous=b.getInt("previous",0);selected=b.getString("selected","");
            initial=b.getInt("page",0);
        }
        show(initial);
    }
    @Override protected void onSaveInstanceState(Bundle b){
        b.putInt("previous",previous);b.putInt("page",page);b.putString("selected",selected);
        super.onSaveInstanceState(b);
    }
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);show("bubble".equals(i.getAction())?1:0);}
    @Override protected void onResume(){
        super.onResume();
        if((page==1||page==0)&&voice==null&&(sheet==null||!sheet.isShowing()))show(page);
    }
    @Override protected void onStop(){
        keepDraft();cancel();
        super.onStop();
    }
    @Override protected void onDestroy(){
        unregisterReceiver(changed);cancel();closeSheet();main.removeCallbacksAndMessages(null);super.onDestroy();
    }
    /** Whatever interrupts a running dictation, the words heard so far are kept. */
    private void keepDraft(){
        if(voice==null&&take.isEmpty())return;
        String words=take.isEmpty()?draft:draft.isBlank()?take:take+" "+draft;
        if(words.isBlank())return;
        if(!db.save("",words,words,db.style(""),SystemClock.elapsedRealtime()-began,"Partial"))Store.rescue=words;
        toast("Dictation stopped. Draft kept.");
    }
    void back(){
        if(voice!=null||!take.isEmpty()){keepDraft();cancel();show(0);return;}
        if(page==0)finish();
        else show(switch(page){case 4,5->previous;case 6->5;case 7,8->2;default->0;});
    }
    void show(int to){
        keepDraft();
        cancel();closeSheet();
        if((to==4||to==5)&&page<4)previous=page;
        switch(to){
            case 1 -> bubble();
            case 2 -> tools();
            case 3 -> history();
            case 4 -> settings();
            case 5 -> apps();
            case 6 -> profile();
            case 7,8 -> vocabulary(to==8);
            default -> home();
        }
    }
    void permission(boolean session){
        configure=session;
        if(!Voice.allowed(this)){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},10);return;
        }
        if(session && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED &&
            !db.b("notificationAsked",false)){
            db.put("notificationAsked",true);
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},11);return;
        }
        if(session)arm();
    }
    private void arm(){
        if(!BubbleService.connected()){toast("Enable the Accessibility service first.");return;}
        if(db.allowedCount()==0){show(5);return;}
        try{startForegroundService(new Intent(this,Session.class));}
        catch(RuntimeException e){toast("Could not start the microphone session. Check permissions.");}
    }
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] values){
        super.onRequestPermissionsResult(code,names,values);
        if(code==11){arm();return;}
        if(code==10){
            if(!Voice.allowed(this)){
                LinearLayout l=sheet("Microphone access is off");
                hint(l,"Enable microphone access to dictate. You can still try the cleanup sample and customize your setup.");
                wide(l,button("Open app settings",true,()->{closeSheet();openInfo();}));return;
            }
            if(configure)setup();
            else {show(page);toast("Microphone allowed. Tap to start.");}
        }
    }
    private void home(){
        if(db.recover())toast("Recovered a draft from an interrupted dictation.");
        chrome(0,"Just Talk",0);
        boolean expanded=getResources().getConfiguration().screenWidthDp>720;
        LinearLayout a=body,b=body;
        if(expanded){
            LinearLayout row=wide(body,row());row.setGravity(Gravity.TOP);
            a=flex(row,col(),W);gap(row,18);b=flex(row,col(),W);
        }
        hero=wide(a,col());
        hero.setBackground(box(this,0xff191917,30));hero.setClipToOutline(true);
        LinearLayout top=wide(hero,row());top.setPadding(d(13),d(8),d(13),0);
        LinearLayout provider=row();pad(provider,5,0);provider.setBackground(press(this,0,18));
        add(provider,new Glyph(this,db.b("local",true)?"lock":"mic",0xffcac9c3,15),19,20);gap(provider,5);
        add(provider,text(db.b("local",true)?"On device":"Android",13,520,0xffe6e5df),W,W);
        click(provider,this::engine);add(top,provider,W,48);flex(top,new Space(this),1);
        LinearLayout lang=row();pad(lang,8,0);lang.setBackground(press(this,0,19));
        String tag=db.lang().toUpperCase(Locale.ROOT);if(tag.length()>9)tag=tag.substring(0,Math.min(6,tag.length()));
        add(lang,text(tag,13,600,0xfff6f5f1),W,W);gap(lang,4);
        add(lang,new Glyph(this,"down",0xfff6f5f1,15),16,20);click(lang,()->language(""));add(top,lang,W,48);
        FrameLayout art=add(hero,new FrameLayout(this),F,151);
        waves=new Waves(this,accent);
        art.addView(waves,new FrameLayout.LayoutParams(F,F));
        for(int n:new int[]{130,111}){
            View ring=new View(this);GradientDrawable r=box(this,n==130?alpha(accent,12):0xff261e19,75);
            r.setStroke(d(1),alpha(accent,n==130?60:130));ring.setBackground(r);
            art.addView(ring,new FrameLayout.LayoutParams(d(n),d(n),Gravity.CENTER));
        }
        mic=orb(this,94,accent,"mic");
        mic.setContentDescription("Start dictation");click(mic,this::start);mic.setOnTouchListener(this::touchMic);
        art.addView(mic,new FrameLayout.LayoutParams(d(94),d(94),Gravity.CENTER));
        space(hero,9);
        prompt=wide(hero,centered("Tap to talk",24,680,Color.WHITE));
        subprompt=wide(hero,centered(db.b("hold",true)?"Or hold and release to finish":"Tap again to finish",14,420,0xffbdbcb5));
        subprompt.setMaxLines(4);subprompt.setEllipsize(TextUtils.TruncateAt.START);
        subprompt.setPadding(d(16),d(5),d(16),d(24));
        space(a,12);LinearLayout quick=wide(a,row());
        quick(quick,"style",db.style(""),()->styles(""));
        gap(quick,10);quick(quick,"bubble","Bubble · "+(Session.armed?db.snooze()>0?"Paused":"On":"Off"),()->show(1));
        if(!Store.rescue.isEmpty()){
            space(a,12);
            LinearLayout saved=panel(a);
            item(saved,"lock","Temporary draft","Open before leaving the app",()->{
                String r=Store.rescue;review(r,r,"Draft",false,true);
            });
        }
        JSONArray list=db.history();
        if(list.length()==0){
            section(b,"Get started");
            LinearLayout p=panel(b);
            item(p,"bubble","Talk in other apps",Session.armed?"Manage your floating microphone":"Keep your keyboard and add a floating mic",()->show(1));
            divider(p);item(p,"spark","Try a sample","See how a correction becomes clean text",this::sample);
            divider(p);item(p,"book","Teach it your words","Save names and technical terms",()->show(7));
        } else {
            if(!expanded)space(b,20);
            stats(b,list);
            space(b,13);
            LinearLayout section=wide(b,row());
            flex(section,text("Recent",21,700,ink),W);
            TextView all=centered("See all",14,630,link);click(all,()->show(3));add(section,all,66,48);
            for(int n=0;n<Math.min(4,list.length());n++) transcript(b,list.optJSONObject(n));
        }
    }
    private void quick(LinearLayout q,String icon,String label,Runnable task){
        LinearLayout r=row();r.setGravity(Gravity.CENTER);r.setBackground(press(this,card,23));
        add(r,new Glyph(this,icon,ink,19),22,22);gap(r,7);add(r,text(label,14,610,ink),W,W);
        if(icon.equals("style")){gap(r,5);add(r,new Glyph(this,"down",sub,15),15,15);}
        click(r,task);flex(q,r,52);
    }
    private boolean touchMic(View v,MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN -> {
                pending=true;holdDown=false;v.setPressed(true);
                // A drifting thumb must not hand the touch to the scrolling page.
                v.getParent().requestDisallowInterceptTouchEvent(true);
                if(voice==null && db.b("hold",true) && Voice.allowed(this))main.postDelayed(hold,db.i("threshold",320));
            }
            case MotionEvent.ACTION_UP -> {
                main.removeCallbacks(hold);v.setPressed(false);
                if(!pending)return true;
                pending=false;
                if(holdDown){
                    holdDown=false;
                    // Released between two segments: there is no recogniser to finish.
                    boolean between=main.hasCallbacks(again);main.removeCallbacks(again);
                    if(voice!=null)voice.finish();else if(!take.isEmpty())finished(false);
                    else if(between){cancel();show(0);}
                }
                else v.performClick();
            }
            case MotionEvent.ACTION_CANCEL -> {
                main.removeCallbacks(hold);v.setPressed(false);
                // An interrupted hold carries on hands-free. Tap stop to finish.
                holdDown=false;pending=false;
            }
        }
        return true;
    }
    private void cancel(){
        pending=holdDown=false;draft="";lastStatus="";take="";spoken=0;silences=0;main.removeCallbacks(hold);main.removeCallbacks(again);
        if(voice!=null){voice.cancel();voice=null;}
    }
    private void start(){
        if(voice!=null){voice.finish();return;}
        if(!Voice.allowed(this)){permission(false);return;}
        if(!Voice.available(this,db.b("local",true))) {engine();return;}
        mic.glyph="stop";mic.setContentDescription("Finish dictation");mic.invalidate();
        began=SystemClock.elapsedRealtime();
        TextView stop=centered("Discard",14,600,Color.WHITE);click(stop,()->{cancel();show(0);});
        stop.setBackground(press(this,0x11ffffff,26));add(hero,stop,F,48);
        listen();
    }
    private void listen(){
        String lang=db.lang();
        lastStatus="";draft="";
        voice=new Voice(this,new Voice.Events(){
            public void status(String state,String words,float level){
                draft=words;
                if(!lastStatus.equals(state)){
                    prompt.setText(state);lastStatus=state;
                    if(state.equals("Listening")&&take.isEmpty()&&db.b("haptics",true))mic.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                }
                String heard=take.isEmpty()?words:words.isEmpty()?take:take+" "+words;
                String visible=heard.isEmpty()?"Tap stop when you’re done":heard;
                if(!visible.contentEquals(subprompt.getText()))subprompt.setText(visible);
                waves.sound(level);
            }
            public void result(String words,long duration,boolean incomplete) {
                voice=null;draft="";silences=0;
                take=take.isEmpty()?words:take+" "+words;spoken+=duration;
                // The recogniser often stops at a pause. While the finger is down, keep listening.
                if(holdDown&&pending&&!incomplete){main.postDelayed(again,250);return;}
                finished(incomplete);
            }
            public void failure(String why,boolean silence){
                voice=null;
                if(silence&&holdDown&&pending&&++silences<=12){main.postDelayed(again,250);return;}
                if(!take.isEmpty()){finished(true);return;}
                show(0);LinearLayout l=sheet("Couldn’t dictate");hint(l,why);
                wide(l,button("Try again",true,()->{closeSheet();start();}));space(l,8);
                wide(l,button("Speech engine",false,MainActivity.this::engine));
            }
        });
        voice.begin(lang);
    }
    private void finished(boolean incomplete){
        String words=take,style=db.style(""),lang=db.lang();long duration=spoken;
        take="";spoken=0;main.removeCallbacks(again);
        String result=db.formatter().render(words,style,lang);
        boolean stored=db.save("",words,result,style,duration,incomplete?"Partial":"Note");
        if(!stored)Store.rescue=result;
        show(0);review(words,result,incomplete?"Partial draft":"Your dictation",false,!stored);
    }
    void sample(){
        String raw="um let’s meet at 4 pm, actually 3 pm comma by the front desk";
        review(raw,db.formatter().render(raw,db.style(""),"en-US"),"English sample",true,false);
    }
    private void review(String raw,String cleaned,String title,boolean sample,boolean temporary){
        LinearLayout l=sheet(title);reviewHost=l;
        if(sample)hint(l,"Example text only. No microphone or saved history.");
        if(temporary){
            hint(l,"This draft is in memory. It may disappear when Android closes the app.");
        }
        hint(l,"Original");
        TextView original=text(raw,15,450,sub);original.setTextIsSelectable(true);wide(l,original);
        space(l,8);hint(l,"Ready to use");
        EditText output=wide(l,field("Your draft",cleaned,false));
        String[] kept={cleaned};
        if(!sample)leaving=()->{
            // Closing the sheet by a tap outside, Back or a rotation must not lose an edit.
            String now=output.getText().toString();
            if(now.isBlank()||now.equals(kept[0])||now.equals(raw)||now.equals(cleaned))return;
            Store.rescue=now;toast("Edits kept as a temporary draft on Talk.");
            if(!isChangingConfigurations()&&!isFinishing())main.post(()->{if(page==0&&voice==null&&sheet==null)show(0);});
        };
        space(l,9);LinearLayout actions=wide(l,row());
        TextView plain=button("Original",false,()->output.setText(raw));
        TextView clean=button("Cleaned",false,()->output.setText(cleaned));
        flex(actions,plain,W);gap(actions,9);flex(actions,clean,W);
        space(l,12);LinearLayout export=wide(l,row());
        flex(export,button("Copy",true,()->{
            if(!output.getText().toString().isBlank())db.copy(output.getText().toString());
        }),W);gap(export,9);
        flex(export,button("Share",false,()->{
            Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,output.getText().toString());
            startActivity(Intent.createChooser(send,"Share dictation"));
        }),W);
        if(!sample&&db.keep("")){space(l,10);wide(l,button("Save edits as new note",false,()->{
            String val=output.getText().toString().trim();
            if(db.save("",raw,val,"Edited",0,"Edited")){kept[0]=output.getText().toString();if(temporary)Store.rescue="";show(page);}
        }));}
        if(temporary){space(l,9);wide(l,button("Dismiss temporary draft",false,()->{leaving=null;Store.rescue="";show(page);}));}
    }
    void history(){
        chrome(3,"History",3);
        JSONArray rows=db.history();
        if(rows.length()==0){
            LinearLayout card=panel(body);space(card,22);
            LinearLayout center=wide(card,row());center.setGravity(Gravity.CENTER);
            add(center,new Glyph(this,"history",link,36),60,60);
            wide(card,centered(db.keep("")?"Your first note goes here":"History is off",20,680,ink));space(card,8);
            TextView t=centered(db.keep("")?"Dictate from Talk or use your floating mic.":"You can turn it on in Settings.",14,430,sub);
            pad(t,20,5);wide(card,t);space(card,20);
            wide(body,button(db.keep("")?"Go to Talk":"Open Settings",true,()->show(db.keep("")?0:4)));
            return;
        }
        EditText search=wide(body,field("Search words, styles or apps","",true));
        LinearLayout result=wide(body,col());
        Runnable refresh=()->{
            result.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);
            DateFormat df=new SimpleDateFormat("EEEE, MMMM d",Locale.getDefault());
            String before="";
            for(int x=0;x<rows.length();x++){
                JSONObject r=rows.optJSONObject(x);
                String corpus=r.optString("raw")+" "+r.optString("text")+" "+r.optString("style")+" "+r.optString("app");
                if(!corpus.toLowerCase(Locale.ROOT).contains(q))continue;
                String date=df.format(new Date(r.optLong("time")));
                if(!date.equals(before))section(result,date);
                before=date;transcript(result,r);
            }
            if(result.getChildCount()==0)hint(result,"No matching dictations.");
        };
        watch(search,s->refresh.run());refresh.run();
    }
    void transcript(LinearLayout dest,JSONObject r){
        String val=r.optString("text"),raw=r.optString("raw");
        LinearLayout outer=col();outer.setBackground(press(this,card,21));pad(outer,15,11);wide(dest,outer);
        LinearLayout top=wide(outer,row());
        String state=r.optString("state");
        String time=android.text.format.DateFormat.getTimeFormat(this).format(new Date(r.optLong("time")));
        String meta=(state.equals("Recovered")||state.equals("Partial")?state+" · ":"")+r.optString("app")+"  ·  "+time;
        flex(top,text(meta,13,580,sub),W);
        Glyph copy=icon("copy","Copy transcript",()->db.copy(val));copy.glyphSize=18;
        add(top,copy,48,48);
        TextView preview=text(val,16,460,ink);preview.setMaxLines(3);preview.setEllipsize(TextUtils.TruncateAt.END);
        wide(outer,preview);space(outer,6);space(dest,10);
        click(outer,()->{
            review(raw,val,r.optString("style"),false,false);
            LinearLayout l=reviewHost;
            space(l,9);wide(l,button("Delete entry",false,()->confirm("Delete this entry?",()->{db.remove(r.optLong("time"));show(page);})));
        });
    }
    private LinearLayout reviewHost;
    void stats(LinearLayout parent,JSONArray list){
        int words=0,n=0;long ms=0;
        long cutoff=System.currentTimeMillis()-604800000L;
        for(int i=0;i<list.length();i++){
            JSONObject o=list.optJSONObject(i);
            if(o.optLong("time")<cutoff || o.optString("state").equals("Edited"))continue;
            words+=o.optString("text").trim().split("\\s+").length;n++;ms+=o.optLong("duration");
        }
        LinearLayout stats=wide(parent,row());stats.setGravity(Gravity.CENTER);
        for(String[] metric:new String[][]{{NumberFormat.getInstance().format(words),"Words"},{""+n,"Dictations"},
                {ms<60000?(ms/1000)+"s":(ms/60000)+"m","Talk time"}}){
            if(stats.getChildCount()>0){View rule=add(stats,new View(this),1,30);rule.setBackgroundColor(line);}
            LinearLayout cell=flex(stats,col(),W);
            wide(cell,centered(metric[0],22,690,ink));space(cell,3);
            wide(cell,centered(metric[1],12,520,sub));
        }
        stats.setContentDescription("Last seven days of retained dictations. "+words+" words in "+n+" dictations");
        wide(parent,centered("Last 7 days · retained entries",11,440,sub)).setPadding(0,d(9),0,0);
    }
}
