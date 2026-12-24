package dev.justtalk;

import android.accessibilityservice.*;
import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;
import static dev.justtalk.Art.*;

/**
 * Only the Accessibility IME surface is used. There is no window tree, gesture
 * capability, key listener, global overlay permission or implicit clipboard write.
 */
public final class BubbleService extends AccessibilityService {
    private static BubbleService live;
    static boolean connected() {return live!=null;}
    static void refresh() {if(live!=null)live.refreshNow();}
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Guard ticket=new Guard();
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private FrameLayout root;
    private Store store;
    private EditorInfo editor;
    private Voice voice;
    private TextView message;
    private long began,elapsed;
    private int accent,size,width,height;
    private float originX,originY;
    private boolean drag,holding,down,active,right,review,partial;
    private int dragStart,barY,selStart,selEnd;
    private String owner="",style="",raw="",answer="",language="";
    private String lastPartial="",cleaned="";
    private boolean original,signalled,closing,mixed;
    private int silences;
    private String lastOwner="",lastInsert="";
    private int lastEnd=-1;
    private View note;
    private final Runnable unnote=this::closeNote;
    // The speech service needs a moment to let go of one session before it accepts the next.
    private final Runnable again=()->{if(active&&voice==null)segment();};
    private Format format;
    private final Runnable shrink=()->{if(root!=null&&!active&&!down)idle(true);};
    private final Runnable wake=this::refreshNow;
    private final Runnable held=()->{if(down&&!drag&&!active){holding=true;record();}};
    private final BroadcastReceiver screen=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i) {
            if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())) {
                ticket.focusChanged(); recoverAndClose();
            } else refreshNow();
        }
    };
    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        store=new Store(this); wm=getSystemService(WindowManager.class);
        IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(screen,f,RECEIVER_NOT_EXPORTED);
        live=this; Session.signal(this); refreshNow();
    }
    @Override public InputMethod onCreateInputMethod() {
        return new InputMethod(this){
            @Override public void onStartInput(EditorInfo e,boolean restarting) {
                ticket.focusChanged();
                if(active) recoverAndClose();
                editor=e;selStart=e.initialSelStart;selEnd=e.initialSelEnd;
                if(!restarting||selStart!=lastEnd)lastEnd=-1;
                refreshNow();
            }
            @Override public void onUpdateSelection(int oldS,int oldE,int newS,int newE,int cs,int ce) {
                if(active && (newS!=selStart || newE!=selEnd)) ticket.focusChanged();
                selStart=newS;selEnd=newE;
                if(newS!=lastEnd||newE!=lastEnd)lastEnd=-1;
            }
            @Override public void onFinishInput(){
                ticket.focusChanged(); editor=null;
                recoverAndClose();
            }
        };
    }
    private boolean eligible() {
        if(store==null||editor==null||!Session.armed||!Voice.allowed(this)||store.snooze()>0)return false;
        int type=editor.inputType;
        boolean ordinary=(type & InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_TEXT &&
            switch(type & InputType.TYPE_MASK_VARIATION) {
                case InputType.TYPE_TEXT_VARIATION_NORMAL,InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE,
                     InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE,InputType.TYPE_TEXT_VARIATION_EMAIL_SUBJECT,
                     InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,InputType.TYPE_TEXT_VARIATION_FILTER,
                     InputType.TYPE_TEXT_VARIATION_PERSON_NAME -> true;
                default -> false;
            };
        String hint=String.valueOf(editor.hintText).toLowerCase(Locale.ROOT);
        if (hint.matches(".*(password|one.time|passcode|verification code|card number|credit card|security code|cvv|\\bpin\\b|\\botp\\b).*")) ordinary=false;
        return Guard.eligible(editor.packageName,store.enabled(editor.packageName),ordinary,
            (editor.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0,
            getSystemService(KeyguardManager.class).isKeyguardLocked()||!getSystemService(PowerManager.class).isInteractive());
    }
    private void refreshNow() {
        if(store==null)return;
        main.removeCallbacks(wake);
        if(store.snooze()>0)main.postDelayed(wake,store.snooze()+100);
        if(!eligible()){recoverAndClose();return;}
        if(active)return;
        closeWindow();
        right=store.b("right",true);
        Rect bounds=wm.getCurrentWindowMetrics().getBounds();
        width=bounds.width();height=bounds.height();
        accent=PALETTE[store.i("accent",0)];
        size=store.i("size",56);
        barY=store.i("y",35)*height/100;
        root=new FrameLayout(this);
        lp=new WindowManager.LayoutParams(d(size+12),d(size+12),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|
            secure(this)|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.LEFT;
        lp.setTitle("Just Talk dictation");
        root.setOnApplyWindowInsetsListener((v,insets)->{
            boolean keyboard=insets.isVisible(WindowInsets.Type.ime());
            if (store.b("keyboard",false)) v.setVisibility(active||keyboard?View.VISIBLE:View.INVISIBLE);
            return insets;
        });
        root.setOnTouchListener(this::touch);
        root.setOnClickListener(v->{ if(!active)record(); });
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        try {
            wm.addView(root,lp);
            boolean search=(editor.imeOptions&EditorInfo.IME_MASK_ACTION)==EditorInfo.IME_ACTION_SEARCH ||
                (editor.inputType&InputType.TYPE_MASK_VARIATION)==InputType.TYPE_TEXT_VARIATION_FILTER;
            idle(search && store.b("searchSmall",true));
        } catch(RuntimeException err) {closeWindow();toast("Could not show the bubble. Check Accessibility in Just Talk.");}
    }
    private int d(float v){return dp(this,v);}
    private void place(int w,int h) {
        if(root==null)return;
        lp.width=Math.min(width-d(8),d(w)); lp.height=d(h);
        lp.x=right?width-lp.width-d(4):d(4);
        lp.y=Math.max(d(30),Math.min(barY,height-lp.height-d(48)));
        try{wm.updateViewLayout(root,lp);}catch(IllegalArgumentException ignored){}
    }
    private void idle(boolean small) {
        if(root==null)return;
        main.removeCallbacks(shrink);
        root.removeAllViews();
        root.setContentDescription("Just Talk. Tap to dictate or hold to talk");
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        int visual=small?(store.b("dot",false)?16:32):size;
        View g=orb(this,visual,accent,visual<24?"dot":store.s("symbol","logo"));
        g.setAlpha(store.i("opacity",100)/100f);
        root.addView(g,new FrameLayout.LayoutParams(d(visual),d(visual),Gravity.CENTER));
        int hit=Math.max(48,visual+12);
        place(hit,hit);
        if(!small&&store.i("shrink",5)>0)main.postDelayed(shrink,store.i("shrink",5)*1000L);
    }
    private boolean touch(View v,MotionEvent e) {
        switch(e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                if(active)return false;
                originX=e.getRawX();originY=e.getRawY();dragStart=lp.y;
                down=true;holding=false;drag=false;
                main.removeCallbacks(shrink);
                if(store.b("hold",true))main.postDelayed(held,store.i("threshold",320));
            }
            case MotionEvent.ACTION_MOVE -> {
                if(!down||holding)break;
                if(!drag && Math.hypot(e.getRawX()-originX,e.getRawY()-originY)>d(9)) {
                    drag=true;main.removeCallbacks(held);
                }
                if(drag)move(e);
            }
            case MotionEvent.ACTION_UP -> {
                if(!down)return true;
                down=false;main.removeCallbacks(held);
                if(drag) {
                    // The pause area is not a place to keep: leave the saved position alone.
                    if(e.getRawY()>height-d(52)) {
                        store.snooze(10);toast("Bubble paused for 10 minutes"); refreshNow();
                    } else {dock(e);idle(false);}
                } else if(holding) {
                    holding=false;
                    // Released between two segments: there is no recogniser to finish.
                    boolean between=main.hasCallbacks(again);main.removeCallbacks(again);
                    if(voice!=null)voice.finish();
                    else if(active&&!raw.isEmpty())controls(true);
                    else if(active&&between){toast("No words detected. Tap the mic to retry.");discard();}
                } else v.performClick();
            }
            case MotionEvent.ACTION_CANCEL -> {
                down=false;main.removeCallbacks(held);
                // An interrupted hold carries on hands-free. The strip has Finish and Cancel.
                if(holding)holding=false;else if(!active&&root!=null)idle(false);
            }
        }
        return true;
    }
    private void move(MotionEvent e) {
        lp.x=Math.max(0,Math.min(width-lp.width,(int)e.getRawX()-lp.width/2));
        lp.y=Math.max(d(28),Math.min(height-lp.height-d(32),dragStart+(int)(e.getRawY()-originY)));
        if(root!=null)wm.updateViewLayout(root,lp);
    }
    private void dock(MotionEvent e) {
        right=e.getRawX()>width/2f;
        barY=lp.y;
        store.put("right",right);store.put("y",Math.min(90,Math.max(5,100*barY/height)));
    }
    private void record() {
        if(!eligible()||root==null||active)return;
        if(selStart>=0&&selEnd>=0&&selStart!=selEnd){toast("Place the cursor without selecting text.");idle(false);return;}
        main.removeCallbacks(shrink);
        active=true;raw=answer=cleaned=lastPartial="";partial=false;original=false;mixed=false;elapsed=0;silences=0;
        owner=editor.packageName;style=store.style(owner);
        language=store.s("lang."+owner,store.lang());
        review=store.b("review."+owner,store.b("review",true));
        format=store.formatter();
        ticket.begin(owner);
        began=SystemClock.elapsedRealtime();
        segment();
    }
    private void segment(){
        if(!eligible()||!active||voice!=null)return;
        lastPartial="";signalled=false;closing=false;
        controls(false);
        voice=new Voice(this,new Voice.Events(){
            @Override public void status(String status,String words,float level) {
                if(!active || message==null)return;
                if(!signalled&&"Listening".equals(status)){
                    signalled=true;
                    if(store.b("haptics",true)&&root!=null)root.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                }
                lastPartial=words;
                closing="Finishing…".equals(status);
                String line=words.isEmpty()||closing?status:words;
                if(!line.contentEquals(message.getText()))message.setText(line);
            }
            @Override public void failure(String why,boolean silence){
                voice=null;
                // A pause must not end a hold. Keep listening while the finger is down.
                if(silence&&holding&&down&&active&&++silences<=12&&eligible()){main.postDelayed(again,250);return;}
                if(!raw.isEmpty()&&eligible()){if(!silence)toast(why);controls(true);}
                else {toast(why);discard();}
            }
            @Override public void result(String words,long ms,boolean incomplete){
                voice=null;
                if(!active)return;
                // Format the whole take again so a pause never becomes a full stop. A snippet stays one utterance.
                boolean snippet=format.snippet(words)!=null&&!"Verbatim".equals(style);
                if(snippet||mixed){
                    cleaned=join(raw.isEmpty()?"":cleaned,format.render(words,style,language));mixed=true;
                }
                raw=join(raw,words);elapsed+=ms;partial|=incomplete;
                if(!mixed)cleaned=format.render(raw,style,language);
                answer=original?raw:cleaned;lastPartial="";silences=0;
                if(!eligible()){recoverAndClose();return;}
                store.pending(owner,raw,answer,style);
                if(holding&&down&&!incomplete){main.postDelayed(again,250);return;}
                if(review||incomplete) controls(true);else commit();
            }
        });
        voice.begin(language);
    }
    private String join(String a,String b){return a.isEmpty()?b:b.isEmpty()?a:a+" "+b;}
    private void controls(boolean finished) {
        if(root==null)return;
        root.removeAllViews();
        root.setContentDescription(null);
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.setVisibility(View.VISIBLE);
        if(finished){reviewPanel();return;}
        LinearLayout bar=new LinearLayout(this);
        bar.setBackground(box(this,INK,26));bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(d(5),d(4),d(5),d(4));bar.setElevation(d(3));
        // Finish sits on the docked side, under the thumb that started the dictation, in any language direction.
        bar.setLayoutDirection(right?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL);
        root.addView(bar,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        action(bar,"x","Cancel",false,this::cancelled);
        LinearLayout mid=new LinearLayout(this);mid.setOrientation(LinearLayout.VERTICAL);
        mid.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(mid,new LinearLayout.LayoutParams(0,-1,1f));
        TextView caption=new TextView(this);caption.setTextColor(accent);caption.setTextSize(11);
        caption.setSingleLine();caption.setEllipsize(TextUtils.TruncateAt.END);
        mid.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);mid.setPadding(d(6),0,d(6),0);
        mid.addView(caption);
        message=new TextView(this);message.setTextSize(14);message.setTextColor(Color.WHITE);
        message.setText("Starting…");message.setMaxLines(1);
        message.setEllipsize(TextUtils.TruncateAt.START);
        mid.addView(message);
        {
            Runnable clock=new Runnable(){
                public void run(){
                    if(!active||voice==null||!caption.isAttachedToWindow())return;
                    if(closing){caption.setText("Microphone closed  ·  "+style);return;}
                    long secs=(SystemClock.elapsedRealtime()-began)/1000;
                    caption.setText(String.format(Locale.ROOT,"%d:%02d  ·  %s",secs/60,secs%60,style));
                    caption.postDelayed(this,500);
                }
            };
            caption.post(clock);
        }
        caption.setOnTouchListener((view,e)->{
            if(root==null)return true;
            if(e.getAction()==MotionEvent.ACTION_DOWN){dragStart=lp.y;originY=e.getRawY();}
            if(e.getAction()==MotionEvent.ACTION_MOVE)move(e);
            if(e.getAction()==MotionEvent.ACTION_UP){dock(e);place(266,64);}
            return true;
        });
        action(bar,"check","Finish dictation",true,()->{if(voice!=null)voice.finish();});
        place(266,64);
    }
    private void reviewPanel(){
        LinearLayout all=new LinearLayout(this);all.setOrientation(LinearLayout.VERTICAL);
        all.setBackground(box(this,INK,25));all.setPadding(d(12),d(8),d(12),d(7));
        root.addView(all,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        TextView caption=new TextView(this);caption.setTextColor(accent);caption.setTextSize(12);
        caption.setSingleLine();caption.setEllipsize(TextUtils.TruncateAt.END);caption.setGravity(Gravity.CENTER_VERTICAL);
        caption.setPadding(d(6),0,d(6),0);
        all.addView(caption,new LinearLayout.LayoutParams(-1,d(30)));
        ScrollView scroller=new ScrollView(this);
        all.addView(scroller,new LinearLayout.LayoutParams(-1,0,1f));
        message=new TextView(this);message.setTextSize(15);message.setTextColor(Color.WHITE);
        message.setPadding(d(6),d(2),d(6),d(5));message.setTextIsSelectable(false);
        scroller.addView(message);
        Runnable render=()->{
            if(message==null)return;
            caption.setText((partial?"Partial · ":"")+(original?"Original":style)+" · "+store.label(owner));
            message.setText(answer);
        };
        render.run();
        message.setOnClickListener(v->{
            storeDraft("Draft");store.pending(null,null,null,null);discard();toast("Draft available in Just Talk.");
        });
        LinearLayout buttons=new LinearLayout(this);buttons.setGravity(Gravity.CENTER_VERTICAL);
        buttons.setLayoutDirection(right?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL);
        all.addView(buttons,new LinearLayout.LayoutParams(-1,d(51)));
        action(buttons,"x","Cancel",false,this::cancelled);
        action(buttons,"retry","Switch original and formatted text",false,()->{
            original=!original;answer=original?raw:cleaned;render.run();
        });
        action(buttons,"mic","Continue dictating",false,this::segment);
        buttons.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1f));
        TextView accept=new TextView(this);accept.setText("Insert");accept.setContentDescription("Insert text");
        accept.setTypeface(Typeface.DEFAULT_BOLD);accept.setGravity(Gravity.CENTER);
        accept.setTextSize(14);accept.setTextColor(INK);accept.setBackground(press(this,accent,24));
        accept.setOnClickListener(v->commit());buttons.addView(accept,new LinearLayout.LayoutParams(d(80),d(48)));
        caption.setOnTouchListener((view,e)->{
            if(root==null)return true;
            if(e.getAction()==MotionEvent.ACTION_DOWN){dragStart=lp.y;originY=e.getRawY();}
            if(e.getAction()==MotionEvent.ACTION_MOVE)move(e);
            if(e.getAction()==MotionEvent.ACTION_UP){dock(e);place(348,172);}
            return true;
        });
        place(348,172);
        message.announceForAccessibility("Review draft. Insert it, continue recording or discard.");
    }
    private void action(LinearLayout bar,String icon,String desc,boolean primary,Runnable task) {
        Glyph g=new Glyph(this,icon,primary?INK:Color.WHITE,21);
        g.setContentDescription(desc);g.setBackground(press(this,primary?accent:0,28));
        g.setOnClickListener(v->task.run());
        bar.addView(g,new LinearLayout.LayoutParams(d(48),d(48)));
    }
    private void commit() {
        if(!active||answer.isBlank())return;
        InputMethod ime=getInputMethod();
        EditorInfo target=ime==null?null:ime.getCurrentInputEditorInfo();
        InputMethod.AccessibilityInputConnection connection=ime==null?null:ime.getCurrentInputConnection();
        boolean valid=target!=null&&target==editor&&eligible()&&selStart==selEnd;
        if(!ticket.take(target==null?null:target.packageName,valid,connection!=null)) {
            storeDraft("Recovered");store.pending(null,null,null,null);
            toast("The cursor changed. Draft kept in Just Talk.");discard();return;
        }
        String insert=answer;
        // Back-to-back dictations: the cursor is where our last insertion ended, so nothing is read.
        boolean adjoining=owner.equals(lastOwner)&&selStart>=0&&selStart==lastEnd&&!original&&!style.equals("Verbatim");
        if(adjoining)insert=Format.continued(lastInsert,answer,language);
        if(store.b("spaces."+owner,false)&&selStart>=0&&!original&&!style.equals("Verbatim")){
            try {
                android.view.inputmethod.SurroundingText nearby=connection.getSurroundingText(1,1,0);
                if(nearby!=null){
                    CharSequence t=nearby.getText();
                    int pos=nearby.getSelectionStart();
                    if(pos!=nearby.getSelectionEnd()){
                        storeDraft("Recovered");store.pending(null,null,null,null);
                        toast("Selection changed. Draft kept in Just Talk.");discard();return;
                    }
                    if(t!=null&&pos>=0&&pos<=t.length()&&t.length()<=2&&!adjoining)
                        insert=Format.spaced(answer,pos==0?-1:t.charAt(pos-1),pos==t.length()?-1:t.charAt(pos),language);
                }
            } catch(RuntimeException unsupported) { /* Some editors do not provide context. */ }
        }
        // commitText has no success return. Never retry automatically or replace the clipboard.
        boolean saved=store.save(owner,raw,answer,style,elapsed,"Requested");
        store.pending(null,null,null,null);
        lastEnd=-1;
        try {
            connection.commitText(insert,1,null);
            if(!saved) Store.rescue=answer;
            if(selStart>=0){lastOwner=owner;lastInsert=insert;lastEnd=selStart+insert.length();}
        } catch(RuntimeException ex) {
            if(!saved)Store.rescue=answer;
            toast("Insertion failed. Draft kept in Just Talk.");
        }
        int end=lastEnd;
        discard();
        // Editors report the new cursor after the commit. Keep our own mark until it arrives.
        lastEnd=end;
        if(end>=0&&store.b("undo",true))note("Inserted","Undo",this::undo,5000);
    }
    private void storeDraft(String state) {
        String val=join(answer,lastPartial);
        if(val.isBlank())return;
        if(!store.save(owner,join(raw,lastPartial),val,style,elapsed,state))Store.rescue=val;
    }
    private void recoverAndClose() {
        if(active){
            boolean words=!join(answer,lastPartial).isBlank();
            storeDraft("Recovered");store.pending(null,null,null,null);
            if(words)toast("Dictation stopped. Draft kept in Just Talk.");
        }
        reset(); closeWindow();
    }
    private void cancelled(){store.pending(null,null,null,null);discard();}
    private void reset() {
        ticket.cancel();active=holding=down=drag=false;
        if(voice!=null){voice.cancel();voice=null;}
        message=null;lastPartial=cleaned=raw=answer="";elapsed=0;format=null;
        main.removeCallbacks(held);main.removeCallbacks(shrink);main.removeCallbacks(again);
    }
    private void discard() {reset();refreshNow();}
    private void closeWindow(){
        if(root!=null){
            try{wm.removeViewImmediate(root);}catch(IllegalArgumentException ignored){}
            root=null;
        }
    }
    /** Takes back the last insertion, only while the cursor still sits at its end. Reads nothing. */
    private void undo(){
        InputMethod ime=getInputMethod();
        InputMethod.AccessibilityInputConnection connection=ime==null?null:ime.getCurrentInputConnection();
        boolean same=connection!=null&&editor!=null&&lastOwner.equals(editor.packageName)&&lastEnd>=0
            &&selStart==lastEnd&&selEnd==lastEnd&&!active&&eligible();
        if(!same){toast("The text has changed, so nothing was removed.");return;}
        int length=lastInsert.length();
        lastEnd=-1;
        try{connection.deleteSurroundingText(length,0);toast(store.keep(lastOwner)?"Removed. The words are still in History.":"Removed.");}
        catch(RuntimeException ex){toast("Could not undo here.");}
    }
    /** Our own overlay: Android can hide toasts from a background app, and always does when notifications are off. */
    private void toast(String s){note(s,null,null,4000);}
    private void note(String s,String label,Runnable task,long ms){
        closeNote();
        if(wm==null)return;
        LinearLayout box=new LinearLayout(this);box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(box(this,INK,24));box.setPadding(d(18),0,d(task==null?18:6),0);box.setMinimumHeight(d(48));
        TextView t=new TextView(this);t.setText(s);t.setTextSize(14);t.setTextColor(Color.WHITE);
        t.setPadding(0,d(12),0,d(12));box.addView(t);
        if(task!=null){
            TextView go=new TextView(this);go.setText(label);go.setTextSize(14);go.setTypeface(Typeface.DEFAULT_BOLD);
            go.setTextColor(PALETTE[store.i("accent",0)]);go.setGravity(Gravity.CENTER);go.setMinWidth(d(64));
            go.setContentDescription(label+" last insertion");go.setBackground(press(this,0,22));
            go.setOnClickListener(v->{closeNote();task.run();});
            box.addView(go,new LinearLayout.LayoutParams(-2,d(48)));
        }
        WindowManager.LayoutParams at=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|
            (task==null?WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:0)|
            secure(this),PixelFormat.TRANSLUCENT);
        at.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;at.y=d(56);at.setTitle("Just Talk message");
        try{wm.addView(box,at);note=box;box.announceForAccessibility(s);main.postDelayed(unnote,ms);}
        catch(RuntimeException blocked){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    }
    private void closeNote(){
        main.removeCallbacks(unnote);
        if(note!=null){try{wm.removeViewImmediate(note);}catch(IllegalArgumentException ignored){}note=null;}
    }
    public void onAccessibilityEvent(AccessibilityEvent ignored) {}
    public void onInterrupt(){recoverAndClose();}
    @Override public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);ticket.focusChanged();recoverAndClose();refreshNow();
    }
    @Override public void onDestroy(){
        recoverAndClose();closeNote();main.removeCallbacksAndMessages(null);
        if(live==this)live=null;
        try{unregisterReceiver(screen);}catch(IllegalArgumentException ignored){}
        stopService(new Intent(this,Session.class));
        Session.signal(this);super.onDestroy();
    }
}
