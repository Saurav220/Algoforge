package com.algoforge.probe;

import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;
import com.chaquo.python.*;
import com.chaquo.python.android.AndroidPlatform;

// Standalone development probe. Accepts no user input.
public class Probe extends Activity implements ServiceConnection {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        bindService(new Intent(this,Runner.class),this,BIND_AUTO_CREATE);
    }
    public void onServiceConnected(ComponentName name,IBinder service) {}
    public void onServiceDisconnected(ComponentName name) {}
    public static class Runner extends Service {
        public IBinder onBind(Intent intent) {
            try {
                Python.start(new AndroidPlatform(this));
                PyObject result=Python.getInstance().getModule("builtins").callAttr("sum",new int[]{2,4,6});
                Log.i("ForgeProbe","sum="+result);
            } catch(Throwable t) { Log.e("ForgeProbe","Isolated startup failed",t); }
            return new Binder();
        }
    }
}
