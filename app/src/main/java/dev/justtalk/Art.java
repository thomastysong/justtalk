package dev.justtalk;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.animation.ValueAnimator;
import java.util.*;

/** A small vector set shared by the launcher, activity and Android overlay. */
final class Art {
    /** Our windows are hidden from screenshots. Only a debuggable build can lift that, for store pictures, with a marker file. */
    static int secure(android.content.Context c){
        boolean debug=(c.getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0;
        return debug&&new java.io.File(c.getFilesDir(),"ui-test/capture").exists()?0:android.view.WindowManager.LayoutParams.FLAG_SECURE;
    }
    static final int INK=0xff1a1917, ORANGE=0xffff6937, PAPER=0xfff7f6f1;
    static final int[] PALETTE={ORANGE,0xfff4ba40,0xff99dfb5,0xff88c8ff,0xffbaa4fb,0xffff93af};
    static final String[] NAMES={"Ember","Honey","Mint","Sky","Iris","Rose"};
    static int dp(Context c,float n) {return Math.round(n*c.getResources().getDisplayMetrics().density);}
    static GradientDrawable box(Context c,int color,float radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(c,radius));return d;
    }
    static RippleDrawable press(Context c,int color,float radius) {
        return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x227f7f7f),box(c,color,radius),box(c,Color.WHITE,radius));
    }
    static int alpha(int c,int a) {return Color.argb(a,Color.red(c),Color.green(c),Color.blue(c));}
    static int blend(int a,int b,float f) {
        return Color.rgb((int)(Color.red(a)*(1-f)+Color.red(b)*f),(int)(Color.green(a)*(1-f)+Color.green(b)*f),
            (int)(Color.blue(a)*(1-f)+Color.blue(b)*f));
    }
    static class Glyph extends View {
        String glyph; int color; float glyphSize;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Glyph(Context ctx,String glyph,int color,float size) {
            super(ctx);this.glyph=glyph;this.color=color;this.glyphSize=size;
        }
        /** Clickable icons are announced as buttons. */
        @Override public CharSequence getAccessibilityClassName() {
            return isClickable()?android.widget.Button.class.getName():super.getAccessibilityClassName();
        }
        private void line(Canvas c,float... a) {
            Path path=new Path();path.moveTo(a[0],a[1]);
            for(int j=2;j<a.length;j+=2)path.lineTo(a[j],a[j+1]);
            c.drawPath(path,p);
        }
        @Override protected void onDraw(Canvas c) {
            float w=dp(getContext(),glyphSize);
            c.save();c.translate((getWidth()-w)/2,(getHeight()-w)/2);c.scale(w/24,w/24);
            p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.85f);
            p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            switch(glyph) {
                case "logo" -> {
                    p.setStrokeWidth(3.0f);line(c,3,10,3,14);line(c,7.5f,6,7.5f,18);
                    line(c,12,2,12,22);line(c,16.5f,8,16.5f,16);line(c,21,5,21,13);
                }
                case "mic" -> {
                    c.drawRoundRect(8,2,16,15,4,4,p);c.drawArc(5,5,19,19,0,180,false,p);
                    line(c,12,19,12,22);line(c,9.2f,22,14.8f,22);
                }
                case "bubble" -> {
                    c.drawCircle(9.8f,10,7.35f,p);
                    c.drawArc(9,9,22,22,-83,255,false,p);line(c,7,10,7,10);
                    line(c,10,8.4f,10,11.6f);line(c,13,10,13,10);
                }
                case "tools" -> {
                    line(c,3,6,6,6);line(c,12,6,21,6);c.drawCircle(9,6,2.5f,p);
                    line(c,3,12,12,12);line(c,18,12,21,12);c.drawCircle(15,12,2.5f,p);
                    line(c,3,18,6,18);line(c,12,18,21,18);c.drawCircle(9,18,2.5f,p);
                }
                case "history" -> {c.drawArc(3,3,21,21,210,307,false,p);line(c,3,3,3,8,8,8);line(c,12,7,12,12,15.5f,14);}
                case "settings" -> {
                    Path gear=new Path();
                    for(int j=0;j<=32;j++) {
                        float r=(j%4==1||j%4==2)?10:8;
                        double a=(j-1.5)*Math.PI/16;
                        float x=12+r*(float)Math.cos(a),y=12+r*(float)Math.sin(a);
                        if(j==0) gear.moveTo(x,y); else gear.lineTo(x,y);
                    }
                    gear.close();c.drawPath(gear,p);c.drawCircle(12,12,3,p);
                }
                case "check" -> {p.setStrokeWidth(2.4f);line(c,4,12,9.5f,17.5f,20,6.5f);}
                case "x" -> {line(c,5,5,19,19);line(c,19,5,5,19);}
                case "right" -> line(c,9,5,16,12,9,19);
                case "down" -> line(c,6,9,12,15,18,9);
                case "back" -> {line(c,11,4,3,12,11,20);line(c,3,12,21,12);}
                case "add" -> {line(c,5,12,19,12);line(c,12,5,12,19);}
                case "copy" -> {c.drawRoundRect(8,8,21,21,3,3,p);line(c,15,5,15,3,4,3,3,4,3,15,5,15);}
                case "lock" -> {c.drawRoundRect(4,10,20,21,3,3,p);c.drawArc(7,2,17,13,180,180,false,p);
                    line(c,7,7.5f,7,10);line(c,17,7.5f,17,10);line(c,12,15,12,17);}
                case "globe" -> {c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);line(c,3,12,21,12);}
                case "spark" -> {line(c,10,4,12,11,19,13,12,15,10,22,8,15,1,13,8,11,10,4);
                    line(c,18,2,18,8);line(c,15,5,21,5);}
                case "book" -> {c.drawRoundRect(4,3,20,21,2,2,p);line(c,4,17,20,17);line(c,8,7,15,7);line(c,8,11,12,11);}
                case "snippet" -> {line(c,9,3,4,3,4,21,9,21);line(c,15,3,20,3,20,21,15,21);
                    line(c,8,9,16,9);line(c,8,14,13,14);}
                case "apps" -> {for(int x:new int[]{3,14})for(int y:new int[]{3,14})c.drawRoundRect(x,y,x+7,y+7,2,2,p);}
                case "style" -> {line(c,2,19,9,4,16,19);line(c,5,14,13,14);line(c,15,7,22,7);line(c,18.5f,7,18.5f,16);}
                case "pin" -> {line(c,8,3,20,3,18,9,21,14,3,14,6,9,5,3,8,3);line(c,12,14,12,22);}
                case "trash" -> {line(c,3,6,21,6);line(c,9,6,9,3,15,3,15,6);line(c,6,6,7,21,17,21,18,6);line(c,10,10,10,17);line(c,14,10,14,17);}
                case "stop" -> {p.setStyle(Paint.Style.FILL); c.drawRoundRect(5,5,19,19,3,3,p);}
                case "search" -> {c.drawCircle(10.5f,10.5f,7,p);line(c,16,16,21,21);}
                case "retry" -> {c.drawArc(3,3,21,21,203,300,false,p);line(c,3,3,3,9,9,9);}
                case "minus" -> line(c,4,12,20,12);
                case "pause" -> {p.setStrokeWidth(3.7f);line(c,8,5,8,19);line(c,16,5,16,19);}
                case "edit" -> {line(c,3,21,5,15,17,3,21,7,9,19,3,21);line(c,14,6,18,10);}
                case "share" -> {line(c,12,16,12,2);line(c,7,7,12,2,17,7);line(c,4,12,4,21,20,21,20,12);}
                default -> {p.setStyle(Paint.Style.FILL);c.drawCircle(12,12,4,p);}
            }
            c.restore();
        }
    }
    /** Parametric contour ribbons. Only redraw in response to actual mic levels. */
    static final class Waves extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path line=new Path();
        final int accent; float level,phase;
        Waves(Context context,int accent){super(context);this.accent=accent;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void sound(float v) {
            if(ValueAnimator.areAnimatorsEnabled()){level=.68f*level+.32f*v;phase+=.1f;postInvalidateOnAnimation();}
        }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(),h=getHeight(),mid=h*.5f;
            c.save();
            c.scale(1f,h/(1.18f*w),w*.5f,mid);
            p.setShader(new RadialGradient(w*.50f,mid,w*.58f,alpha(accent,64),alpha(accent,0),Shader.TileMode.CLAMP));
            p.setStyle(Paint.Style.FILL);c.drawRect(0,mid-w,w,mid+w,p);p.setShader(null);
            c.restore();
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(.8f,w/590));
            for(int j=0;j<=51;j++) {
                double k=j/51d;
                int a=blend(accent,0xfffff4d6,(float)Math.pow(k,4)*.89f);
                p.setColor(alpha(a,(int)(65+150*k)));
                line.reset();
                for(int ix=0;ix<=180;ix++) {
                    double t=ix/180d;
                    double envelope=.58+.42*Math.pow(Math.sin(2*Math.PI*t+.12),2);
                    double y=Math.sin(t*3.1*Math.PI-1.68+2.25*k+phase*.42)*.75
                        +Math.cos(t*6.25*Math.PI+.4+k*1.7-phase*.8)*.37+(k-.5)*.98;
                    float yy=(float)(mid+envelope*y*h*(.255+level*.114));
                    if(ix==0)line.moveTo(0,yy);else line.lineTo((float)(t*w),yy);
                }
                c.drawPath(line,p);
            }
        }
    }
    static Glyph orb(Context ctx,int size,int accent,String glyph) {
        Glyph g=new Glyph(ctx,glyph,INK,size*.475f);
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{blend(accent,0xfffff8e9,.22f),accent,blend(accent,0xff330900,.09f)});
        d.setShape(GradientDrawable.OVAL); d.setStroke(dp(ctx,1),0x55ffffff);
        g.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),d,null));
        g.setElevation(dp(ctx,5));return g;
    }
}
