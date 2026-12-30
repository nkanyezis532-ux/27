package com.boss.app27;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.*;
public class OverlayService extends Service implements TextToSpeech.OnInitListener {
    WindowManager wm; TextView ball; WindowManager.LayoutParams p;
    TextToSpeech tts; SpeechRecognizer sr; boolean listening=false;
    public IBinder onBind(Intent i){return null;}
    public void onCreate(){
        super.onCreate();
        NotificationChannel ch=new NotificationChannel("27","27",NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        startForeground(1,new Notification.Builder(this,"27").setContentTitle("27 is awake").setContentText("Tap the ball and talk").setSmallIcon(android.R.drawable.ic_btn_speak_now).build());
        tts=new TextToSpeech(this,this);
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        ball=new TextView(this); ball.setText("27"); ball.setTextColor(Color.WHITE);
        ball.setTextSize(20); ball.setGravity(Gravity.CENTER);
        ball.setBackgroundColor(Color.parseColor("#7C3AED"));
        p=new WindowManager.LayoutParams(160,160,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.START; p.x=50; p.y=300;
        ball.setOnTouchListener(new View.OnTouchListener(){
            int sx,sy; float tx,ty; long t;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){sx=p.x;sy=p.y;tx=e.getRawX();ty=e.getRawY();t=System.currentTimeMillis();}
                if(e.getAction()==MotionEvent.ACTION_MOVE){p.x=sx+(int)(e.getRawX()-tx);p.y=sy+(int)(e.getRawY()-ty);wm.updateViewLayout(ball,p);}
                if(e.getAction()==MotionEvent.ACTION_UP && System.currentTimeMillis()-t<250) listen();
                return true;
            }
        });
        wm.addView(ball,p);
    }
    public void onInit(int s){ speak("Hi Boss, 27 is ready. Tap me and talk."); }
    void speak(String txt){ ball.setText("27"); if(tts!=null) tts.speak(txt,TextToSpeech.QUEUE_FLUSH,null,"27"); }
    void listen(){
        if(listening) return; listening=true; ball.setText("...");
        if(sr!=null) sr.destroy();
        sr=SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(new RecognitionListener(){
            public void onResults(Bundle r){
                listening=false;
                ArrayList<String> a=r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if(a!=null && !a.isEmpty()) command(a.get(0).toLowerCase());
                else speak("I did not hear you Boss");
            }
            public void onError(int e){ listening=false; speak("Try again Boss"); }
            public void onReadyForSpeech(Bundle b){} public void onBeginningOfSpeech(){}
            public void onRmsChanged(float v){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){} public void onPartialResults(Bundle b){} public void onEvent(int i,Bundle b){}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault());
        sr.startListening(i);
    }
    void command(String c){
        if(c.contains("time")) speak("It is "+new SimpleDateFormat("h:mm a").format(new Date()));
        else if(c.contains("date")||c.contains("day")) speak(new SimpleDateFormat("EEEE, d MMMM yyyy").format(new Date()));
        else if(c.contains("scroll down")){ if(ScrollService.instance!=null)ScrollService.instance.scroll(true); speak("Scrolling down"); }
        else if(c.contains("scroll up")){ if(ScrollService.instance!=null)ScrollService.instance.scroll(false); speak("Scrolling up"); }
        else if(c.contains("tap")||c.contains("click")){ if(ScrollService.instance!=null)ScrollService.instance.tapCenter(); speak("Tapped"); }
        else if(c.contains("back")){ if(ScrollService.instance!=null)ScrollService.instance.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK); }
        else if(c.contains("home")){ if(ScrollService.instance!=null)ScrollService.instance.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME); }
        else if(c.startsWith("open ")) openApp(c.replace("open ","").trim());
        else if(c.contains("hello")||c.contains("hi")) speak("Hi Boss, I am here");
        else speak("You said: "+c+". Try open WhatsApp, scroll down, or what's the time");
    }
    void openApp(String name){
        PackageManager pm=getPackageManager();
        Intent main=new Intent(Intent.ACTION_MAIN); main.addCategory(Intent.CATEGORY_LAUNCHER);
        for(ResolveInfo ri: pm.queryIntentActivities(main,0)){
            String label=ri.loadLabel(pm).toString().toLowerCase();
            if(label.contains(name)){
                Intent i=pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i);
                speak("Opening "+label); return;
            }
        }
        speak("I cannot find "+name);
    }
    public void onDestroy(){ if(ball!=null)wm.removeView(ball); if(tts!=null)tts.shutdown(); super.onDestroy(); }
}
