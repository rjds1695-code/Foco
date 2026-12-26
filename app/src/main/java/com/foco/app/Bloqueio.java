package com.foco.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Set;

public class Bloqueio extends AccessibilityService {
  private void coletarTextos(AccessibilityNodeInfo n, StringBuilder sb) {
    if (n == null) return;
    if (n.getText() != null) sb.append(n.getText().toString().toLowerCase()).append('\n');
    if (n.getContentDescription() != null) sb.append(n.getContentDescription().toString().toLowerCase()).append('\n');
    for (int i = 0; i < n.getChildCount(); i++) {
      AccessibilityNodeInfo c = n.getChild(i);
      if (c != null) {
        try {
          coletarTextos(c, sb);
        } finally {
          c.recycle();
        }
      }
    }
  }

  private boolean ehProtegido(String textoTela, Set<String> protegidos) {
    if (textoTela.contains("foco") || textoTela.contains(getPackageName().toLowerCase())) {
      return true;
    }
    android.content.pm.PackageManager pm = getPackageManager();
    for (String pk : protegidos) {
      if (textoTela.contains(pk.toLowerCase())) return true;
      try {
        CharSequence label = pm.getApplicationLabel(pm.getApplicationInfo(pk, 0));
        if (label != null) {
          String nome = label.toString().toLowerCase().trim();
          if (nome.length() >= 2 && textoTela.contains(nome)) return true;
        }
      } catch (Exception ignored) {}
    }
    return false;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e == null || !Foco.ativo(this)) return;

    CharSequence p = e.getPackageName();
    String pkg = p == null ? "" : p.toString();

    if (!pkg.equals(getPackageName()) && Foco.lista(this, "bloquear").contains(pkg)) {
      performGlobalAction(GLOBAL_ACTION_HOME);
      Toast.makeText(this, "Bloqueado pelo Foco", Toast.LENGTH_SHORT).show();
      return;
    }

    Set<String> protegidos = new HashSet<>(Foco.lista(this, "proteger"));
    protegidos.add(getPackageName());

    AccessibilityNodeInfo root = getRootInActiveWindow();
    if (root != null) {
      try {
        StringBuilder sb = new StringBuilder();
        coletarTextos(root, sb);
        String tela = sb.toString();
        boolean acaoDesinstalar = tela.contains("desinstalar")
            || tela.contains("uninstall")
            || pkg.contains("packageinstaller");
        if (acaoDesinstalar && ehProtegido(tela, protegidos)) {
          performGlobalAction(GLOBAL_ACTION_HOME);
          Toast.makeText(this, "Desinstalação bloqueada pelo Foco", Toast.LENGTH_SHORT).show();
        }
      } finally {
        root.recycle();
      }
    }
  }

  @Override
  public void onInterrupt() {}
}
