package dev.justtalk;

import android.Manifest;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.*;
import static dev.justtalk.Art.*;

abstract class Options extends Kit {
    abstract void permission(boolean session);
    abstract void sample();
    private void redraw(){
        int y=scroll.getScrollY();show(page);ScrollView current=scroll;current.post(()->current.scrollTo(0,y));
    }
    private void external(Intent i) {
        try {startActivity(i);}catch(ActivityNotFoundException e){toast("Open this device’s Settings app.");}
    }
    String status() {
        if(!BubbleService.connected())return "Set up access";
        if(!Voice.allowed(this)) return "Allow microphone";
        if(!Session.armed)return "Off";
        if(db.snooze()>0)return "Paused";
        if(db.allowedCount()==0)return "Choose apps";
        return "On";
    }
    void setup() {
        if(!BubbleService.connected()) {
            LinearLayout l=sheet("Allow the bubble?");
            wide(l,text("Just Talk uses Android Accessibility to identify your active editor and show a voice button in the apps you choose.",16,550,ink));
            hint(l,"Android gives this service access to editable text. Just Talk checks the app, field type, hint and cursor selection. Smart spacing, if enabled for an app, checks one character on each side of the cursor locally. Just Talk does not scan the screen, perform gestures or send messages.");
            hint(l,"Your words go to your selected speech engine. Android default may process audio online. History is encrypted on this device unless you turn it off. You can use the Talk tab without this access.");
            hint(l,"In Accessibility, open Just Talk bubble and enable the service. You can turn it off in the same place.");
            space(l,10);
            wide(l,button("Agree and open Accessibility",true,()->{
                closeSheet();external(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }));
            space(l,9);wide(l,button("Not now",false,this::closeSheet));return;
        }
        if(!Voice.allowed(this)){permission(true);return;}
        if(db.allowedCount()==0){show(5);return;}
        if(db.snooze()>0)db.snooze(0);
        BubbleService.refresh();
        if(!Session.armed)permission(true);else redraw();
    }
    void engine() {
        boolean ok=Voice.available(this,true);
        choice("Speech engine",new String[]{"On device only","Android default"},
            new String[]{ok?"Uses Android’s local provider. Availability varies by language.":"No local provider detected. No online fallback.",
            "Your phone’s provider may process speech online. Just Talk never uploads audio itself."},
            db.b("local",true)?0:1,n->{db.put("local",n==0);redraw();});
    }
    void language(String pkg) {
        String key=pkg.isEmpty()?"language":"lang."+pkg;
        String selected=db.s(key,db.lang());
        LinearLayout l=sheet("Language");
        hint(l,"Available speech models depend on your provider. Selecting a language here does not download it.");
        if(!pkg.isEmpty()) {wide(l,button("Use default · "+db.lang(),false,()->{db.put(key,null);closeSheet();redraw();}));space(l,8);}
        EditText t=wide(l,field("Find a language or region","",true));
        LinearLayout list=wide(l,col());
        Map<String,String> langs=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(Locale loc:Locale.getAvailableLocales()){
            String code=loc.toLanguageTag();
            if(loc.getLanguage().isEmpty()||loc.getCountry().isEmpty()||code.contains("-u-"))continue;
            langs.put(loc.getDisplayName()+" · "+code,code);
        }
        Consumer<String> find=q->{
            list.removeAllViews();int count=0;
            for(Map.Entry<String,String> x:langs.entrySet()){
                String name=x.getKey(),tag=x.getValue();
                if(!name.toLowerCase(Locale.ROOT).contains(q.trim().toLowerCase(Locale.ROOT)))continue;
                LinearLayout r=item(list,null,name,null,()->{db.put(key,tag);closeSheet();redraw();});
                if(selected.equals(tag))r.setBackground(box(this,tint,16));
                if(++count==35){hint(list,"Type to narrow the list.");break;}
            }
            if(count==0)hint(list,"No matching Android locales.");
        };
        watch(t,find);find.accept("");
    }
    void styles(String pkg) {
        if(pkg.isEmpty()){
            choice("Writing style",Format.STYLES,Format.EXPLAIN,Arrays.asList(Format.STYLES).indexOf(db.style("")),
                n->{db.put("style",Format.STYLES[n]);redraw();});
        } else {
            String[] names=new String[Format.STYLES.length+1];
            names[0]="Use default · "+db.style("");
            System.arraycopy(Format.STYLES,0,names,1,Format.STYLES.length);
            choice("App style",names,null,Arrays.asList(Format.STYLES).indexOf(db.s("style."+pkg,""))+1,
                n->{db.put("style."+pkg,n==0?null:names[n]);redraw();});
        }
    }
    void colors(LinearLayout dest){
        LinearLayout colors=wide(dest,row());pad(colors,0,6);
        for(int n=0;n<PALETTE.length;n++) {
            int idx=n;
            FrameLayout tile=flex(colors,new FrameLayout(this),50);
            Glyph circle=new Glyph(this,"check",accent==PALETTE[n]?INK:0,19);
            circle.setBackground(box(this,PALETTE[n],23));
            tile.addView(circle,new FrameLayout.LayoutParams(d(36),d(36),Gravity.CENTER));
            tile.setContentDescription(NAMES[n]);tile.setSelected(accent==PALETTE[n]);
            click(tile,()->{db.put("accent",idx);redraw();BubbleService.refresh();});
        }
    }
    void numberChoice(String label,String k,int[] values,String[] names,int def) {
        int active=-1; for(int i=0;i<values.length;i++) if(db.i(k,def)==values[i])active=i;
        choice(label,names,null,active,n->{db.put(k,values[n]);redraw();BubbleService.refresh();});
    }
    void slider(LinearLayout l,String label,String key,int min,int max,int def,String unit,IntConsumer preview){
        LinearLayout title=wide(l,row());pad(title,11,5);
        flex(title,text(label,15,550,ink),W);
        TextView v=add(title,text(db.i(key,def)+unit,14,600,link),W,W);
        SeekBar seek=new SeekBar(this);seek.setMin(min);seek.setMax(max);seek.setProgress(db.i(key,def));
        seek.setContentDescription(label);
        seek.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));
        seek.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int n,boolean user){
                if(user){v.setText(n+unit);db.put(key,n);preview.accept(n);}
            }
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){BubbleService.refresh();}
        });
        add(l,seek,F,45);
    }
    void bubble(){
        chrome(1,"Floating bubble",1);
        LinearLayout sample=col();sample.setBackground(box(this,0xff1c1c1b,26));pad(sample,17,15);wide(body,sample);
        LinearLayout top=wide(sample,row());
        TextView status=flex(top,text(status(),18,650,Color.WHITE),W);
        TextView action=button(Session.armed?"Turn off":"Set up",true,()->{
            if(Session.armed)stopService(new Intent(this,Session.class));else setup();
        });
        if(!Session.armed && BubbleService.connected())action.setText("Turn on");
        add(top,action,W,W);
        FrameLayout demo=add(sample,new FrameLayout(this),F,130);
        LinearLayout ghosts=col();pad(ghosts,12,14);ghosts.setBackground(box(this,0xff323232,20));
        for(int w:new int[]{115,172,84}){
            View bar=new View(this);bar.setBackground(box(this,0xff53534f,6));add(ghosts,bar,w,7);space(ghosts,9);
        }
        demo.addView(ghosts,new FrameLayout.LayoutParams(-1,d(84),Gravity.CENTER));
        int size=db.i("size",56);
        Glyph dot=orb(this,size,accent,db.s("symbol","logo"));
        dot.setAlpha(db.i("opacity",100)/100f);
        FrameLayout.LayoutParams pos=new FrameLayout.LayoutParams(d(size),d(size),Gravity.CENTER_VERTICAL|(db.b("right",true)?Gravity.RIGHT:Gravity.LEFT));
        demo.addView(dot,pos);dot.setContentDescription("Switch docking side");
        click(dot,()->{db.put("right",!db.b("right",true));redraw();});
        wide(sample,centered("Tap the preview to switch sides",13,500,0xffc7c6c0));
        space(body,13);
        if(Session.armed) {
            wide(body,button(db.snooze()>0?"Resume bubble":"Pause bubble",false,()->{
                if(db.snooze()>0){db.snooze(0);BubbleService.refresh();redraw();return;}
                choice("Pause for",new String[]{"10 minutes","30 minutes","1 hour"},null,-1,n->{
                    db.snooze(new int[]{10,30,60}[n]);BubbleService.refresh();redraw();
                });
            }));space(body,10);
        }
        LinearLayout p=panel(body);
        item(p,"apps","Allowed apps",db.allowedCount()==0?"Choose where the bubble appears":db.allowedCount()+" selected · style, language and privacy",()->show(5));
        divider(p);toggle(p,"Review before inserting","Compare the original and cleaned text","review",true);
        toggle(p,"Offer Undo after inserting","Removes the text only while the cursor is still at its end","undo",true);
        section(body,"Appearance");
        LinearLayout look=panel(body);
        colors(look);
        slider(look,"Size","size",40,80,56," dp",n->{
            pos.width=pos.height=d(n);dot.glyphSize=n*.475f;dot.setLayoutParams(pos);dot.invalidate();
        });
        slider(look,"Opacity","opacity",30,100,100,"%",n->dot.setAlpha(n/100f));
        item(look,"logo","Button icon",db.s("symbol","logo").equals("logo")?"Wave":"Microphone",()->choice("Button icon",
            new String[]{"Wave","Microphone"},null,db.s("symbol","logo").equals("logo")?0:1,n->{db.put("symbol",n==0?"logo":"mic");redraw();}));
        section(body,"Behavior");
        LinearLayout behavior=panel(body);
        item(behavior,"history","Shrink when idle",db.i("shrink",5)==0?"Never":"After "+db.i("shrink",5)+" seconds",()->numberChoice("Shrink after","shrink",
            new int[]{0,3,5,10,20},new String[]{"Never","3 seconds","5 seconds","10 seconds","20 seconds"},5));
        toggle(behavior,"Shrink to a dot","Keep a 48 dp touch target","dot",false);
        toggle(behavior,"Only with keyboard","Turn off for a hardware keyboard or if the bubble is missing","keyboard",false);
        toggle(behavior,"Hold to talk","Release to finish. Tap always works.","hold",true);
        item(behavior,"mic","Hold delay",db.i("threshold",320)+" ms",()->numberChoice("Hold delay","threshold",
            new int[]{220,320,480,650},new String[]{"220 ms","320 ms","480 ms","650 ms"},320));
        toggle(behavior,"Shrink in search fields","Use a compact target in a recognized search box","searchSmall",true);
        item(behavior,"pin","Reset position","Right edge, 35% from the top",()->{
            db.put("right",true);db.put("y",35);redraw();BubbleService.refresh();
        });
        hint(body,"Drag before the hold delay to move the bubble. Drop it at the bottom to pause for 10 minutes. Tap the text to save a draft. Use the mic in review to keep speaking.");
        section(body,"Connection check");
        LinearLayout health=panel(body);
        item(health,"mic","Microphone",Voice.allowed(this)?"Granted":"Permission needed",()->{
            if(Voice.allowed(this))openInfo();else permission(false);
        });
        item(health,"bubble","Accessibility",BubbleService.connected()?"Connected":"Disconnected",()->{
            if(BubbleService.connected())external(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));else setup();
        });
        item(health,"settings","App settings","Check notifications, battery or permissions",this::openInfo);
        hint(body,"The bubble works in supported text fields only. If Android stops the session, reopen this tab and turn it back on.");
    }
    void openInfo(){external(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
    void apps() {
        chrome(5,"Allowed apps",1);
        hint(body,"Only selected apps get the bubble. Leave banks, password managers and private apps off. The built-in block list is limited.");
        EditText search=wide(body,field("Find an app","",true));space(body,12);
        LinearLayout list=panel(body);
        PackageManager pm=getPackageManager();
        Intent launch=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Map<String,String> a=new HashMap<>();
        for(ResolveInfo info:pm.queryIntentActivities(launch,0)){
            String pkg=info.activityInfo.packageName;
            if(!Guard.restricted(pkg))a.put(pkg,info.loadLabel(pm).toString());
        }
        List<String> ids=new ArrayList<>(a.keySet());
        ids.sort(Comparator.comparing((String k)->!db.enabled(k)).thenComparing(a::get,String.CASE_INSENSITIVE_ORDER));
        Consumer<String> filter=q->{
            list.removeAllViews();
            String query=q.toLowerCase(Locale.ROOT);
            for(String pkg:ids) {
                if(!(a.get(pkg)+" "+pkg).toLowerCase(Locale.ROOT).contains(query))continue;
                LinearLayout r=item(list,null,a.get(pkg),db.enabled(pkg)?db.style(pkg)+" · "+db.s("lang."+pkg,db.lang()):"Off",null);
                Switch s=new Switch(this);s.setChecked(db.enabled(pkg));s.setContentDescription("Allow "+a.get(pkg));
                add(r,s,W,48);
                s.setOnCheckedChangeListener((v,on)->{
                    db.put("allow."+pkg,on);BubbleService.refresh();
                    ((TextView)((LinearLayout)r.getChildAt(0)).getChildAt(2)).setText(on?db.style(pkg)+" · "+db.s("lang."+pkg,db.lang()):"Off");
                });
                r.setBackground(press(this,0,16));click(r,()->{selected=pkg;show(6);});
                add(r,new Glyph(this,"right",sub,16),23,30);
            }
            if(list.getChildCount()==0)hint(list,"No eligible launcher apps match.");
        };
        watch(search,filter);filter.accept("");
    }
    String selected="";
    void profile(){
        chrome(6,db.label(selected),1);
        hint(body,selected);
        LinearLayout p=panel(body);
        toggle(p,"Allow bubble","Show only in supported fields","allow."+selected,false);
        divider(p);
        item(p,"style","Writing style",db.style(selected),()->styles(selected));
        item(p,"globe","Speech language",db.s("lang."+selected,db.lang()),()->language(selected));
        toggle(p,"Review before inserting","Overrides the main bubble setting","review."+selected,db.b("review",true));
        toggle(p,"Smart spacing","At insertion, request one character on each side of the cursor to add missing spaces locally. No context is saved. Skips Verbatim.","spaces."+selected,false);
        toggle(p,"Private session","Skip saved history for this app","private."+selected,false);
        space(body,15);
        wide(body,button("Use global settings",false,()->{
            for(String k:new String[]{"style.","lang.","review.","spaces.","private."})db.put(k+selected,null);
            redraw();
        }));
    }
    void tools() {
        chrome(2,"Writing tools",2);
        LinearLayout f=panel(body);
        item(f,"style","Writing style",db.style("")+" · change default",()->styles(""));
        item(f,"globe","Language",Locale.forLanguageTag(db.lang()).getDisplayName(),()->language(""));
        item(f,"apps","Per-app settings","Change style, language and review",()->show(5));
        section(body,"Your vocabulary");
        LinearLayout p=panel(body);
        item(p,"book","Dictionary",db.rules("dictionary").size()+" entries · names and technical terms",()->show(7));
        divider(p);
        item(p,"snippet","Snippets",db.rules("snippets").size()+" phrases · shortcuts for longer text",()->show(8));
        section(body,"English cleanup");
        LinearLayout clean=panel(body);
        toggle(clean,"Remove fillers","Trim hesitations like um and uh","fillers",true);
        toggle(clean,"Spoken formatting","Say comma, new line or number one … number two","commands",true);
        toggle(clean,"Fix changes of mind","Times and weekdays followed by ‘actually’ or ‘I mean’","repairs",true);
        hint(body,"Verbatim skips all changes, including dictionary and snippet rules. Other languages keep the provider’s punctuation.");
        wide(body,button("Try a sample",true,this::sample));
    }
    void vocabulary(boolean snippets) {
        String key=snippets?"snippets":"dictionary";
        chrome(snippets?8:7,snippets?"Snippets":"Dictionary",2);
        hint(body,snippets?"Speak a shortcut on its own to expand a reusable reply or signature.":"Teach Just Talk the spelling of names, products and abbreviations. Longer phrases win.");
        wide(body,button(snippets?"Add snippet":"Add word",true,()->editRule(key,null,null)));
        space(body,15);
        Map<String,String> rules=db.rules(key);
        if(rules.isEmpty()){
            section(body,"Example");
            item(panel(body),snippets?"snippet":"book",snippets?"My sign-off":"post grass",snippets?"Best regards,\nAlex":"PostgreSQL",
                ()->editRule(key,null,snippets?"Best regards,\nAlex":"PostgreSQL"));
            return;
        }
        EditText query=wide(body,field("Search "+key,"",true));space(body,11);
        LinearLayout list=panel(body);
        Consumer<String> update=s->{
            list.removeAllViews();
            rules.forEach((a,b)->{
                if((a+" "+b).toLowerCase(Locale.ROOT).contains(s.toLowerCase(Locale.ROOT)))
                    item(list,null,a,b,()->editRule(key,a,b));
            });
            if(list.getChildCount()==0)hint(list,"Nothing matches.");
        };
        watch(query,update);update.accept("");
    }
    void editRule(String key,String old,String val){
        boolean snippet=key.equals("snippets");
        LinearLayout l=sheet((old==null?"Add":"Edit")+(snippet?" snippet":" word"));
        hint(l,"When I say");
        EditText phrase=wide(l,field(snippet?"My sign-off":"post grass",old==null?val==null?"":snippet?"My sign-off":"post grass":old,true));
        phrase.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
        hint(l,"Write");
        EditText output=wide(l,field(snippet?"Your saved text":"PostgreSQL",val==null?"":val,!snippet));
        output.setFilters(new InputFilter[]{new InputFilter.LengthFilter(snippet?3000:100)});
        space(l,14);
        wide(l,button("Save",true,()->{
            String a=phrase.getText().toString().trim(),b=output.getText().toString().trim();
            if(a.isBlank()||b.isBlank()){toast("Fill in both fields.");return;}
            if(db.update(key,old,a,b)){closeSheet();show(page);}
        }));
        if(old!=null){space(l,10);wide(l,button("Delete",false,()->confirm("Delete this phrase?",()->{db.update(key,old,null,null);show(page);} )));}
    }
    void confirm(String title,Runnable yes){
        LinearLayout l=sheet(title);hint(l,"This cannot be undone.");
        wide(l,button("Delete",true,()->{closeSheet();yes.run();}));space(l,8);wide(l,button("Cancel",false,this::closeSheet));
    }
    void settings(){
        chrome(4,"Settings",0);
        LinearLayout p=panel(body);
        item(p,"mic","Speech engine",db.b("local",true)?"On device only":"Android default",this::engine);
        item(p,"globe","Speech language",db.lang(),()->language(""));
        item(p,"settings","Device permissions","Microphone and notifications",this::openInfo);
        toggle(p,"Ready vibration","Haptic feedback when the microphone is ready","haptics",true);
        section(body,"Appearance");
        LinearLayout theme=panel(body);
        String[] names={"System","Light","Dark"};
        item(theme,"apps","Theme",names[db.i("theme",0)],()->numberChoice("Theme","theme",new int[]{0,1,2},names,0));
        colors(theme);
        section(body,"Privacy");
        LinearLayout priv=panel(body);
        int days=db.i("days",7);
        item(priv,"history","Keep history",days==0?"Off":days<0?"Last 100 entries":"Up to "+days+" days",()->{
            choice("Keep history",new String[]{"Off · delete all","1 day","7 days","30 days","Last 100 entries"},null,
                    Arrays.asList(0,1,7,30,-1).indexOf(days),n->{
                Runnable change=()->{
                    db.put("days",new int[]{0,1,7,30,-1}[n]);
                    if(n==0)db.remove(-1);else db.history();redraw();
                };
                if(n==0||days<0||(days>0&&n<4&&new int[]{0,1,7,30}[n]<days))confirm("Delete older entries?",change);
                else change.run();
            });
        });
        item(priv,"trash","Clear history","Delete all local transcripts and drafts",()->confirm("Clear history?",()->{db.remove(-1);redraw();}));
        hint(body,"Up to 100 entries are encrypted on this device and pruned when history is opened or written. When history is off, the last bubble result can remain in memory until you dismiss it, the process ends or a new result replaces it.");
        hint(body,"Just Talk does not store recordings or request internet access. Your speech provider may use its own network connection if you select Android default. No account or weekly word quota.");
        section(body,"Just Talk");
        hint(body,"Android preview 0.1.0 · Built for Android 13 and later.");
    }
}
