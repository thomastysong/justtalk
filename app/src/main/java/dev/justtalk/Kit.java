package dev.justtalk;

import android.app.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.function.*;
import static dev.justtalk.Art.*;

/** Native, inset-aware layout and bottom sheet primitives. */
abstract class Kit extends Activity {
    static final int F=-1,W=-2;
    Store db;
    int paper,ink,sub,card,soft,tint,accent,link,line;
    boolean dark;
    int page;
    FrameLayout viewport;
    LinearLayout body;
    ScrollView scroll;
    Dialog sheet;
    String[] nav={"Talk","Bubble","Tools","History"};
    String[] navIcon={"mic","bubble","tools","history"};
    abstract void show(int target);
    abstract void back();
    final int d(float v){return dp(this,v);}
    public void palette(){
        int theme=db.i("theme",0);
        dark=theme==2 || (theme==0&&(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        paper=dark?0xff111110:PAPER;ink=dark?0xfff7f6f1:INK;card=dark?0xff222220:Color.WHITE;
        sub=dark?0xffb9b7b1:0xff686760;soft=dark?0xff30302e:0xffefeee8;line=dark?0xff383733:0xffeae8e1;
        accent=PALETTE[db.i("accent",0)];
        link=dark?accent:blend(accent,0xff180f08,.48f);
        tint=blend(card,accent,dark?.16f:.17f);
        getWindow().setBackgroundDrawable(new ColorDrawable(paper));
    }
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    <T extends View> T add(LinearLayout dest,T v,int w,int h) {
        dest.addView(v,new LinearLayout.LayoutParams(w>0?d(w):w,h>0?d(h):h));return v;
    }
    <T extends View> T wide(LinearLayout dest,T v){return add(dest,v,F,W);}
    <T extends View> T flex(LinearLayout dest,T v,int height){
        dest.addView(v,new LinearLayout.LayoutParams(0,height>0?d(height):height,1));return v;
    }
    void space(LinearLayout l,int h){add(l,new Space(this),F,h);}
    void gap(LinearLayout l,int w){add(l,new Space(this),w,1);}
    void pad(View v,int x,int y){v.setPadding(d(x),d(y),d(x),d(y));}
    void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
    TextView text(String s,int sp,int weight,int col) {
        TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(col);
        t.setTypeface(Typeface.create(Typeface.DEFAULT,weight,false));
        t.setIncludeFontPadding(false);t.setLineSpacing(d(2),1);
        if(sp>=19)t.setLetterSpacing(-.032f);
        return t;
    }
    TextView centered(String s,int size,int weight,int color) {
        TextView t=text(s,size,weight,color);t.setGravity(Gravity.CENTER);return t;
    }
    void click(View v,Runnable action) {
        v.setClickable(true);v.setFocusable(true);
        v.setOnClickListener(x->action.run());
    }
    Glyph icon(String name,String description,Runnable task) {
        Glyph g=new Glyph(this,name,ink,22);
        g.setContentDescription(description); g.setBackground(press(this,card,24));click(g,task);return g;
    }
    TextView button(String s,boolean filled,Runnable action) {
        TextView t=centered(s,15,650,filled?INK:ink);
        pad(t,14,11);t.setMinHeight(d(50));t.setBackground(press(this,filled?accent:soft,26));click(t,action);
        t.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){
                super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(Button.class.getName());
            }
        });
        return t;
    }
    TextView hint(LinearLayout l,String s) {
        TextView t=text(s,13,400,sub);t.setLineSpacing(d(3),1);pad(t,3,8);return wide(l,t);
    }
    void section(LinearLayout l,String title) {
        space(l,22);TextView t=text(title,19,680,ink);t.setAccessibilityHeading(true);
        wide(l,t);space(l,12);
    }
    LinearLayout panel(LinearLayout l) {
        LinearLayout b=col();b.setBackground(box(this,card,23));pad(b,5,4);return wide(l,b);
    }
    void divider(LinearLayout l) {
        View v=new View(this);v.setBackgroundColor(line);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,1);
        lp.setMargins(d(56),0,d(11),0);l.addView(v,lp);
    }
    LinearLayout item(LinearLayout l,String icon,String title,String detail,Runnable action) {
        LinearLayout r=row();r.setMinimumHeight(d(61));pad(r,11,11);
        if(icon!=null){
            Glyph g=new Glyph(this,icon,ink,20);
            g.setBackground(box(this,soft,13));add(r,g,37,37);gap(r,12);
        }
        LinearLayout labels=col();wide(labels,text(title,15,580,ink));
        if(detail!=null&&!detail.isEmpty()){
            space(labels,3);wide(labels,text(detail,13,400,sub));
        }
        flex(r,labels,W);
        if(action!=null) {
            r.setBackground(press(this,0,18));click(r,action);gap(r,7);
            add(r,new Glyph(this,"right",sub,16),18,28);
        }
        return wide(l,r);
    }
    void toggle(LinearLayout l,String title,String description,String key,boolean fallback) {
        LinearLayout r=item(l,null,title,description,null);
        Switch s=new Switch(this);s.setChecked(db.b(key,fallback));
        s.setContentDescription(title);
        Runnable draw=()->{
            s.setThumbTintList(android.content.res.ColorStateList.valueOf(s.isChecked()?accent:sub));
            s.setTrackTintList(android.content.res.ColorStateList.valueOf(s.isChecked()?tint:soft));
        };
        draw.run();s.setOnCheckedChangeListener((v,b)->{db.put(key,b);draw.run();BubbleService.refresh();});
        gap(r,10);add(r,s,W,48);click(r,s::toggle);
    }
    EditText field(String hint,String initial,boolean single) {
        EditText t=new EditText(this);t.setTextSize(16);t.setTextColor(ink);t.setHintTextColor(sub);
        t.setHint(hint);t.setText(initial);t.setSingleLine(single);t.setMinimumHeight(d(52));
        if(!single){t.setMinLines(3);t.setMaxLines(8);t.setGravity(Gravity.TOP|Gravity.START);}
        t.setImeOptions(t.getImeOptions()|android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        t.setBackground(box(this,soft,16));pad(t,15,12);return t;
    }
    void watch(EditText t,Consumer<String> listener) {
        t.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){listener.accept(s.toString());}
            public void afterTextChanged(Editable e){}
        });
    }
    /** Runs once when the open sheet closes for any reason, before it is gone. */
    Runnable leaving;
    void closeSheet(){
        Runnable last=leaving;leaving=null;
        if(sheet!=null){
            if(last!=null)last.run();
            sheet.dismiss();sheet=null;
        }
    }
    LinearLayout sheet(String title) {
        closeSheet();
        Dialog dialog=new Dialog(this,android.R.style.Theme_Material_Light_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setOnCancelListener(x->{if(sheet==dialog)closeSheet();});
        sheet=dialog;
        LinearLayout outer=col();outer.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        outer.setBackgroundColor(0x800b0907);
        click(outer,this::closeSheet);
        LinearLayout inner=col();inner.setClickable(true);
        inner.setBackground(box(this,card,28));pad(inner,20,18);
        LinearLayout top=wide(inner,row());
        flex(top,text(title,22,680,ink),W);
        Glyph x=icon("x","Close",this::closeSheet);x.setBackground(press(this,soft,24));add(top,x,48,48);
        space(inner,12);
        ScrollView area=new ScrollView(this);area.setVerticalScrollBarEnabled(false);
        LinearLayout content=col();area.addView(content);
        wide(inner,area);
        int w=Math.min(d(620),getWindowManager().getCurrentWindowMetrics().getBounds().width()-d(16));
        outer.addView(inner,new LinearLayout.LayoutParams(w,W));
        outer.setOnApplyWindowInsetsListener((v,ins)->{
            Insets b=ins.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime()|WindowInsets.Type.displayCutout());
            v.setPadding(b.left+d(8),b.top+d(22),b.right+d(8),b.bottom+d(8));return ins;
        });
        dialog.setContentView(outer);
        Window win=dialog.getWindow();
        win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));win.setDecorFitsSystemWindows(false);
        win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        win.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        win.setWindowAnimations(android.R.style.Animation_Dialog);
        dialog.show();win.setLayout(F,F);
        return content;
    }
    void choice(String title,String[] options,String[] details,int current,IntConsumer pick) {
        LinearLayout l=sheet(title);
        for(int i=0;i<options.length;i++) {
            int j=i;
            LinearLayout v=item(l,null,options[i],details==null?null:details[i],null);
            if(i==current)add(v,new Glyph(this,"check",link,20),32,32);
            v.setBackground(press(this,i==current?tint:0,17));click(v,()->{closeSheet();pick.accept(j);});
        }
    }
    void chrome(int which,String title,int active) {
        page=which;palette();
        viewport=new FrameLayout(this);viewport.setBackgroundColor(paper);
        viewport.setOnApplyWindowInsetsListener((v,insets)->{
            Insets b=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime()|WindowInsets.Type.displayCutout());
            v.setPadding(b.left,b.top,b.right,b.bottom);return WindowInsets.CONSUMED;
        });
        LinearLayout wrap=col();
        int limit=d(getResources().getConfiguration().screenWidthDp>720&&page==0?1000:680);
        int w=Math.min(limit,getWindowManager().getCurrentWindowMetrics().getBounds().width());
        viewport.addView(wrap,new FrameLayout.LayoutParams(w,F,Gravity.CENTER_HORIZONTAL));
        LinearLayout top=row();pad(top,19,11);
        if(page==0){
            add(top,new Glyph(this,"logo",accent,32),34,48);gap(top,9);
        }else if(page>=4){add(top,icon("back","Back",this::back),48,48);gap(top,12);}
        TextView head=text(title,page<4?28:22,720,ink);
        head.setLetterSpacing(-.042f);head.setAccessibilityHeading(true);
        flex(top,head,W);
        if(page<4)add(top,icon("settings","Settings",()->show(4)),48,48);
        wide(wrap,top);
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
        body=col();body.setPadding(d(18),d(6),d(18),d(28));
        scroll.addView(body);
        wrap.addView(scroll,new LinearLayout.LayoutParams(F,0,1f));
        if(page<4) {
            LinearLayout bottom=row();bottom.setBackgroundColor(paper);pad(bottom,6,7);
            for (int n=0;n<4;n++) {
                final int choice=n;
                LinearLayout entry=col();entry.setGravity(Gravity.CENTER);
                Glyph g=new Glyph(this,navIcon[n],active==n?INK:sub,23);
                if(active==n)g.setBackground(box(this,accent,20));
                add(entry,g,61,35);space(entry,4);wide(entry,centered(nav[n],12,active==n?700:500,active==n?ink:sub));
                entry.setSelected(active==n);entry.setContentDescription(nav[n]);click(entry,()->show(choice));
                flex(bottom,entry,65);
            }
            wide(wrap,bottom);
        }
        setContentView(viewport);
        int lightBars=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        getWindow().getInsetsController().setSystemBarsAppearance(dark?0:lightBars,lightBars);
    }
}
