package com.example.paydemo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int blue = Color.rgb(11,87,208);
    private LinearLayout root, historyBox;
    private EditText account, ifsc, amount;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("pay_demo", MODE_PRIVATE);
        buildUi();
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    private void space(LinearLayout box, int h) {
        View v = new View(this); box.addView(v, new LinearLayout.LayoutParams(1,h));
    }
    private EditText field(String hint, int inputType) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setInputType(inputType);
        e.setPadding(28, 12, 28, 12); e.setBackgroundColor(Color.rgb(245,247,250));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = 18; 
        root.addView(e,p); return e;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
        root.addView(b, new LinearLayout.LayoutParams(-1,-2)); return b;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,24,24,32); root.setBackgroundColor(Color.WHITE);
        scroll.addView(root); setContentView(scroll);

        TextView brand = text("Pay Demo", 28, blue, true); root.addView(brand);
        TextView warning = text("DEMO • NOT A REAL PAYMENT", 13, Color.rgb(180,45,45), true);
        warning.setPadding(0,8,0,20); root.addView(warning);
        root.addView(text("Simulated bank transfer",18,Color.BLACK,true)); space(root,12);

        account = field("Account number", 2);
        ifsc = field("IFSC code", Capitalize());
        amount = field("Amount (₹)", 8194);

        Button pay = button("Simulate payment");
        pay.setOnClickListener(v -> makePayment());
        space(root,24);
        root.addView(text("Demo transaction history",20,Color.BLACK,true));
        space(root,8);
        historyBox = new LinearLayout(this); historyBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(historyBox);
        renderHistory();
    }
    private int Capitalize() { return 4097; }

    private void makePayment() {
        String a = account.getText().toString().trim();
        String f = ifsc.getText().toString().trim().toUpperCase(Locale.ROOT);
        String amt = amount.getText().toString().trim();
        if (a.length() < 6 || f.length() < 4 || amt.isEmpty()) {
            Toast.makeText(this,"Enter a valid demo account, IFSC and amount",Toast.LENGTH_LONG).show(); return;
        }
        try {
            double value = Double.parseDouble(amt);
            if (value <= 0 || value > 10000000) throw new NumberFormatException();
            JSONObject item = new JSONObject();
            item.put("account", mask(a)); item.put("ifsc", f); item.put("amount", String.format(Locale.US,"%.2f",value));
            item.put("date", new SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(new Date()));
            item.put("id", "DEMO" + System.currentTimeMillis());
            JSONArray arr = new JSONArray(prefs.getString("history","[]"));
            arr.put(0,item); prefs.edit().putString("history",arr.toString()).apply();
            renderHistory();
            shareReceipt(item);
            Toast.makeText(this,"Demo transaction created. No money was sent.",Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(this,"Enter a valid amount",Toast.LENGTH_SHORT).show();
        }
    }
    private String mask(String s) { return "••••" + s.substring(Math.max(0,s.length()-4)); }
    private void shareReceipt(JSONObject item) {
        String receipt = "PAY DEMO — DEMO RECEIPT\nNOT A REAL PAYMENT • NO MONEY TRANSFERRED\n\nStatus: DEMO SUCCESS\nAmount: ₹" + item.optString("amount") +
                "\nAccount: " + item.optString("account") + "\nIFSC: " + item.optString("ifsc") +
                "\nDate: " + item.optString("date") + "\nReference: " + item.optString("id") +
                "\n\nThis is a simulation only.";
        Intent send = new Intent(Intent.ACTION_SEND); send.setType("text/plain"); send.putExtra(Intent.EXTRA_TEXT,receipt);
        startActivity(Intent.createChooser(send,"Share demo receipt"));
    }
    private void renderHistory() {
        if (historyBox == null) return;
        historyBox.removeAllViews();
        try {
            JSONArray arr = new JSONArray(prefs.getString("history","[]"));
            if (arr.length()==0) { historyBox.addView(text("No demo transactions yet.",14,Color.GRAY,false)); return; }
            for (int i=0;i<arr.length();i++) {
                JSONObject x=arr.getJSONObject(i);
                LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(16,14,16,14); card.setBackgroundColor(Color.rgb(245,247,250));
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,-2); cp.bottomMargin=12; historyBox.addView(card,cp);
                card.addView(text("DEMO SUCCESS  •  ₹"+x.optString("amount"),16,blue,true));
                card.addView(text("Account: "+x.optString("account")+"   IFSC: "+x.optString("ifsc"),13,Color.DKGRAY,false));
                card.addView(text(x.optString("date"),12,Color.GRAY,false));
                Button share = new Button(this); share.setText("Share DEMO receipt");
                share.setOnClickListener(v -> shareReceipt(x)); card.addView(share);
            }
        } catch(Exception ignored) {}
    }
}
