package dev.justtalk;

import android.content.*;
import android.content.pm.PackageManager;
import android.security.keystore.*;
import android.util.Base64;
import android.widget.Toast;
import org.json.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

/** Encrypted, bounded on-device retention. No audio files, telemetry or account. */
final class Store {
    static final String KEY = "JustTalkNotes01";
    private final Context ctx;
    final SharedPreferences p;
    static String rescue = "";
    Store(Context context) {
        ctx = context.getApplicationContext();
        p = ctx.getSharedPreferences("talk", Context.MODE_PRIVATE);
    }
    String s(String k,String fallback) { return p.getString(k,fallback); }
    int i(String k,int fallback) { return p.getInt(k,fallback); }
    boolean b(String k,boolean fallback) { return p.getBoolean(k,fallback); }
    void put(String k,Object val) {
        SharedPreferences.Editor e=p.edit();
        if (val instanceof Boolean) e.putBoolean(k,(Boolean) val);
        else if (val instanceof Integer) e.putInt(k,(Integer) val);
        else if (val==null) e.remove(k);
        else e.putString(k,val.toString());
        e.apply();
    }
    String lang() { return s("language",Locale.getDefault().toLanguageTag()); }
    String style(String pkg) { return s("style."+pkg,s("style","Natural")); }
    boolean enabled(String pkg) { return b("allow."+pkg,false) && !Guard.restricted(pkg); }
    boolean keep(String pkg) { return i("days",7)!=0 && !b("private."+pkg,false); }
    int allowedCount() {
        int n=0;
        for (String k:p.getAll().keySet()) if(k.startsWith("allow.") && enabled(k.substring(6))) n++;
        return n;
    }
    String label(String pkg) {
        if (pkg.isEmpty()) return "Just Talk";
        try {
            PackageManager pm=ctx.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg,0)).toString();
        } catch(Exception ignore) { return pkg; }
    }
    long snooze() { return Math.max(0,p.getLong("until",0L)-System.currentTimeMillis()); }
    void snooze(int minutes) { p.edit().putLong("until",minutes==0?0:System.currentTimeMillis()+minutes*60000L).apply(); }
    private SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY)) return (SecretKey)ks.getKey(KEY,null);
        KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(KEY,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build());
        return g.generateKey();
    }
    private void warn(String msg) { Toast.makeText(ctx,msg,Toast.LENGTH_LONG).show(); }
    private String read(String k,String fallback) throws Exception {
        String blob=s(k,"");
        if(blob.isEmpty()) return fallback;
        String[] pair=blob.split(":");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(pair[0],Base64.NO_WRAP)));
        c.updateAAD(k.getBytes(StandardCharsets.UTF_8));
        return new String(c.doFinal(Base64.decode(pair[1],Base64.NO_WRAP)),StandardCharsets.UTF_8);
    }
    private boolean write(String k,String val) {
        try {
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE,key());
            c.updateAAD(k.getBytes(StandardCharsets.UTF_8));
            byte[] data=c.doFinal(val.getBytes(StandardCharsets.UTF_8));
            String blob=Base64.encodeToString(c.getIV(),Base64.NO_WRAP)+":"+Base64.encodeToString(data,Base64.NO_WRAP);
            if (p.edit().putString(k,blob).commit()) return true;
        } catch(Exception ignored) {}
        warn("Could not save locally. Check device storage.");
        return false;
    }
    private Map<String,String> unlocked(String k) throws Exception {
        Map<String,String> out=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        JSONObject obj=new JSONObject(read(k,"{}"));
        for(Iterator<String> it=obj.keys();it.hasNext();) {
            String a=it.next();
            out.put(a,obj.getString(a));
        }
        return out;
    }
    Map<String,String> rules(String k) {
        try { return unlocked(k); }
        catch(Exception ex) {warn("Could not unlock your "+k+".");return Collections.emptyMap();}
    }
    boolean update(String k,String old,String key,String value) {
        try {
            Map<String,String> current=unlocked(k);
            if(old!=null) current.remove(old);
            if(key!=null) {
                if(current.containsKey(key)) {warn("That phrase is already in use.");return false;}
                if(current.size()>=300) {warn("This preview holds up to 300 rules per list.");return false;}
                current.put(key,value);
            }
            return write(k,new JSONObject(current).toString());
        } catch(Exception ex) {warn("Could not update "+k+".");return false;}
    }
    Format formatter() {
        return new Format(rules("dictionary"),rules("snippets"),b("fillers",true),b("commands",true),b("repairs",true));
    }
    private JSONArray recent() throws Exception {
        if(i("days",7)==0){put("history",null);return new JSONArray();}
        JSONArray rows=new JSONArray(read("history","[]")), keep=new JSONArray();
        long oldest=System.currentTimeMillis()-i("days",7)*86400000L;
        for(int x=0;x<rows.length() && keep.length()<100;x++){
            JSONObject r=rows.getJSONObject(x);
            if (i("days",7)<0 || r.optLong("time")>=oldest) keep.put(r);
        }
        if(keep.length()!=rows.length()) write("history",keep.toString());
        return keep;
    }
    JSONArray history() {
        try { return recent(); }
        catch(Exception ex) { warn("History could not be unlocked.");return new JSONArray(); }
    }
    boolean save(String pkg,String raw,String text,String style,long duration,String state) {
        if (!keep(pkg) || text.trim().isEmpty()) return false;
        try {
            JSONArray old=recent(), out=new JSONArray();
            out.put(new JSONObject().put("raw",raw).put("text",text).put("style",style)
                .put("app",label(pkg)).put("time",System.currentTimeMillis()).put("duration",duration).put("state",state));
            for(int x=0;x<old.length() && x<99;x++) out.put(old.get(x));
            return write("history",out.toString());
        } catch(Exception ex) {warn("History unavailable. Keep this draft open.");return false;}
    }
    /** One encrypted draft for a take that is still under review, so a killed process loses nothing. */
    static final String RUN=UUID.randomUUID().toString();
    void pending(String pkg,String raw,String text,String style) {
        if(pkg==null||text==null||text.isBlank()||!keep(pkg)){if(p.contains("pending"))put("pending",null);return;}
        try {
            write("pending",new JSONObject().put("run",RUN).put("pkg",pkg).put("raw",raw).put("text",text)
                .put("style",style).toString());
        } catch(JSONException ignored) {}
    }
    /** Moves a draft left behind by an earlier process into history. */
    boolean recover() {
        if(!p.contains("pending"))return false;
        try {
            JSONObject o=new JSONObject(read("pending","{}"));
            if(RUN.equals(o.optString("run")))return false;
            put("pending",null);
            String text=o.optString("text");
            if(text.isBlank())return false;
            if(!save(o.optString("pkg"),o.optString("raw"),text,o.optString("style"),0,"Recovered"))rescue=text;
            return true;
        } catch(Exception ex) {put("pending",null);return false;}
    }
    void remove(long time) {
        if(time<0) { put("history",null); put("pending",null); rescue="";return; }
        try {
            JSONArray old=recent();
            for(int x=old.length()-1;x>=0;x--) if(old.getJSONObject(x).optLong("time")==time) old.remove(x);
            write("history",old.toString());
        } catch(Exception ex) {warn("Could not update history.");}
    }
    void copy(String text) {
        ClipData clip=ClipData.newPlainText("Just Talk",text);
        android.os.PersistableBundle meta=new android.os.PersistableBundle();
        meta.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE,true);
        clip.getDescription().setExtras(meta);
        ctx.getSystemService(ClipboardManager.class).setPrimaryClip(clip);
    }
}
