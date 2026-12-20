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
 static boolean english(Context context){
  return context.getSharedPreferences("consolas",0).getBoolean("english",
   !"es".equals(java.util.Locale.getDefault().getLanguage()));
 }
 boolean en;
 String t(String es,String eng){return en?eng:es;}
 static final String[] models={"Sony Trinitron KV-27FV310",
  "Sony Trinitron KV-36FV310",
  "Sony Trinitron KV-13M20",
  "Sony Trinitron KV-20M40",
  "JVC AV-27D302",
  "JVC AV-32D302",
  "JVC AV-36D303",
  "Toshiba 14AF43",
  "Toshiba 20AF46",
  "Panasonic CT-27SL14",
  "Panasonic CT-20SL15",
  "Panasonic CT-32SL15",
  "Philips 27PT543S37A",
  "Philips 20PT6341/37",
  "Philips 27PS55 S121"};
 String maskName(){
  if(mask>=4)return models[mask-4];
  return (en?new String[]{"Off","Vertical RGB","CRT grid","Staggered"}:
    new String[]{"Sin filtro RGB","RGB vertical","Rejilla CRT","Trama alterna"})[mask];
 }
 // Stable profile IDs. Each row describes stripe width, slot period, gap, contrast and tint.
 static class Pattern {
  static final int[][] specs={
   {1,0,0,92,55},{2,0,0,112,38},{1,0,0,76,92},{2,0,0,87,72},
   {1,6,1,100,54},{1,8,2,110,62},{2,10,2,106,65},
   {1,4,1,95,85},{1,6,2,115,75},
   {1,8,1,95,70},{1,5,1,85,80},{2,8,1,110,55},
   {1,7,2,100,65},{1,5,2,95,48},{2,6,1,90,88}
  };
  static int width(int id){return id<4?6:6*specs[id-4][0];}
  static int height(int id){return id<4?6:Math.max(1,specs[id-4][1]);}
  static int pixel(int id,int x,int y,int amount){
   int[] s=id<4?null:specs[id-4];
   int stripe=s==null?x:x/s[0],period=height(id);
   int offset=id==2?0:(stripe/3)*(period/2);
   int gap=s==null?(id==1?0:1):s[2];
   int a=amount*255/100*(s==null?100:s[3])/100;
   if((y+offset)%period>=period-gap)return a<<24;
   int low=s==null?71:s[4];
   return ((a/2)<<24)|(low*0x010101)|(255<<(16-8*(stripe%3)));
  }
 }
 String config(){return mode+","+level+","+(filter!=0)+","+mask+","+strength+","+pitch+","+edge+","+filter+","+model;}
 int lines(){return mode==0?240:rows[mode];}
 int mode=1,level=45;
 boolean arcade=true;
 Layer layer;
 boolean hud=true;
 boolean dirty=false;
 int filter=2,model=-1;
 // Stable model order. Line index, darkness, edge filter, mask strength, scale, vignette.
 static final int[][] presets={
  {1,40,2,20,1,5},{2,45,3,20,1,5},{1,50,4,30,1,15},{2,45,2,25,1,10},
  {1,45,1,25,1,10},{2,40,2,25,1,10},{2,45,4,20,1,15},
  {1,35,3,25,1,10},{2,40,5,20,1,5},
  {2,45,2,20,1,5},{1,40,4,30,1,10},{2,35,3,20,1,5},
  {3,40,1,25,1,10},{3,45,5,20,1,10},{2,40,4,25,1,15}
 };
 void preset(int index){
  model=index;
  int[] v=presets[index];
  mode=v[0];level=v[1];filter=v[2];mask=index+4;strength=v[3];pitch=v[4];edge=v[5];
 }
 boolean modified(){
  if(model<0)return false;
  int[] v=presets[model];
  return mode!=v[0]||level!=v[1]||filter!=v[2]||mask!=model+4||strength!=v[3]||pitch!=v[4]||edge!=v[5];
 }
 String filterName(){
  return (en?new String[]{"Hard","Area","Sharp","Fine","Cosine","Gaussian"}:
    new String[]{"Sin suavizar","Promedio","N\u00edtido","Fino","Coseno","Gaussiano"})[filter];
 }
 String profile="";
 SharedPreferences saved;
 void save(String name){
  profile=name;dirty=false;
  saved.edit().putString("p."+name,config()).putString("last",name).apply();
  layer.invalidate();Toast.makeText(this,t("Guardado: ","Saved: ")+name,Toast.LENGTH_SHORT).show();
 }
 void restore(String name){
  String value=saved.getString("p."+name,null);
  if(value==null)return;
  String[] parts=value.split(",");
  mode=Integer.parseInt(parts[0]);if(mode==0)mode=2;level=Integer.parseInt(parts[1]);filter=parts.length>=8?limit(Integer.parseInt(parts[7]),5):(Boolean.parseBoolean(parts[2])?1:0);
  model=parts.length>=9?Integer.parseInt(parts[8]):-1;
  if(model<0||model>=models.length)model=-1;
  mask=0;strength=25;pitch=1;edge=0;
  if(parts.length>=7){mask=Integer.parseInt(parts[3]);strength=Integer.parseInt(parts[4]);if(mask<0||mask>=models.length+4)mask=0;pitch=Integer.parseInt(parts[5]);edge=Integer.parseInt(parts[6]);}
  profile=name;dirty=false;hud=true;layer.invalidate();
 }
 void createProfile(){
  EditText input=new EditText(this);input.setSingleLine();input.setHint(t("Ej. Mega Drive","e.g. Mega Drive"));
  input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(24)});
  AlertDialog d=new AlertDialog.Builder(this).setTitle(t("Nombre de la consola","Console name")).setView(input)
   .setNegativeButton(t("Cancelar","Cancel"),null).setPositiveButton(t("Guardar","Save"),null).show();
  d.getButton(-1).setOnClickListener(v->{
   String name=input.getText().toString().trim();
   if(name.isEmpty()||saved.contains("p."+name)){input.setError(t("Elige otro nombre","Choose a different name"));return;}
   save(name);d.dismiss();
  });
 }
 void choose(){
  ArrayList<String> names=new ArrayList<>();
  for(String k:saved.getAll().keySet())if(k.startsWith("p."))names.add(k.substring(2));
  if(names.isEmpty()){createProfile();return;}
  java.util.Collections.sort(names,String.CASE_INSENSITIVE_ORDER);
  new AlertDialog.Builder(this).setTitle(t("Cargar perfil","Load profile")).setItems(names.toArray(new String[0]),(d,i)->restore(names.get(i))).show();
 }
 public static class Lines extends Service {
  WindowManager wm; View overlay;
  BroadcastReceiver off=new BroadcastReceiver(){public void onReceive(Context c,Intent i){stopSelf();}};
  public IBinder onBind(Intent i){return null;}
  public void onCreate(){
   super.onCreate();
   NotificationManager nm=getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("crt",english(this)?"Scanlines":"L\u00edneas CRT",NotificationManager.IMPORTANCE_LOW));
   PendingIntent back=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
   startForeground(9,new Notification.Builder(this,"crt").setSmallIcon(android.R.drawable.ic_menu_view)
     .setContentTitle("CRTsim").setContentText(english(this)?"Open to turn off the filter":"Abrir para quitar el filtro").setContentIntent(back).build());
   registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF));
   wm=getSystemService(WindowManager.class);
  }
  public int onStartCommand(Intent i,int flags,int id){
   int n=i.getIntExtra("n",0), power=i.getIntExtra("power",0);
   int soft=i.getIntExtra("filter",2);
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
   }catch(RuntimeException problem){Toast.makeText(this,english(this)?"Overlay unavailable":"No se pudo mostrar la capa",Toast.LENGTH_LONG).show();stopSelf();}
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
   catch(RuntimeException e){Toast.makeText(this,t("Falta permiso para mostrar sobre otras apps","Allow display over other apps"),Toast.LENGTH_LONG).show();}
   return;
  }
  int n=lines();
  if(level>0&&2*n>layer.getHeight()){Toast.makeText(this,t("Reduce el numero de lineas","Choose fewer lines"),Toast.LENGTH_SHORT).show();return;}
  if(level==0&&(mask==0||strength==0)&&edge==0){finish();return;}
  try{startForegroundService(new Intent(this,Lines.class).putExtra("n",n).putExtra("power",level).putExtra("filter",filter).putExtra("mask",mask).putExtra("strength",strength).putExtra("pitch",pitch).putExtra("edge",edge));finish();}
    catch(RuntimeException e){Toast.makeText(this,t("No se pudo activar","Could not enable filter"),Toast.LENGTH_LONG).show();}
 }
 protected void onResume(){super.onResume();stopService(new Intent(this,Lines.class));}
 String installed,available="";
 boolean checking,manual;
 void updateInfo(){
  String msg=t("Instalada: ","Installed: ")+installed+"\n"+
   t("Disponible: ","Available: ")+available+"\n\n"+Updates.LATEST;
  new AlertDialog.Builder(this).setTitle(t("Actualizar CRTsim","Update CRTsim"))
   .setMessage(msg).setNegativeButton(t("Cerrar","Close"),null)
   .setPositiveButton(t("Abrir GitHub","Open GitHub"),(d,k)->{
    try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(Updates.LATEST)));}
    catch(ActivityNotFoundException e){
     new AlertDialog.Builder(this).setMessage(t("Abre este enlace en otro dispositivo:\n","Open this link on another device:\n")+Updates.LATEST).setPositiveButton("OK",null).show();
    }
   }).show();
 }
 void checkUpdates(boolean user){
  if(user){
   manual=true;
   Toast.makeText(this,t("Buscando actualizaciones...","Checking for updates..."),Toast.LENGTH_SHORT).show();
  }
  if(checking)return;
  if(!user&&!Updates.due(System.currentTimeMillis(),saved.getLong("checked",0),saved.getBoolean("failed",false)))return;
  checking=true;
  new Thread(()->{
   String result;
   try{result=Updates.latest();}catch(Exception e){result="";}
   final String latest=result;
   SharedPreferences.Editor edit=saved.edit().putLong("checked",System.currentTimeMillis()).putBoolean("failed",latest.isEmpty());
   if(!latest.isEmpty())edit.putString("release",latest);
   edit.apply();
   runOnUiThread(()->{
    checking=false;
    if(isFinishing()||isDestroyed())return;
    if(!latest.isEmpty())available=Updates.newer(latest,installed)?latest:"";
    layer.invalidate();
    if(manual){
     manual=false;
     if(!latest.isEmpty()&&!available.isEmpty())updateInfo();
     else Toast.makeText(this,latest.isEmpty()?t("No se pudo consultar GitHub","Could not reach GitHub"):t("Ya tienes la \u00faltima versi\u00f3n","You have the latest version"),Toast.LENGTH_LONG).show();
    }
   });
  },"CRTsim-release").start();
 }
 void initUpdates(){
  try{installed=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
  catch(android.content.pm.PackageManager.NameNotFoundException e){return;}
  String last=saved.getString("release","");
  if(Updates.newer(last,installed))available=last;
  checkUpdates(false);
 }
 void menu(){
  String[] opts={t("Cargar perfil","Load profile"),t("Guardar como nuevo perfil","Save as new profile"),profile.isEmpty()?t("Guardar perfil","Save profile"):t("Actualizar ","Update ")+profile,t("Ocultar panel","Hide panel"),t("Salir sin filtro","Exit without filter"),t("Buscar actualizaciones","Check for updates")+(available.isEmpty()?"":"  "+available)};
  new AlertDialog.Builder(this).setTitle(t("Perfiles y vista","Profiles and preview")).setItems(opts,(d,i)->{
   switch(i){case 0:choose();break;case 1:createProfile();break;case 2:if(profile.isEmpty())createProfile();else save(profile);break;case 3:hud=false;break;case 4:finish();break;case 5:checkUpdates(true);break;}
   layer.invalidate();
  }).show();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);en=english(this);getWindow().addFlags(128);
  getWindow().getDecorView().setSystemUiVisibility(5894);
  layer=new Layer();setContentView(layer);
  saved=getSharedPreferences("consolas",0);preset(0);restore(saved.getString("last",""));initUpdates();
 }
 public boolean dispatchKeyEvent(KeyEvent e){
  if(e.getAction()!=KeyEvent.ACTION_DOWN)return super.dispatchKeyEvent(e);
  int k=e.getKeyCode();
  if(k==4){finish();return true;}
  if(k==23||k==66){if(e.getRepeatCount()==0)nativeMode();return true;}
  if(k==82){if(e.getRepeatCount()==0)menu();return true;}
  if(k<19||k>22)return super.dispatchKeyEvent(e);
  if(!hud){hud=true;cursor=0;layer.invalidate();return true;}
  if(k==19||k==20)cursor=(cursor+(k==19?11:1))%12;
  else{
   int d=k==21?-1:1;
   if(cursor<=7)dirty=true;
   switch(cursor){
    case 0:preset(model<0?(d>0?0:models.length-1):(model+d+models.length)%models.length);break;
    case 1:mode=1+(mode-1+d+rows.length-1)%(rows.length-1);break;
    case 2:level=limit(level+d*5,100);break;
    case 3:filter=(filter+d+6)%6;break;
    case 4:mask=(mask+d+models.length+4)%(models.length+4);break;
    case 5:strength=limit(strength+d*5,65);break;
    case 6:pitch=1+limit(pitch-1+d,3);break;
    case 7:edge=limit(edge+d*5,60);break;
    case 8:if(e.getRepeatCount()==0)menu();break;
    case 9:if(e.getRepeatCount()==0){en=!en;saved.edit().putBoolean("english",en).apply();layer.chart=layer.makeChart();}break;
    case 10:if(e.getRepeatCount()==0)arcade=!arcade;break;
    case 11:hud=false;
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

     int tw=Pattern.width(type)*size,th=Pattern.height(type)*size;
     Bitmap tile=Bitmap.createBitmap(tw,th,Bitmap.Config.ARGB_8888);
     for(int y=0;y<th;y++)for(int x=0;x<tw;x++)
      tile.setPixel(x,y,Pattern.pixel(type,x/size,y/size,amount));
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
 // Integrate over each output pixel to handle fractional periods without blurring the video.
 static double integral(double x,double width){
  double k=Math.floor(x);
  return k*width+Math.max(0,Math.min(width,x-k-(.75-width/2)));
 }
 static double coverage(double a,double b,int filter){
  double mid=(a+b)*.5;
  if(filter==0)return mid%1>=.5?1:0;
  if(filter==4)return .5+(Math.cos(2*Math.PI*b)-Math.cos(2*Math.PI*a))/(4*Math.PI*(b-a));
  if(filter==5){
   double total=0;
   for(int i=0;i<16;i++){
    double d=(a+(i+.5)*(b-a)/16)-.75;
    d-=Math.rint(d);
    total+=Math.exp(-d*d/(2*.15*.15));
   }
   return total/16;
  }
  double width=filter==3?.30:.50;
  double value=Math.max(0,Math.min(1,(integral(b,width)-integral(a,width))/(b-a)));
  return filter==2?value*value*(3-2*value):value;
 }
 static void drawLines(Canvas c,Paint p,int w,int h,int n,int level,int filter){
  boolean valid=n>0&&2*n<=h;
   if(valid)for(int y=0;y<h;y++){
    double a=(double)y*n/h,b=(double)(y+1)*n/h;
    double coverage=coverage(a,b,filter);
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
   c.drawText(t("01  RGB  /  ENFOQUE  /  NIVEL DE NEGRO","01   RGB   /   FOCUS   /   BLACK LEVEL"),24,204,q);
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
   drawLines(c,p,w,h,n,level,filter);
   fx.render(c,w,h,mask,strength,pitch,edge);
   c.scale(w/1280f,h/720f);
   p.setAntiAlias(true);
   box(c,36,32,178,73,0xff69f1ca);
   label(c,"PREVIEW",55,60,21,0xff082129,true);
   if(!hud)return;
   box(c,745,25,1248,694,0xfa101922);
   label(c,"CRTsim  "+installed,773,69,26,0xff69f1ca,true);
   label(c,(profile.isEmpty()?t("Personalizado","Custom"):shorten(profile))+(dirty?" *":""),942,68,20,0xffd6e1ee,false);
   String[] names=en?new String[]{"TV model","Lines","Intensity","Smoothing","Mask","RGB strength","Scale","Vignette","Profiles","Language","Test card","Panel"}:
     new String[]{"Modelo TV","L\u00edneas","Intensidad","Suavizado","M\u00e1scara","Fuerza RGB","Escala","Bordes","Perfiles","Idioma","Carta de ajuste","Panel"};
   String[] vals={model<0?t("Personalizado","Custom"):models[model],""+n,level+"%",filterName(),maskName(),strength+"%",pitch+"x",edge+"%",t("Abrir","Open"),en?"English":"Espa\u00f1ol",arcade?"Arcade":t("Barras","Bars"),t("Ocultar","Hide")};
   for(int r=0;r<12;r++){
    int y=85+r*38;
    boolean focus=r==cursor;
    if(focus)box(c,759,y,1234,y+36,0xff69f1ca);
    int color=focus?0xff082129:0xffe6eef7;
    label(c,names[r],775,y+26,20,color,focus);
    String v=focus?"\u2039  "+vals[r]+"  \u203a":vals[r];
    label(c,v,1214,y+26,(r==4||r==0)?17:20,focus?color:0xffa6bbce,focus,true);
   }
   String info=!valid&&level>0?t("Reduce las l\u00edneas para aplicar","Choose fewer lines"):arcade?"Arcade   /   320 x 224   /   4:3":t("Barras y escala de grises","Color bars and grayscale");
   if(cursor==4&&mask>=4&&valid)info=(mask-3)+" / "+models.length+"     "+(mask<8?t("Rejilla de apertura","Aperture grille"):t("M\u00e1scara de ranuras","Slot mask"));
   if(cursor==0&&valid)info=(model<0?"":(model+1)+"/15   ")+(modified()?t("Ajustado","Edited"):t("M\u00e1scara + l\u00edneas","Mask + lines"))+"   /   "+n+"   /   "+filterName();
   if(cursor==3&&valid)info=t("Paso: ","Pitch: ")+Math.round(100.0*h/n)/100.0+" px   /   "+filterName();
   if(!available.isEmpty()&&valid)info="CRTsim "+available+t(" disponible  /  Perfiles > Buscar"," available  /  Profiles > Check");
   label(c,info,774,568,17,0xffffd086,false);
   box(c,765,584,1228,638,0xff25473f);
   label(c,t("OK    Aplicar a todas las entradas","OK    Apply to all inputs"),794,619,22,0xff93ffdf,true);
   label(c,t("\u2191 \u2193  Elegir     \u2190 \u2192  Ajustar     Atr\u00e1s  Salir","\u2191 \u2193  Select     \u2190 \u2192  Adjust     Back  Exit"),775,671,19,0xffc7d7e5,false);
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
