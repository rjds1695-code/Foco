package com.foco.app;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class Bloqueio extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence p = e.getPackageName();
        if (p != null && Foco.ativo(this) && Foco.lista(this, "bloquear").contains(p.toString())) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            Toast.makeText(this, "Bloqueado pelo Foco", Toast.LENGTH_SHORT).show();
        }
    }
    @Override public void onInterrupt() {}
}
