package com.foco.app;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.InputType;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int FUNDO = 0xFF05070D, CARTAO = 0xFF0E1422, AZUL = 0xFF2979FF;
    final Handler relogio = new Handler(Looper.getMainLooper());
    LinearLayout tela;
    TextView status, total;
    Anel anel;
    String mostrada = "";
    String aba = "Foco";
    boolean estavaAtivo;
    final Runnable tique = new Runnable() {
        public void run() {
            if (estavaAtivo && !Foco.ativo(Main.this)) { Foco.verificar(Main.this); desenhar(); }
            else contar();
            relogio.postDelayed(this, 1000);
        }
    };

    @Override protected void onResume() { super.onResume(); Foco.verificar(this); desenhar(); relogio.post(tique); }
    @Override protected void onPause() { super.onPause(); relogio.removeCallbacks(tique); }

    SharedPreferences p() { return Foco.prefs(this); }
    void aviso(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    GradientDrawable forma(int cor) {
        GradientDrawable g = new GradientDrawable(); g.setColor(cor); g.setCornerRadius(36); return g;
    }
    TextView texto(String s, int tam, int cor) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(tam); t.setTextColor(cor);
        t.setPadding(8, 16, 8, 16); tela.addView(t); return t;
    }
    EditText campo(String dica, int tipo) {
        EditText e = new EditText(this); e.setHint(dica); e.setInputType(tipo);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.GRAY);
        e.setBackground(forma(CARTAO)); e.setPadding(36, 36, 36, 36); juntar(tela, e); return e;
    }
    Button botao(LinearLayout onde, String s, int cor, Runnable r) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackground(forma(cor)); b.setOnClickListener(v -> r.run()); juntar(onde, b); return b;
    }
    void juntar(LinearLayout onde, android.view.View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            onde.getOrientation() == LinearLayout.VERTICAL ? -1 : 0, -2,
            onde.getOrientation() == LinearLayout.VERTICAL ? 0 : 1);
        lp.setMargins(8, 10, 8, 10); onde.addView(v, lp);
    }

    void desenhar() {
        estavaAtivo = Foco.ativo(this); status = null; total = null; anel = null;
        ScrollView rolagem = new ScrollView(this); rolagem.setBackgroundColor(FUNDO);
        rolagem.setFitsSystemWindows(true);
        tela = new LinearLayout(this); tela.setOrientation(LinearLayout.VERTICAL);
        tela.setPadding(40, 60, 40, 60); rolagem.addView(tela); setContentView(rolagem);
        if (!p().getBoolean("logado", false)) { login(); animar(); return; }
        LinearLayout nav = new LinearLayout(this); tela.addView(nav);
        for (String a : new String[]{"Foco", "Perfil", "Créditos"})
            botao(nav, a, a.equals(aba) ? AZUL : CARTAO, () -> { aba = a; desenhar(); });
        texto(aba, 30, AZUL);
        if (aba.equals("Foco")) foco();
        else if (aba.equals("Perfil")) perfil();
        else { texto("Criado por", 16, Color.GRAY); texto("Juan Guilherme", 32, Color.WHITE); }
        contar(); animar();
    }
    void animar() {
        String agora = p().getBoolean("logado", false) ? aba : "login";
        if (agora.equals(mostrada)) return;
        mostrada = agora;
        for (int n = 0; n < tela.getChildCount(); n++) {
            android.view.View v = tela.getChildAt(n);
            v.setAlpha(0); v.setTranslationY(70);
            v.animate().alpha(1).translationY(0).setStartDelay(n * 60L).setDuration(400).start();
        }
    }
    class Anel extends android.view.View {
        float parte;
        final android.graphics.Paint t = new android.graphics.Paint(1);
        Anel() { super(Main.this); }
        @Override protected void onDraw(android.graphics.Canvas c) {
            float x = getWidth() / 2f, y = getHeight() / 2f, raio = Math.min(x, y) - 30;
            t.setStyle(android.graphics.Paint.Style.STROKE); t.setStrokeWidth(28);
            t.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            t.setColor(CARTAO); c.drawCircle(x, y, raio, t);
            t.setColor(AZUL); c.drawArc(x - raio, y - raio, x + raio, y + raio, -90, 360 * parte, false, t);
        }
    }

    // Login só local: a senha não é guardada nem enviada.
    void login() {
        texto("● Foco", 34, AZUL);
        EditText nome = campo("Nome de usuário", InputType.TYPE_CLASS_TEXT);
        EditText email = campo("Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText senha = campo("Senha (mínimo 6)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        botao(tela, "Entrar", AZUL, () -> {
            String n = nome.getText().toString().trim(), e = email.getText().toString().trim();
            if (n.isEmpty() || !e.contains("@") || senha.length() < 6) { aviso("Preencha os três campos."); return; }
            p().edit().putString("nome", n).putString("email", e).putBoolean("logado", true).apply();
            desenhar();
        });
    }
    void foco() {
        if (Foco.ativo(this)) {
            texto("Foco ativo. Não dá para cancelar.", 16, Color.GRAY);
            anel = new Anel(); tela.addView(anel, new LinearLayout.LayoutParams(-1, 600));
            status = texto("", 44, AZUL); status.setGravity(17);
            total = texto("", 16, Color.GRAY); total.setGravity(17); return;
        }
        if (!ligado()) {
            texto("Ative o Foco em Acessibilidade para bloquear apps.", 16, Color.YELLOW);
            botao(tela, "Abrir Acessibilidade", AZUL, () ->
                startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        }
        botao(tela, "Apps para bloquear de entrar", CARTAO, () -> escolher("bloquear"));
        botao(tela, "Apps para não desinstalar", CARTAO, () -> escolher("proteger"));
        EditText tempo = campo("Tempo", InputType.TYPE_CLASS_NUMBER);
        Spinner un = new Spinner(this);
        un.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Segundos", "Minutos", "Horas"}));
        un.setSelection(1); un.setBackground(forma(0xFF8B98B8)); juntar(tela, un);
        botao(tela, "Iniciar foco", AZUL, () -> {
            long s;
            try { s = Long.parseLong(tempo.getText().toString()) * new int[]{1, 60, 3600}[un.getSelectedItemPosition()]; }
            catch (NumberFormatException e) { s = 0; }
            if (!ligado() && !Foco.dono(this)) { aviso("Ative a Acessibilidade primeiro."); return; }
            if (s < 1 || s > 86400) { aviso("De 1 segundo a 24 horas."); return; }
            final int seg = (int) s;
            new AlertDialog.Builder(this).setMessage("Iniciar? Não dá para cancelar.")
                .setPositiveButton("Iniciar", (d, w) -> { Foco.iniciar(this, seg); desenhar(); })
                .setNegativeButton("Voltar", null).show();
        });
    }
    boolean ligado() {
        String s = android.provider.Settings.Secure.getString(getContentResolver(),
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(getPackageName() + "/");
    }
    void contar() {
        long resta = Math.max(0, (p().getLong("fim", 0) - System.currentTimeMillis() + 999) / 1000);
        int dur = p().getInt("dur", 0);
        long passou = Foco.ativo(this) ? Math.max(0, dur - resta) : 0;
        long t = p().getLong("total", 0) + passou;
        String soma = t / 3600 + "h " + t % 3600 / 60 + "min " + t % 60 + "s";
        if (status != null) status.setText(String.format(Locale.US, "%02d:%02d:%02d", resta / 3600, resta / 60 % 60, resta % 60));
        if (total != null) total.setText(aba.equals("Foco") ? "Total já bloqueado: " + soma : soma);
        if (anel != null && dur > 0) { anel.parte = (float) passou / dur; anel.invalidate(); }
    }
    void perfil() {
        texto(p().getString("nome", "") + "\n" + p().getString("email", ""), 18, Color.WHITE);
        texto("Tempo de apps bloqueados", 16, Color.GRAY);
        total = texto("", 30, AZUL);
        texto("Focos concluídos: " + p().getInt("qtd", 0), 16, Color.GRAY);
        if (Foco.ativo(this)) { texto("Sair só quando o tempo acabar.", 16, Color.GRAY); return; }
        botao(tela, "Sair", CARTAO, () -> { p().edit().putBoolean("logado", false).apply(); desenhar(); });
        botao(tela, "Remover controle do Foco", CARTAO, () -> {
            if (Foco.dono(this)) Foco.dpm(this).clearDeviceOwnerApp(getPackageName());
            aviso("Controle removido.");
        });
    }
    void escolher(String chave) {
        boolean proteger = "proteger".equals(chave);
        String meuPkg = getPackageName();
        android.content.pm.PackageManager pm = getPackageManager();
        android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_MAIN);
        i.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        java.util.TreeMap<String, String> apps = new java.util.TreeMap<>();
        if (proteger) {
            apps.put("Foco (travado)\n" + meuPkg, meuPkg);
        }
        for (android.content.pm.ResolveInfo r : pm.queryIntentActivities(i, 0)) {
            String pk = r.activityInfo.packageName;
            if (!pk.equals(meuPkg) && !pk.equals("com.android.settings")) {
                apps.put(r.loadLabel(pm) + "\n" + pk, pk);
            }
        }
        String[] nomes = apps.keySet().toArray(new String[0]);
        Set<String> sel = new java.util.HashSet<>(Foco.lista(this, chave));
        if (proteger) {
            sel.add(meuPkg);
            sel.addAll(Foco.lista(this, "bloquear"));
        }
        boolean[] marcados = new boolean[nomes.length];
        for (int n = 0; n < nomes.length; n++) {
            marcados[n] = sel.contains(apps.get(nomes[n]));
        }
        String titulo = proteger ? "Apps para não desinstalar" : "Apps para bloquear de entrar";
        String textoOk = proteger ? "Salvar" : "Próximo: não desinstalar";
        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMultiChoiceItems(nomes, marcados, (d, n, m) -> {
                String pk = apps.get(nomes[n]);
                if (proteger && pk.equals(meuPkg)) {
                    marcados[n] = true;
                    ((AlertDialog) d).getListView().setItemChecked(n, true);
                    sel.add(meuPkg);
                    return;
                }
                if (m) sel.add(pk); else sel.remove(pk);
            })
            .setPositiveButton(textoOk, (d, w) -> {
                if (proteger) {
                    sel.add(meuPkg);
                    p().edit().putStringSet("proteger", new java.util.HashSet<>(sel)).apply();
                } else {
                    Set<String> prot = new java.util.HashSet<>(Foco.lista(this, "proteger"));
                    prot.add(meuPkg);
                    prot.addAll(sel);
                    p().edit()
                        .putStringSet("bloquear", new java.util.HashSet<>(sel))
                        .putStringSet("proteger", prot)
                        .apply();
                    escolher("proteger");
                }
            })
            .setNegativeButton("Cancelar", null).show();
    }
}
