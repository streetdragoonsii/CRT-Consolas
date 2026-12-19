package es.crt.consolas;
import android.app.*;
import android.content.*;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.util.ArrayList;

public class Main extends Activity {
 final int[] rows={0,224,240,288,480,576,720,1080};
 int cursor=0,mask=1,strength=25,pitch=1,edge=10;
 String[] masks={"Sin filtro RGB","RGB vertical","Rejilla CRT","Trama alterna"};
 String config(){return mode+","+level+","+smooth+","+mask+","+strength+","+pitch+","+edge;}
 int lines(){return mode==0?240:rows[mode];}
 int mode=1,level=45;
 boolean arcade=true;
 Layer layer;
 boolean hud=true;
 boolean smooth=true,dirty=false;
 String profile="";
 SharedPreferences saved;
 void save(String name){
  profile=name;dirty=false;
  saved.edit().putString("p."+name,config()).putString("last",name).apply();
  layer.invalidate();Toast.makeText(this,"Guardado: "+name,Toast.LENGTH_SHORT).show();
 }
 void restore(String name){
  String value=saved.getString("p."+name,null);
  if(value==null)return;
  String[] parts=value.split(",");
  mode=Integer.parseInt(parts[0]);if(mode==0)mode=2;level=Integer.parseInt(parts[1]);smooth=Boolean.parseBoolean(parts[2]);
  mask=0;strength=25;pitch=1;edge=0;
  if(parts.length>=7){mask=Integer.parseInt(parts[3]);strength=Integer.parseInt(parts[4]);pitch=Integer.parseInt(parts[5]);edge=Integer.parseInt(parts[6]);}
  profile=name;dirty=false;hud=true;layer.invalidate();
 }
 void createProfile(){
  EditText input=new EditText(this);input.setSingleLine();input.setHint("Ej. Mega Drive");
  input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(24)});
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Nombre de la consola").setView(input)
   .setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).show();
  d.getButton(-1).setOnClickListener(v->{
   String name=input.getText().toString().trim();
   if(name.isEmpty()||saved.contains("p."+name)){input.setError("Elige otro nombre");return;}
   save(name);d.dismiss();
  });
 }
 void choose(){
  ArrayList<String> names=new ArrayList<>();
  for(String k:saved.getAll().keySet())if(k.startsWith("p."))names.add(k.substring(2));
  if(names.isEmpty()){createProfile();return;}
  java.util.Collections.sort(names,String.CASE_INSENSITIVE_ORDER);
  new AlertDialog.Builder(this).setTitle("Cargar perfil").setItems(names.toArray(new String[0]),(d,i)->restore(names.get(i))).show();
 }
 public static class Lines extends Service {
  WindowManager wm; View overlay;
  BroadcastReceiver off=new BroadcastReceiver(){public void onReceive(Context c,Intent i){stopSelf();}};
  public IBinder onBind(Intent i){return null;}
  public void onCreate(){
   super.onCreate();
   NotificationManager nm=getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("crt","Scanlines",NotificationManager.IMPORTANCE_LOW));
   PendingIntent back=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
   startForeground(9,new Notification.Builder(this,"crt").setSmallIcon(android.R.drawable.ic_menu_view)
     .setContentTitle("CRT Consolas").setContentText("Abrir para apagar las lineas").setContentIntent(back).build());
   registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF));
   wm=getSystemService(WindowManager.class);
  }
  public int onStartCommand(Intent i,int flags,int id){
   int n=i.getIntExtra("n",0), power=i.getIntExtra("power",0);
   boolean soft=i.getBooleanExtra("soft",true);
   if(n<=0||!android.provider.Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
   try{
    if(overlay!=null)wm.removeViewImmediate(overlay);
    overlay=new View(this){
     Paint ink=new Paint(); FX fx=new FX();
     protected void onDraw(Canvas c){drawLines(c,ink,getWidth(),getHeight(),n,power,soft);fx.render(c,getWidth(),getHeight(),i.getIntExtra("mask",0),i.getIntExtra("strength",0),i.getIntExtra("pitch",1),i.getIntExtra("edge",0));}
    };
    WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,2038,8|16|256|512,PixelFormat.TRANSLUCENT);
    p.setTitle("CRT Scanlines");
    wm.addView(overlay,p);
   }catch(RuntimeException problem){Toast.makeText(this,"No se pudo mostrar la capa",Toast.LENGTH_LONG).show();stopSelf();}
   return START_NOT_STICKY;
  }
  public void onDestroy(){
   if(overlay!=null&&overlay.isAttachedToWindow())wm.removeViewImmediate(overlay);
   unregisterReceiver(off);super.onDestroy();
  }
 }
 void nativeMode(){
  if(!android.provider.Settings.canDrawOverlays(this)){
   try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}
   catch(RuntimeException e){Toast.makeText(this,"Falta permiso para mostrar sobre otras apps",Toast.LENGTH_LONG).show();}
   return;
  }
  int n=lines();
  if(level>0&&2*n>layer.getHeight()){Toast.makeText(this,"Reduce el numero de lineas",Toast.LENGTH_SHORT).show();return;}
  if(level==0&&(mask==0||strength==0)&&edge==0){finish();return;}
  try{startForegroundService(new Intent(this,Lines.class).putExtra("n",n).putExtra("power",level).putExtra("soft",smooth).putExtra("mask",mask).putExtra("strength",strength).putExtra("pitch",pitch).putExtra("edge",edge));finish();}
    catch(RuntimeException e){Toast.makeText(this,"No se pudo activar",Toast.LENGTH_LONG).show();}
 }
 protected void onResume(){super.onResume();stopService(new Intent(this,Lines.class));}
 void menu(){
  String[] opts={"Cargar perfil","Guardar como nuevo perfil",profile.isEmpty()?"Guardar perfil":"Actualizar "+profile,"Ocultar panel","Salir sin filtro"};
  new AlertDialog.Builder(this).setTitle("Perfiles y vista").setItems(opts,(d,i)->{
   switch(i){case 0:choose();break;case 1:createProfile();break;case 2:if(profile.isEmpty())createProfile();else save(profile);break;case 3:hud=false;break;case 4:finish();}
   layer.invalidate();
  }).show();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().addFlags(128);
  getWindow().getDecorView().setSystemUiVisibility(5894);
  layer=new Layer();setContentView(layer);
  saved=getSharedPreferences("consolas",0);restore(saved.getString("last",""));
 }
 public boolean dispatchKeyEvent(KeyEvent e){
  if(e.getAction()!=KeyEvent.ACTION_DOWN)return super.dispatchKeyEvent(e);
  int k=e.getKeyCode();
  if(k==4){finish();return true;}
  if(k==23||k==66){if(e.getRepeatCount()==0)nativeMode();return true;}
  if(k==82){if(e.getRepeatCount()==0)menu();return true;}
  if(k<19||k>22)return super.dispatchKeyEvent(e);
  if(!hud){hud=true;cursor=0;layer.invalidate();return true;}
  if(k==19||k==20)cursor=(cursor+(k==19?9:1))%10;
  else{
   int d=k==21?-1:1;
   if(cursor>=1&&cursor<=7)dirty=true;
   switch(cursor){
    case 0:if(e.getRepeatCount()==0)arcade=!arcade;break;
    case 1:mode=1+(mode-1+d+rows.length-1)%(rows.length-1);break;
    case 2:level=limit(level+d*5,100);break;
    case 3:if(e.getRepeatCount()==0)smooth=!smooth;break;
    case 4:mask=(mask+d+4)%4;break;
    case 5:strength=limit(strength+d*5,65);break;
    case 6:pitch=1+limit(pitch-1+d,3);break;
    case 7:edge=limit(edge+d*5,60);break;
    case 8:if(e.getRepeatCount()==0)menu();break;
    case 9:hud=false;
   }
  }
  layer.invalidate();return true;
 }
 int limit(int x,int max){return Math.max(0,Math.min(x,max));}
 static class FX{
  Paint paint=new Paint();Shader grid,shade;int last=-1,oldW,oldH,oldEdge;
  void render(Canvas c,int w,int h,int type,int amount,int size,int edge){
   if(type>0&&amount>0){
    int key=type*10000+amount*10+size;
    if(last!=key){
     last=key;
     int a=amount*255/100;
     Bitmap tile=Bitmap.createBitmap(6*size,6*size,Bitmap.Config.ARGB_8888);
     int[] rgb={0xff4747,0x47ff47,0x4747ff};
     for(int y=0;y<6*size;y++)for(int x=0;x<6*size;x++){
      int col=x/size,row=y/size;
      int shift=type==3?(col/3)*3:0;
      boolean gap=type>1&&(row+shift)%6==5;
      tile.setPixel(x,y,gap?Color.argb(a,0,0,0):((a/2)<<24)|rgb[col%3]);
     }
     grid=new BitmapShader(tile,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
    }
    paint.setShader(grid);c.drawRect(0,0,w,h,paint);
   }
   if(edge>0){
    if(w!=oldW||h!=oldH||edge!=oldEdge){
     oldW=w;oldH=h;oldEdge=edge;
     shade=new RadialGradient(0,0,1.414214f,new int[]{0,0,Color.argb(edge*255/100,0,0,0)},new float[]{0,.48f,1},Shader.TileMode.CLAMP);
    }
    paint.setShader(shade);c.save();c.translate(w*.5f,h*.5f);c.scale(w*.5f,h*.5f);c.drawRect(-1,-1,1,1,paint);c.restore();
   }
  }
 }
 protected void onStop(){super.onStop();finish();}
 static double integral(double x){return Math.floor(x)*.5+Math.max(0,x-Math.floor(x)-.5);}
 static void drawLines(Canvas c,Paint p,int w,int h,int n,int level,boolean smooth){
  boolean valid=n>0&&2*n<=h;
   if(valid)for(int y=0;y<h;y++){
    double a=(double)y*n/h,b=(double)(y+1)*n/h;
    double coverage=smooth?(integral(b)-integral(a))/(b-a):(((a+b)*.5)%1>=.5?1:0);
    p.setColor(Color.argb((int)Math.round(2.55*level*coverage),0,0,0));
    c.drawRect(0,y,w,y+1,p);
   }

 }
 class Layer extends View{
  FX fx=new FX();
  Paint p=new Paint();
  int[] colors={0xffeeeeee,0xffffd446,0xff38dacc,0xff36c777,0xffd24f99,0xffef5348,0xff3754ba};
  Bitmap chart=makeChart();
  Bitmap makeChart(){
   Bitmap b=Bitmap.createBitmap(320,224,Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(b);Paint q=new Paint();
   c.drawColor(0xff0a1021);
   q.setColor(0xff304562);
   for(int x=0;x<320;x+=16)c.drawRect(x,0,x+1,224,q);
   for(int y=0;y<224;y+=16)c.drawRect(0,y,320,y+1,q);
   for(int i=0;i<7;i++){
    q.setColor(colors[i]);c.drawRect(20+i*40,32,60+i*40,68,q);
    c.drawRect(20+i*40,23,60+i*40,26,q);
   }
   for(int i=0;i<16;i++){
    int g=i*17;q.setColor(Color.rgb(g,g,g));c.drawRect(32+16*i,160,48+16*i,184,q);
   }
   for(int k=0;k<2;k++){
    int x=24+k*200;
    for(int y=0;y<64;y++)for(int u=0;u<72;u++){
     int step=1+u/24;
     b.setPixel(x+u,80+y,((u/step+(y<32?0:y/step))%2==0)?0xffeeeeee:0xff101523);
    }
   }
   q.setStyle(Paint.Style.STROKE);q.setColor(0xfff0f3ff);
   c.drawRect(4,4,315,219,q);c.drawOval(118,72,202,152,q);
   q.setColor(0xff51f8c3);c.drawOval(126,80,194,144,q);
   c.drawLine(104,112,216,112,q);c.drawLine(160,72,160,152,q);
   q.setStyle(Paint.Style.FILL);q.setTypeface(Typeface.MONOSPACE);q.setTextSize(10);
   c.drawText("P1   ARCADE   320 x 224",21,18,q);
   c.drawText("01   RGB   /   FOCUS   /   BLACK LEVEL",24,204,q);
   return b;
  }
  Layer(){super(Main.this);}
  protected void onDraw(Canvas c){
   int w=getWidth(),h=getHeight(),n=lines();
   p.setAntiAlias(false);
   if(arcade){
    c.drawColor(0xff080e17);
    int l=(w-h*4/3)/2;
    c.drawBitmap(chart,null,new Rect(l,0,w-l,h),null);
   }else{
    c.drawColor(0xff131825);
    for(int i=0;i<7;i++){p.setColor(colors[i]);c.drawRect(i*w/7,0,(i+1)*w/7,h*.72f,p);}
    for(int i=0;i<16;i++){int v=i*17;p.setColor(Color.rgb(v,v,v));c.drawRect(i*w/16,h*.72f,(i+1)*w/16,h,p);}
   }
   boolean valid=n>0&&2*n<=h;
   drawLines(c,p,w,h,n,level,smooth);
   fx.render(c,w,h,mask,strength,pitch,edge);
   c.scale(w/1280f,h/720f);
   p.setAntiAlias(true);
   box(c,36,32,178,73,0xff69f1ca);
   label(c,"PREVIEW",55,60,21,0xff082129,true);
   if(!hud)return;
   box(c,745,25,1248,694,0xfa101922);
   label(c,"CRT  /  05",773,69,26,0xff69f1ca,true);
   label(c,(profile.isEmpty()?"Personalizado":shorten(profile))+(dirty?" *":""),942,68,20,0xffd6e1ee,false);
   String[] names={"Carta de ajuste","L\u00edneas","Intensidad","Suavizado","M\u00e1scara","Fuerza RGB","Subp\u00edxel","Bordes","Perfiles","Panel"};
   String[] vals={arcade?"Arcade":"Barras",""+n,level+"%",smooth?"S\u00ed":"No",masks[mask],strength+"%",pitch+" px",edge+"%","Abrir","Ocultar"};
   for(int r=0;r<10;r++){
    int y=93+r*45;
    boolean focus=r==cursor;
    if(focus)box(c,759,y,1234,y+42,0xff69f1ca);
    int color=focus?0xff082129:0xffe6eef7;
    label(c,names[r],775,y+29,20,color,focus);
    String v=focus?"\u2039  "+vals[r]+"  \u203a":vals[r];
    label(c,v,1214,y+29,20,focus?color:0xffa6bbce,focus,true);
   }
   String info=!valid&&level>0?"Reduce las l\u00edneas para aplicar":arcade?"Arcade   /   320 x 224   /   4:3":"Barras y escala de grises";
   label(c,info,774,568,17,0xffffd086,false);
   box(c,765,584,1228,638,0xff25473f);
   label(c,"OK    Aplicar a todas las entradas",794,619,22,0xff93ffdf,true);
   label(c,"\u2191 \u2193  Elegir     \u2190 \u2192  Ajustar     Atr\u00e1s  Salir",775,671,19,0xffc7d7e5,false);
  }
  String shorten(String s){return s.length()>17?s.substring(0,16)+"\u2026":s;}
  void box(Canvas c,float x,float y,float end,float bottom,int color){
   p.setColor(color);c.drawRoundRect(x,y,end,bottom,10,10,p);
  }
  void label(Canvas c,String s,float x,float y,int size,int color,boolean bold){label(c,s,x,y,size,color,bold,false);}
  void label(Canvas c,String s,float x,float y,int size,int color,boolean bold,boolean right){
   p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
   c.drawText(s,right?x-p.measureText(s):x,y,p);
  }
 }
}