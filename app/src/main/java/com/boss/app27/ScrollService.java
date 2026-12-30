package com.boss.app27;
import android.accessibilityservice.*;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
public class ScrollService extends AccessibilityService {
    public static ScrollService instance;
    protected void onServiceConnected(){ instance=this; }
    public void onAccessibilityEvent(AccessibilityEvent e){}
    public void onInterrupt(){}
    public void scroll(boolean down){
        int w=getResources().getDisplayMetrics().widthPixels;
        int h=getResources().getDisplayMetrics().heightPixels;
        Path p=new Path();
        p.moveTo(w/2, down? h*0.75f : h*0.25f);
        p.lineTo(w/2, down? h*0.25f : h*0.75f);
        dispatchGesture(new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p,0,300)).build(),null,null);
    }
    public void tapCenter(){
        int w=getResources().getDisplayMetrics().widthPixels;
        int h=getResources().getDisplayMetrics().heightPixels;
        Path p=new Path(); p.moveTo(w/2,h/2);
        dispatchGesture(new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p,0,100)).build(),null,null);
    }
}
