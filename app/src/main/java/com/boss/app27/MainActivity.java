package com.boss.app27;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
    protected void onCreate(Bundle b){
        super.onCreate(b);
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"},1);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(Color.BLACK);
        l.setPadding(60,60,60,60);
        TextView t=new TextView(this);
        t.setText("27\nHi Boss");
        t.setTextColor(Color.WHITE);
        t.setTextSize(42);
        t.setGravity(Gravity.CENTER);
        l.addView(t);
        Button b1=new Button(this); b1.setText("1. ALLOW FLOAT OVER APPS");
        b1.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        l.addView(b1);
        Button b2=new Button(this); b2.setText("2. ALLOW SCROLL (ACCESSIBILITY)");
        b2.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(b2);
        Button b3=new Button(this); b3.setText("3. START 27");
        b3.setOnClickListener(v->{ startForegroundService(new Intent(this,OverlayService.class)); finish(); });
        l.addView(b3);
        TextView h=new TextView(this);
        h.setText("\nThen say: Hi 27, what's the time?");
        h.setTextColor(Color.GRAY); h.setGravity(Gravity.CENTER);
        l.addView(h);
        setContentView(l);
    }
}
