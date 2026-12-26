package com.foco.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Set;

public class Bloqueio extends AccessibilityService {
  private Set<String> launchers() {
    Set<String> s = new HashSet<>();
    Intent i = new Intent(Intent.ACTION_MAIN);
    i.addCategory(Intent.CATEGORY_HOME);
    for (ResolveInfo r : getPackageManager().queryIntentActivities(i, 0)) {
      if (r.activityInfo != null && r.activityInfo.packageName != null) {
        s.add(r.activityInfo.packageName);
      }
    }
    return s;
  }

  private boolean temDesinstalar(AccessibilityNodeInfo n) {
    if (n == null) return false;
    CharSequence t = n.getText();
    if (t != null) {
      String s = t.toString().toLowerCase();
      if (s.equals("desinstalar")
          || s.equals("uninstall")
          || s.contains("desinstalar este app")
          || s.contains("deseja desinstalar")
          || s.contains("uninstall this app")) {
        return true;
      }
    }
    for (int i = 0; i < n.getChildCount(); i++) {
      AccessibilityNodeInfo c = n.getChild(i);
      if (c != null) {
        try {
          if (temDesinstalar(c)) return true;
        } finally {
          c.recycle();
        }
      }
    }
    return false;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e == null || !Foco.ativo(this)) return;

    AccessibilityNodeInfo root = getRootInActiveWindow();
    if (root != null) {
      try {
        if (temDesinstalar(root)) {
          performGlobalAction(GLOBAL_ACTION_HOME);
          Toast.makeText(this, "Desinstalação bloqueada pelo Foco", Toast.LENGTH_SHORT).show();
          return;
        }
      } finally {
        root.recycle();
      }
    }

    CharSequence p = e.getPackageName();
    if (p == null) return;
    String pkg = p.toString();

    if (pkg.equals(getPackageName())) return;

    if (pkg.equals("com.android.settings")
        || pkg.contains("packageinstaller")
        || pkg.equals("com.android.vending")) {
      performGlobalAction(GLOBAL_ACTION_HOME);
      Toast.makeText(this, "Bloqueado pelo Foco", Toast.LENGTH_SHORT).show();
      return;
    }

    if (pkg.equals("com.android.systemui") || launchers().contains(pkg)) return;

    Set<String> selecionados = Foco.lista(this, "bloquear");
    if (!selecionados.contains(pkg)) {
      performGlobalAction(GLOBAL_ACTION_HOME);
      Toast.makeText(this, "Bloqueado pelo Foco", Toast.LENGTH_SHORT).show();
    }
  }

  @Override
  public void onInterrupt() {}
}
