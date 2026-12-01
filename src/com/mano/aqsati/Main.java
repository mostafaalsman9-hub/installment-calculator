package com.mano.aqsati;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#08140F"), CARD = Color.parseColor("#132520"), ACC = Color.parseColor("#34D399"),
            TXT = Color.parseColor("#EFFAF5"), SUB = Color.parseColor("#8FAFA4"), GRN = Color.parseColor("#4ADE80"),
            AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#0E3B2E");
    SharedPreferences sp; int tab = 0; LinearLayout body, tabs;
    EditText amount, rate, months, fee, a2, r2, m2;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(double v) { if (Math.abs(v - Math.rint(v)) < 0.005) return String.format(Locale.US, "%,.0f", v); return String.format(Locale.US, "%,.2f", v); }
    EditText num(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); return e; }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return -1; } }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🧮 أقساطي", 30, ACC, true));
        c.addView(tv("احسب القسط والجدول قبل ما توقّع", 14, SUB, false));
        tabs = new LinearLayout(this); c.addView(tabs, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(10));
        setContentView(sv); render();
    }

    void render() {
        tabs.removeAllViews();
        String[] n = {"📄 حاسبة", "⚖️ مقارنة عرضين"};
        for (int i = 0; i < 2; i++) {
            final int k = i;
            TextView t = tv(n[i], 14, tab == i ? Color.BLACK : TXT, true);
            t.setPadding(dp(16), dp(10), dp(16), dp(10)); t.setBackground(bg(tab == i ? ACC : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6));
            t.setOnClickListener(v -> { tab = k; render(); });
            tabs.addView(t, p);
        }
        body.removeAllViews(); if (tab == 0) calc(); else compare();
    }

    void calc() {
        String sA = sp.getString("a", ""), sR = sp.getString("r", ""), sM = sp.getString("m", ""), sF = sp.getString("f", "");
        amount = num("المبلغ (جنيه)"); rate = num("الفايدة السنوية % (اكتب 0 لو بدون فايدة)"); months = num("عدد الشهور"); fee = num("مصاريف إدارية % (اختياري)");
        amount.setText(sA); rate.setText(sR); months.setText(sM); fee.setText(sF);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        f.addView(amount); f.addView(rate); f.addView(months); f.addView(fee);
        body.addView(f);
        TextView go = tv("احسب", 17, Color.BLACK, true); go.setGravity(Gravity.CENTER);
        go.setPadding(dp(14), dp(15), dp(14), dp(15)); go.setBackground(bg(ACC, 16));
        go.setOnClickListener(v -> run());
        body.addView(go, lp(12));
        if (sp.contains("res")) results();
    }

    void run() {
        double A = d(amount), rY = Math.max(0, d(rate)), N = d(months), F = Math.max(0, d(fee));
        if (A <= 0 || N < 1) { Toast.makeText(this, "اكتب المبلغ وعدد الشهور", Toast.LENGTH_LONG).show(); return; }
        sp.edit().putString("a", amount.getText().toString()).putString("r", rate.getText().toString())
                .putString("m", months.getText().toString()).putString("f", fee.getText().toString())
                .putString("res", A + ";" + rY + ";" + N + ";" + F).apply();
        render();
    }

    void results() {
        String[] p = sp.getString("res", "").split(";");
        double A = Double.parseDouble(p[0]), rY = Double.parseDouble(p[1]), N = Double.parseDouble(p[2]), F = Double.parseDouble(p[3]);
        double principal = A * (1 + F / 100), r = rY / 1200.0;
        double pay = r == 0 ? principal / N : principal * r / (1 - Math.pow(1 + r, -N));
        double total = pay * N;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("القسط الشهري", 13, SUB, false));
        s.addView(tv(money(pay) + " ج.م", 28, TXT, true), lp(2));
        s.addView(tv("الإجمالي المدفوع: " + money(total) + " ج.م", 15, AMB, true), lp(6));
        s.addView(tv("المبلغ الأصلي: " + money(A) + " ج.م   •   الفايدة: " + money(total - A) + " ج.م" + (F > 0 ? " (منها مصاريف إدارية " + money(A * F / 100) + ")" : ""), 13, SUB, false), lp(4));
        s.addView(tv("نسبة التكلفة فوق الأصل: " + String.format(Locale.US, "%.1f", (total - A) / A * 100) + "%", 13, ACC, true), lp(4));
        body.addView(s, lp(12));
        body.addView(tv("جدول السداد (أول ١٢ شهر)", 15, TXT, true), lp(14));
        double bal = principal;
        for (int i = 1; i <= Math.min(12, (int) N); i++) {
            double ip = bal * r, pp = pay - ip; if (i == (int) N) { pp = bal; pay = pp + ip; }
            bal -= pp; if (bal < 0.005) bal = 0;
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.VERTICAL); row.setPadding(dp(12), dp(9), dp(12), dp(9)); row.setBackground(bg(CARD, 10));
            row.addView(tv("شهر " + i + "   •   القسط " + money(pay), 14, TXT, true));
            row.addView(tv("منه فايدة " + money(ip) + " وأصل " + money(pp) + "   •   المتبقي " + money(bal), 12, SUB, false), lp(2));
            body.addView(row, lp(6));
        }
        if (N > 12) body.addView(tv("باقي " + ((int) N - 12) + " شهر مش معروضين هنا. الإجمالي فوق شامل كل الشهور.", 12, SUB, false), lp(10));
        body.addView(tv("الحساب بطريقة القسط الثابت (فايدة على المتبقي). لو البنك بيحسب فايدة بسيطة على المبلغ كله، الإجمالي ممكن يختلف، فاسأل عن طريقة الحساب.", 12, SUB, false), lp(10));
    }

    void compare() {
        a2 = num("المبلغ (جنيه)"); r2 = num("الفايدة السنوية %"); m2 = num("عدد الشهور");
        a2.setText(sp.getString("a2", "")); r2.setText(sp.getString("r2", "")); m2.setText(sp.getString("m2", ""));
        body.addView(tv("العرض الأول", 15, ACC, true));
        LinearLayout f1 = new LinearLayout(this); f1.setOrientation(LinearLayout.VERTICAL); f1.addView(a2); f1.addView(r2); f1.addView(m2); body.addView(f1);
        body.addView(tv("العرض التاني", 15, ACC, true), lp(10));
        final EditText b1 = num("المبلغ (جنيه)"), b2 = num("الفايدة السنوية %"), b3 = num("عدد الشهور");
        b1.setText(sp.getString("b1", "")); b2.setText(sp.getString("b2", "")); b3.setText(sp.getString("b3", ""));
        LinearLayout f2 = new LinearLayout(this); f2.setOrientation(LinearLayout.VERTICAL); f2.addView(b1); f2.addView(b2); f2.addView(b3); body.addView(f2);
        TextView go = tv("قارن", 17, Color.BLACK, true); go.setGravity(Gravity.CENTER);
        go.setPadding(dp(14), dp(15), dp(14), dp(15)); go.setBackground(bg(ACC, 16));
        go.setOnClickListener(v -> {
            double A = d(a2), R = Math.max(0, d(r2)), N = d(m2), A3 = d(b1), R3 = Math.max(0, d(b2)), N3 = d(b3);
            if (A <= 0 || N < 1 || A3 <= 0 || N3 < 1) { Toast.makeText(this, "املأ العرضين", Toast.LENGTH_LONG).show(); return; }
            sp.edit().putString("a2", a2.getText().toString()).putString("r2", r2.getText().toString()).putString("m2", m2.getText().toString())
                    .putString("b1", b1.getText().toString()).putString("b2", b2.getText().toString()).putString("b3", b3.getText().toString()).apply();
            double p1 = payOf(A, R, N), p2 = payOf(A3, R3, N3), t1 = p1 * N, t2 = p2 * N3;
            body.addView(tv("النتيجة", 15, TXT, true), lp(16));
            body.addView(card("العرض الأول", p1, t1, A, N, t1 <= t2), lp(8));
            body.addView(card("العرض التاني", p2, t2, A3, N3, t2 < t1), lp(8));
            double diff = Math.abs(t1 - t2);
            body.addView(tv((t1 <= t2 ? "العرض الأول" : "العرض التاني") + " أرخص بإجمالي " + money(diff) + " ج.م على طول المدة.", 14, GRN, true), lp(12));
            body.addView(tv("قارن الإجمالي مش القسط بس: عرض بشهور أكتر قسطه أقل لكن إجماليه أغلى.", 12, SUB, false), lp(6));
        });
        body.addView(go, lp(14));
    }

    double payOf(double A, double rY, double N) { double r = rY / 1200.0; return r == 0 ? A / N : A * r / (1 - Math.pow(1 + r, -N)); }

    LinearLayout card(String name, double pay, double total, double A, double N, boolean best) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12));
        c.setBackground(bg(best ? Color.parseColor("#12402F") : CARD, 12));
        c.addView(tv((best ? "🏆 " : "") + name, 16, TXT, true));
        c.addView(tv("القسط " + money(pay) + " ج.م × " + (int) N + " شهر", 15, ACC, true), lp(3));
        c.addView(tv("الإجمالي " + money(total) + " ج.م   •   الفايدة " + money(total - A) + " ج.م", 13, SUB, false), lp(3));
        return c;
    }
}
