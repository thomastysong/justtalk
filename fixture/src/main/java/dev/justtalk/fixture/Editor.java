package dev.justtalk.fixture;

import android.app.*;
import android.content.*;
import android.os.*;
import android.text.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

/** A completely separate app with a standard Android EditText. No real user content. */
public final class Editor extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout col=new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);col.setPadding(48,150,48,0);
        TextView title=new TextView(this);title.setText("Fixture Notes");title.setTextSize(24);col.addView(title);
        EditText editor=new EditText(this);editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editor.setHint("Type a note");editor.setMinLines(2);col.addView(editor);
        editor.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int i,int n,int j){}
            public void onTextChanged(CharSequence s,int i,int n,int j){
                Intent result=new Intent("dev.justtalk.fixture.DELIVERED")
                    .setPackage("dev.justtalk").putExtra("correct",s.toString().equals("Meet at 3 pm.")).putExtra("text",s.toString());
                sendBroadcast(result);
            }
            public void afterTextChanged(Editable value){}
        });
        setContentView(col);editor.requestFocus();
        editor.postDelayed(()->getSystemService(InputMethodManager.class).showSoftInput(editor,0),350);
    }
}
