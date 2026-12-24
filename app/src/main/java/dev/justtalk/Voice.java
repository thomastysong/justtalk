package dev.justtalk;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.speech.*;
import java.util.*;

/** One user gesture, one bounded recognizer. No automatic provider fallback. */
final class Voice implements RecognitionListener {
    interface Events {
        void status(String status, String words, float level);
        void result(String words, long duration, boolean incomplete);
        /** {@code silence} means nothing was lost: a pause, or a service that was not ready yet. */
        void failure(String why, boolean silence);
    }
    private final Context ctx;
    private final Events sink;
    private final Store store;
    private final Handler main=new Handler(Looper.getMainLooper());
    private SpeechRecognizer sr;
    private long start;
    private boolean closed, finishing, ready;
    private String draft="", status="Starting…";
    private final Runnable watchdog=()->fail("The speech service did not respond. Try again.");
    private final Runnable limit=this::finish;
    Voice(Context context,Events events) {
        ctx=context; sink=events; store=new Store(ctx);
    }
    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED;
    }
    static boolean available(Context c,boolean local) {
        return local ? SpeechRecognizer.isOnDeviceRecognitionAvailable(c) : SpeechRecognizer.isRecognitionAvailable(c);
    }
    void begin(String language) {
        start=SystemClock.elapsedRealtime();
        if(!allowed(ctx)) {fail("Allow microphone access in Just Talk.");return;}
        boolean local=store.b("local",true);
        try {
            if(!available(ctx,local)) {
                fail(local ? "On-device speech unavailable. Check language downloads or choose Android default in Settings."
                           : "No speech service is installed. Check Android voice input settings.");
                return;
            }
            sr=local?SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx):SpeechRecognizer.createSpeechRecognizer(ctx);
            sr.setRecognitionListener(this);
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,language);
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
            if(local) {
                i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
                ArrayList<String> hints=new ArrayList<>(store.rules("dictionary").values());
                if(!hints.isEmpty()) i.putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS,
                    new ArrayList<>(hints.subList(0,Math.min(40,hints.size()))));
            }
            main.postDelayed(watchdog,10000);
            main.postDelayed(limit,300000);
            sink.status(status,"",0);
            sr.startListening(i);
        } catch(RuntimeException e) {fail("Cannot start speech recognition. Check the microphone and speech provider.");}
    }
    void finish() {
        if (closed || finishing || sr==null) return;
        try {
            finishing=true;
            end();
            sr.stopListening();
        } catch(RuntimeException e) { fail("The speech service stopped."); }
    }
    private void end() {
        finishing=true;
        status="Finishing…";
        main.removeCallbacks(watchdog);
        main.postDelayed(watchdog,12000);
        sink.status(status,draft,0);
    }
    void cancel() {
        if(closed) return;
        closed=true;
        main.removeCallbacksAndMessages(null);
        if(sr!=null) {
            try { sr.cancel(); } catch(RuntimeException ignored) {}
            try { sr.destroy(); } catch(RuntimeException ignored) {}
            sr=null;
        }
    }
    private void fail(String why) {fail(why,false);}
    private void fail(String why,boolean silence) {
        if(closed) return;
        if(!draft.isBlank()) {deliver(draft,true);return;}
        cancel();sink.failure(why,silence);
    }
    private void deliver(String text,boolean incomplete) {
        if(closed) return;
        long elapsed=SystemClock.elapsedRealtime()-start;
        cancel();
        sink.result(text,elapsed,incomplete);
    }
    private String first(Bundle b) {
        ArrayList<String> list=b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        return list==null || list.isEmpty() || list.get(0)==null?"":list.get(0);
    }
    public void onReadyForSpeech(Bundle b) {
        if(closed || finishing || ready) return;
        ready=true;
        main.removeCallbacks(watchdog);
        status="Listening";
        sink.status(status,draft,0);
    }
    public void onBeginningOfSpeech() {onReadyForSpeech(null);}
    public void onEndOfSpeech() {if(!closed && !finishing) end();}
    public void onRmsChanged(float rms) {
        if(!closed && ready && !finishing) sink.status(status,draft,Math.max(0,Math.min(1,(rms+2)/13)));
    }
    public void onPartialResults(Bundle b) {
        if(closed) return;
        String value=first(b);
        if(!value.isBlank()) draft=value;
        sink.status(status,draft,0);
    }
    public void onResults(Bundle b) {
        if(closed) return;
        String value=first(b);
        if(value.isBlank()) fail("No words detected. Try a little closer to the mic.",true);
        else deliver(value,false);
    }
    public void onError(int reason) {
        String msg=switch(reason) {
            case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Download this language in your Android speech provider, or choose another language.";
            case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> "This provider does not support that language.";
            case SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No words detected. Tap the mic to retry.";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognition is busy. Wait a moment, then retry.";
            case SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Connection interrupted. Check the speech engine in Settings.";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS, SpeechRecognizer.ERROR_AUDIO -> "Check microphone access and the system mic switch.";
            default -> "Speech recognition failed ("+reason+"). You can retry or change the engine.";
        };
        fail(msg,reason==SpeechRecognizer.ERROR_NO_MATCH||reason==SpeechRecognizer.ERROR_SPEECH_TIMEOUT
            ||reason==SpeechRecognizer.ERROR_RECOGNIZER_BUSY||reason==SpeechRecognizer.ERROR_SERVER_DISCONNECTED);
    }
    public void onBufferReceived(byte[] b) {}
    public void onEvent(int i,Bundle b) {}
}
