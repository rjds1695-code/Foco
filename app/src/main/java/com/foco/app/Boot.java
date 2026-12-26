package com.foco.app;
import android.content.*;
public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) { Foco.verificar(c); }
}
