package org.strike.engine;
import android.app.Activity;
import android.os.Bundle;
import android.opengl.GLSurfaceView;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
public class MainActivity extends Activity {
 static {System.loadLibrary("strike_android");}
 static native void init();
 static native void frame(int w,int h,int steer,boolean boost,float dx,float dy,boolean reset);
 GLSurfaceView gl; volatile boolean left,right,boost; boolean reset; float dx,dy; int pointer=-1; float x,y;
 @Override public void onCreate(Bundle b){super.onCreate(b);menu();}
 void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);}
 void menu(){immersive();LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setBackgroundColor(0xff101620);TextView t=new TextView(this);t.setText("STRIKE STUDIO");t.setTextSize(36);t.setTextColor(0xff80caff);l.addView(t);TextView sub=new TextView(this);sub.setText("ENGINE 0.6  /  ANDROID DEVELOPMENT");sub.setTextColor(0xff9aafc7);l.addView(sub);Button ed=new Button(this);ed.setText("OPEN PROJECT LIBRARY");ed.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff3478b9));ed.setTextColor(Color.WHITE);ed.setOnClickListener(v->startActivity(new android.content.Intent(this,EditorActivity.class)));l.addView(ed);Button play=new Button(this);play.setText("STRIKE SURF  /  TEST PROJECT");play.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff29384a));play.setTextColor(Color.WHITE);play.setOnClickListener(v->play());l.addView(play);setContentView(l);}
 Button control(String label,java.util.function.Consumer<Boolean> action){Button b=new Button(this);b.setText(label);b.setAlpha(.75f);b.setOnTouchListener((v,e)->{int a=e.getActionMasked();if(a==0)action.accept(true);if(a==1||a==3)action.accept(false);return true;});return b;}
 void play(){immersive();FrameLayout root=new FrameLayout(this);gl=new GLSurfaceView(this);gl.setEGLContextClientVersion(2);gl.setEGLConfigChooser(8,8,8,8,16,0);gl.setRenderer(new GLSurfaceView.Renderer(){int w,h;public void onSurfaceCreated(GL10 g,EGLConfig c){init();}public void onSurfaceChanged(GL10 g,int a,int b){w=a;h=b;}public void onDrawFrame(GL10 g){synchronized(MainActivity.this){frame(w,h,(right?1:0)-(left?1:0),boost,dx,dy,reset);dx=dy=0;reset=false;}}});root.addView(gl);gl.setOnTouchListener((v,e)->{int a=e.getActionMasked(),i=e.getActionIndex();if(a==0||a==5){if(pointer==-1){pointer=e.getPointerId(i);x=e.getX(i);y=e.getY(i);}}else if(a==2){int j=e.findPointerIndex(pointer);if(j>=0){synchronized(this){dx+=e.getX(j)-x;dy+=e.getY(j)-y;}x=e.getX(j);y=e.getY(j);}}else if(a==3||((a==1||a==6)&&e.getPointerId(i)==pointer))pointer=-1;return true;});LinearLayout row=new LinearLayout(this);row.addView(control("LEFT",v->left=v));row.addView(control("RIGHT",v->right=v));row.addView(control("BOOST",v->boost=v));Button r=new Button(this);r.setText("RESTART");r.setOnClickListener(v->{synchronized(this){reset=true;}});row.addView(r);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);root.addView(row,p);setContentView(root);}
 @Override protected void onPause(){super.onPause();left=right=boost=false;if(gl!=null)gl.onPause();}
 @Override protected void onResume(){super.onResume();immersive();if(gl!=null)gl.onResume();}
}
