package dev.justtalk.fixture;

import android.content.Intent;
import android.os.*;
import android.speech.*;
import java.util.*;

/** Emits a fixed text result. Never opens an audio input. Test APK only. */
public final class CannedSpeech extends RecognitionService {
    private final Handler h=new Handler(Looper.getMainLooper());
    private Callback active;
    private void done(Callback listener) {
        if(listener!=active)return;
        active=null;
        Bundle b=new Bundle();
        b.putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION,
            new ArrayList<>(Collections.singletonList("um meet at 4 pm actually 3 pm")));
        try{listener.results(b);}catch(RemoteException ignored){}
    }
    @Override protected void onStartListening(Intent i,Callback listener){
        // Match the public RecognitionService contract even though this emits text only.
        android.content.AttributionSource caller=listener.getCallingAttributionSource();
        android.content.Context attributed=createContext(new android.content.ContextParams.Builder()
            .setNextAttributionSource(caller).build());
        if(!"dev.justtalk".equals(caller.getPackageName()) ||
            attributed.checkPermission(android.Manifest.permission.RECORD_AUDIO,-1,caller.getUid())
               !=android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {listener.error(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS);}catch(RemoteException ignored){}
            return;
        }
        active=listener;
        try{listener.readyForSpeech(new Bundle());}catch(RemoteException ignored){}
        h.postDelayed(()->done(listener),650);
    }
    @Override protected void onCancel(Callback listener){active=null;}
    @Override protected void onStopListening(Callback listener){done(listener);}
}
