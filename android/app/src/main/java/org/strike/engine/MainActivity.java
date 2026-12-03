package org.strike.engine;

import android.app.*;
import android.os.*;
import android.opengl.GLSurfaceView;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import org.json.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MainActivity extends Activity {
 static {System.loadLibrary("strike_android");}
 static native void init();
 static native void frame(int w,int h,int steer,boolean boost,float dx,float dy,boolean reset);
 static native String stats();
 final int BG=0xff10151e,PANEL=0xff1a2331,EDGE=0xff303e50,TEXT=0xffedf3fa,MUTED=0xffa3b3c7,ACCENT=0xff65e3b0;
 GLSurfaceView gl; volatile boolean left,right,boost; boolean reset; float dx,dy; int pointer=-1; float x,y; volatile String telemetry=""; float sensitivity=1; boolean inGame=false; JSONArray projects=new JSONArray(); String selected="STRIKE SURF"; LinearLayout body; TextView hud; Handler handler=new Handler();
 final Runnable tick=new Runnable(){public void run(){if(inGame&&hud!=null){hud.setText(telemetry);handler.postDelayed(this,150);}}};
 @Override public void onCreate(Bundle b){super.onCreate(b);try{projects=new JSONArray(getPreferences(0).getString("projects","[]"));}catch(Exception ignored){} sensitivity=getPreferences(0).getFloat("sensitivity",1);menu("Projects");}
 int d(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);}
 GradientDrawable shape(int color,int stroke,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));if(stroke!=0)g.setStroke(d(1),stroke);return g;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 void pad(View v,int n){v.setPadding(d(n),d(n),d(n),d(n));}
 void gap(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(l.getOrientation()==1?1:d(n),l.getOrientation()==1?d(n):1));}
 TextView button(String s,boolean primary,Runnable action){TextView t=text(s,14,primary?BG:TEXT,true);t.setGravity(Gravity.CENTER);t.setMinHeight(d(42));t.setPadding(d(14),d(8),d(14),d(8));t.setBackground(shape(primary?ACCENT:PANEL,primary?0:EDGE,9));t.setOnClickListener(v->action.run());return t;}
 void menu(String page){stopGame();immersive();LinearLayout root=row();root.setBackgroundColor(BG);LinearLayout nav=col();pad(nav,12);nav.setBackgroundColor(PANEL);root.addView(nav,new LinearLayout.LayoutParams(d(180),-1));nav.addView(text("◆ STRIKE",23,ACCENT,true));nav.addView(text("ENGINE / STUDIO",11,MUTED,true));gap(nav,24);for(String s:new String[]{"Projects","Templates","Settings","About"}){TextView b=button(s,s.equals(page),()->menu(s));nav.addView(b,new LinearLayout.LayoutParams(-1,d(44)));gap(nav,7);}nav.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));nav.addView(text("0.4  •  ALPHA",12,MUTED,true));
 LinearLayout main=col();pad(main,16);root.addView(main,new LinearLayout.LayoutParams(0,-1,1));LinearLayout top=row();top.addView(text(page,25,TEXT,true),new LinearLayout.LayoutParams(0,-2,1));top.addView(text("●  LOCAL WORKSPACE",11,ACCENT,true));main.addView(top);gap(main,10);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=col();scroll.addView(body);main.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 if(page.equals("Projects")){LinearLayout header=row();header.addView(text("Your projects",17,MUTED,true),new LinearLayout.LayoutParams(0,-2,1));header.addView(button("+ New project",true,()->create()));body.addView(header);gap(body,10);card("STRIKE SURF","3D / SURF  •  BUILT-IN DEMO",true,-1);for(int i=0;i<projects.length();i++)card(projects.optString(i),"3D / SURF TEMPLATE  •  LOCAL",false,i);}
 else if(page.equals("Templates")){card("Surf starter","Playable 3D ramp template",true,-1);body.addView(button("Create from template",true,()->create()));gap(body,10);body.addView(text("Blank scenes and other templates are planned.",14,MUTED,false));}
 else if(page.equals("Settings")){body.addView(text("Camera sensitivity",18,TEXT,true));SeekBar bar=new SeekBar(this);bar.setMax(180);bar.setProgress(Math.round((sensitivity-.2f)*100));body.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean u){sensitivity=.2f+p/100f;getPreferences(0).edit().putFloat("sensitivity",sensitivity).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});gap(body,16);body.addView(text("Renderer: OpenGL ES 2.0\nRuntime: C++ / Android\nOrientation: landscape",15,MUTED,false));}
 else{body.addView(text("STRIKE Engine 0.4",23,ACCENT,true));gap(body,12);body.addView(text("Native 3D runtime and project launcher. Local project entries use the Surf template. Scene editing and standalone APK export are not implemented yet.",16,TEXT,false));}setContentView(root);}
 void card(String name,String desc,boolean demo,int index){LinearLayout c=row();pad(c,12);c.setBackground(shape(PANEL,EDGE,12));TextView icon=text("◆",30,ACCENT,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(0xff263c40,0,8));c.addView(icon,new LinearLayout.LayoutParams(d(58),d(58)));gap(c,12);LinearLayout labels=col();labels.addView(text(name,19,TEXT,true));labels.addView(text(desc,11,MUTED,false));c.addView(labels,new LinearLayout.LayoutParams(0,-2,1));c.addView(button("▶ Play",true,()->{selected=name;play();}));if(!demo){gap(c,8);c.addView(button("×",false,()->new AlertDialog.Builder(this).setTitle("Delete project?").setMessage(name).setNegativeButton("Cancel",null).setPositiveButton("Delete",(a,b)->{projects.remove(index);save();menu("Projects");}).show()));}body.addView(c,new LinearLayout.LayoutParams(-1,-2));gap(body,10);}
 void save(){getPreferences(0).edit().putString("projects",projects.toString()).apply();}
 void create(){EditText input=new EditText(this);input.setSingleLine();input.setHint("Project name");new AlertDialog.Builder(this).setTitle("New Surf project").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Create",(a,b)->{String n=input.getText().toString().trim();if(n.isEmpty())return;projects.put(n);save();menu("Projects");}).show();}
 TextView control(String label,java.util.function.Consumer<Boolean> action){TextView b=button(label,false,()->{});b.setBackground(shape(0xbb172332,0xff65e3b0,14));b.setOnTouchListener((v,e)->{int a=e.getActionMasked();if(a==0){action.accept(true);b.setAlpha(.65f);}if(a==1||a==3){action.accept(false);b.setAlpha(1);}return true;});return b;}
 void place(FrameLayout root,View v,int gravity,int w,int h,int margin){FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(w<0?w:d(w),h<0?h:d(h),gravity);p.setMargins(d(margin),d(margin),d(margin),d(margin));root.addView(v,p);}
 void play(){immersive();inGame=true;reset=true;FrameLayout root=new FrameLayout(this);root.setMotionEventSplittingEnabled(true);gl=new GLSurfaceView(this);gl.setEGLContextClientVersion(2);gl.setEGLConfigChooser(8,8,8,8,16,0);gl.setRenderer(new GLSurfaceView.Renderer(){int w,h;public void onSurfaceCreated(GL10 g,EGLConfig c){init();}public void onSurfaceChanged(GL10 g,int a,int b){w=a;h=b;}public void onDrawFrame(GL10 g){synchronized(MainActivity.this){frame(w,h,(right?1:0)-(left?1:0),boost,dx,dy,reset);dx=dy=0;reset=false;telemetry=stats();}}});root.addView(gl);gl.setOnTouchListener((v,e)->{int a=e.getActionMasked(),i=e.getActionIndex();if(a==0||a==5){if(pointer==-1){pointer=e.getPointerId(i);x=e.getX(i);y=e.getY(i);}}else if(a==2){int j=e.findPointerIndex(pointer);if(j>=0){synchronized(this){dx+=(e.getX(j)-x)*sensitivity;dy+=(e.getY(j)-y)*sensitivity;}x=e.getX(j);y=e.getY(j);}}else if(a==3||((a==1||a==6)&&e.getPointerId(i)==pointer))pointer=-1;return true;});
 LinearLayout top=row();top.addView(button("‹ Studio",false,()->menu("Projects")));gap(top,8);TextView title=text(selected,16,TEXT,true);pad(title,10);title.setBackground(shape(0xcc10151e,0,8));top.addView(title);place(root,top,Gravity.TOP|Gravity.LEFT,-2,-2,12);hud=text("Loading…",15,TEXT,true);pad(hud,10);hud.setBackground(shape(0xcc10151e,EDGE,10));place(root,hud,Gravity.TOP|Gravity.RIGHT,-2,-2,12);
 TextView cross=text("+",22,Color.WHITE,true);cross.setGravity(Gravity.CENTER);place(root,cross,Gravity.CENTER,30,30,0);LinearLayout steer=row();steer.addView(control("◀",v->left=v),new LinearLayout.LayoutParams(d(76),d(64)));gap(steer,10);steer.addView(control("▶",v->right=v),new LinearLayout.LayoutParams(d(76),d(64)));place(root,steer,Gravity.BOTTOM|Gravity.LEFT,-2,-2,18);LinearLayout actions=row();actions.addView(button("↻",false,()->{synchronized(this){reset=true;}}),new LinearLayout.LayoutParams(d(54),d(64)));gap(actions,10);actions.addView(control("BOOST",v->boost=v),new LinearLayout.LayoutParams(d(100),d(64)));place(root,actions,Gravity.BOTTOM|Gravity.RIGHT,-2,-2,18);setContentView(root);handler.post(tick);}
 void stopGame(){handler.removeCallbacks(tick);inGame=false;left=right=boost=false;pointer=-1;if(gl!=null){gl.onPause();gl=null;}hud=null;}
 @Override public void onBackPressed(){if(inGame)menu("Projects");else super.onBackPressed();}
 @Override protected void onPause(){super.onPause();left=right=boost=false;pointer=-1;if(gl!=null)gl.onPause();}
 @Override protected void onResume(){super.onResume();immersive();if(gl!=null)gl.onResume();}
 @Override protected void onDestroy(){stopGame();super.onDestroy();}
}
