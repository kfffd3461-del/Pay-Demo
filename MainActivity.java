package com.example.paydemo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int INK = Color.rgb(32, 33, 36);
    private final int MUTED = Color.rgb(95, 99, 104);
    private final int BLUE = Color.rgb(26, 115, 232);
    private final int BG = Color.rgb(246, 248, 252);
    private LinearLayout root, content;
    private EditText accountInput, ifscInput, amountInput, nameInput;
    private SharedPreferences prefs;
    private String page = "home";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("pay_demo", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        showHome();
    }

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private GradientDrawable outline(int color, int radius, int stroke) {
        GradientDrawable d = shape(color, radius); d.setStroke(dp(1), stroke); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setFontFeatureSettings("kern"); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void pad(View v, int l, int t, int r, int b) { v.setPadding(dp(l),dp(t),dp(r),dp(b)); }
    private void add(LinearLayout parent, View child, int h) {
        parent.addView(child, new LinearLayout.LayoutParams(-1, h < 0 ? h : dp(h)));
    }
    private void space(LinearLayout parent, int h) { add(parent, new View(this), h); }
    private TextView button(String label, int bg, int fg) {
        TextView b = text(label, 15, fg, true); b.setGravity(Gravity.CENTER);
        b.setBackground(shape(bg, 28)); pad(b,18,14,18,14); return b;
    }
    private LinearLayout card() {
        LinearLayout c = column(); pad(c,18,18,18,18); c.setBackground(shape(Color.WHITE,22)); return c;
    }
    private void setup(String title, String subtitle) {
        root = column(); root.setBackgroundColor(BG);
        setContentView(root);
        LinearLayout header = row(); pad(header,20,16,20,12);
        TextView logo = text("●", 25, BLUE, true);
        header.addView(logo, new LinearLayout.LayoutParams(dp(34),-2));
        LinearLayout titles = column();
        titles.addView(text("Pay Demo",20,INK,true));
        titles.addView(text("Simple • Safe • Simulated",11,MUTED,false));
        header.addView(titles, new LinearLayout.LayoutParams(0,-2,1));
        TextView avatar = text("P",16,BLUE,true); avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(Color.rgb(232,240,254),40));
        header.addView(avatar,new LinearLayout.LayoutParams(dp(38),dp(38)));
        add(root,header,-2);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        content = column(); pad(content,18,8,18,18); scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav = row(); nav.setBackgroundColor(Color.WHITE); pad(nav,12,10,12,10);
        TextView home = navItem("⌂","Home",page.equals("home"));
        TextView history = navItem("◷","History",page.equals("history"));
        home.setOnClickListener(v -> showHome()); history.setOnClickListener(v -> showHistory());
        nav.addView(home,new LinearLayout.LayoutParams(0,dp(58),1));
        nav.addView(history,new LinearLayout.LayoutParams(0,dp(58),1));
        add(root,nav,-2);
    }
    private TextView navItem(String icon, String label, boolean selected) {
        TextView t = text(icon+"\\n"+label,12,selected?BLUE:MUTED,true); t.setGravity(Gravity.CENTER);
        return t;
    }
    private void showHome() {
        page="home"; setup("Pay Demo","");
        LinearLayout hero = column(); pad(hero,20,20,20,20);
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(232,240,254),Color.rgb(245,248,255)}));
        hero.setBackground(roundGradient(new int[]{Color.rgb(232,240,254),Color.rgb(245,248,255)},22));
        add(hero,text("YOUR DEMO WALLET",11,BLUE,true),-2);
        space(hero,8); add(hero,text("₹ 0.00",32,INK,true),-2);
        space(hero,5); add(hero,text("No real money • No bank connection",12,MUTED,false),-2);
        add(content,hero,-2); space(content,16);

        LinearLayout shortcuts = card();
        add(shortcuts,text("Quick actions",17,INK,true),-2); space(shortcuts,16);
        LinearLayout actions=row();
        actions.addView(shortcut("↗","Pay"),new LinearLayout.LayoutParams(0,-2,1));
        actions.addView(shortcut("▣","Bank"),new LinearLayout.LayoutParams(0,-2,1));
        actions.addView(shortcut("◷","History"),new LinearLayout.LayoutParams(0,-2,1));
        shortcuts.addView(actions); add(content,shortcuts,-2); space(content,16);

        LinearLayout form=card();
        add(form,text("Bank transfer demo",19,INK,true),-2); space(form,5);
        add(form,text("Try a simulated transfer using sample details.",12,MUTED,false),-2);
        space(form,16);
        nameInput=field(form,"Recipient name (optional)",InputType.TYPE_CLASS_TEXT);
        accountInput=field(form,"Account number",InputType.TYPE_CLASS_NUMBER);
        ifscInput=field(form,"IFSC code",InputType.TYPE_CLASS_TEXT);
        ifscInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.AllCaps()});
        amountInput=field(form,"Amount (₹)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        space(form,8);
        TextView pay=button("PAY  •  DEMO ONLY",BLUE,Color.WHITE);
        pay.setOnClickListener(v -> simulatePayment()); add(form,pay,54);
        space(form,12);
        TextView disclaimer=text("DEMO ONLY — NOT A REAL PAYMENT. No money will be transferred.",11,Color.rgb(180,70,40),true);
        disclaimer.setGravity(Gravity.CENTER); add(form,disclaimer,-2);
        add(content,form,-2); space(content,16);

        LinearLayout recent=card();
        LinearLayout rr=row(); rr.addView(text("Recent activity",17,INK,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView see=text("See all",13,BLUE,true); see.setOnClickListener(v->showHistory()); rr.addView(see); recent.addView(rr);
        space(recent,12);
        JSONArray a=history();
        if(a.length()==0) add(recent,text("Your demo transactions will appear here.",13,MUTED,false),-2);
        else {
            for(int i=Math.max(0,a.length()-2);i<a.length();i++) {
                JSONObject o=a.optJSONObject(i); if(o!=null) add(recent,historyRow(o),-2);
            }
        }
        add(content,recent,-2);
    }
    private GradientDrawable roundGradient(int[] colors,int radius) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(dp(radius)); return d;
    }
    private View shortcut(String icon,String label) {
        LinearLayout box=column(); box.setGravity(Gravity.CENTER);
        TextView i=text(icon,23,BLUE,true); i.setGravity(Gravity.CENTER);
        i.setBackground(shape(Color.rgb(241,245,253),48));
        box.addView(i,new LinearLayout.LayoutParams(dp(54),dp(54)));
        TextView l=text(label,12,INK,true); l.setGravity(Gravity.CENTER); pad(l,0,8,0,0); box.addView(l);
        box.setOnClickListener(v->{if(label.equals("History"))showHistory();else if(label.equals("Bank"))accountInput.requestFocus();else amountInput.requestFocus();});
        return box;
    }
    private EditText field(LinearLayout parent,String hint,int type) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setTextSize(15); e.setTextColor(INK);
        e.setHint(hint); e.setInputType(type); e.setBackground(outline(Color.rgb(250,251,253),14,Color.rgb(218,224,234)));
        pad(e,14,4,14,4); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52)); lp.bottomMargin=dp(11); parent.addView(e,lp);
        return e;
    }
    private void simulatePayment() {
        String account=accountInput.getText().toString().trim();
        String ifsc=ifscInput.getText().toString().trim();
        String amount=amountInput.getText().toString().trim();
        if(account.length()<6){accountInput.setError("Enter a sample account number");accountInput.requestFocus();return;}
        if(!ifsc.matches("[A-Z]{4}0[A-Z0-9]{6}")){ifscInput.setError("Enter IFSC format, e.g. DEMO0001234");ifscInput.requestFocus();return;}
        try { if(Double.parseDouble(amount)<=0) throw new Exception(); }
        catch(Exception ex){amountInput.setError("Enter a valid demo amount");amountInput.requestFocus();return;}
        try {
            JSONObject o=new JSONObject(); o.put("name",nameInput.getText().toString().trim());
            o.put("account",account); o.put("ifsc",ifsc); o.put("amount",amount);
            o.put("date",new SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(new Date()));
            o.put("id","DEMO"+System.currentTimeMillis());
            JSONArray a=history(); a.put(o); prefs.edit().putString("history",a.toString()).apply();
            showReceipt(o);
        } catch(Exception e){Toast.makeText(this,"Could not save demo entry",Toast.LENGTH_SHORT).show();}
    }
    private JSONArray history() {
        try{return new JSONArray(prefs.getString("history","[]"));}catch(Exception e){return new JSONArray();}
    }
    private void showReceipt(JSONObject o) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("✓  Demo transaction created")
            .setMessage("DEMO ONLY — NOT A REAL PAYMENT\\n\\n₹"+o.optString("amount")+"\\nTo: "+(o.optString("name").isEmpty()?"Demo recipient":o.optString("name"))+
                    "\\nAccount: "+mask(o.optString("account"))+"\\nIFSC: "+o.optString("ifsc")+
                    "\\nDate: "+o.optString("date")+"\\n\\nNO MONEY TRANSFERRED")
            .setPositiveButton("Share receipt",(d,w)->share(o))
            .setNegativeButton("Done",(d,w)->showHome()).show();
    }
    private String mask(String s){if(s.length()<=4)return s;return "••••"+s.substring(s.length()-4);}
    private void share(JSONObject o) {
        String receipt="PAY DEMO — DEMO RECEIPT\\nNOT A REAL PAYMENT\\n\\nStatus: SIMULATED SUCCESS\\nAmount: ₹"+o.optString("amount")+
                "\\nRecipient: "+o.optString("name")+"\\nAccount: "+mask(o.optString("account"))+
                "\\nIFSC: "+o.optString("ifsc")+"\\nDate: "+o.optString("date")+
                "\\nReference: "+o.optString("id")+"\\n\\nNO MONEY TRANSFERRED. THIS IS ONLY A DEMONSTRATION.";
        Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,receipt);
        startActivity(Intent.createChooser(i,"Share demo receipt"));
    }
    private View historyRow(JSONObject o) {
        LinearLayout r=row(); pad(r,0,10,0,10);
        TextView icon=text("↗",19,BLUE,true);icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(232,240,254),40));r.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout mid=column();pad(mid,12,0,0,0);
        mid.addView(text(o.optString("name").isEmpty()?"Demo transfer":o.optString("name"),14,INK,true));
        mid.addView(text(o.optString("date"),11,MUTED,false));
        r.addView(mid,new LinearLayout.LayoutParams(0,-2,1));
        r.addView(text("₹"+o.optString("amount"),14,INK,true));
        r.setOnClickListener(v->showReceipt(o)); return r;
    }
    private void showHistory() {
        page="history";setup("","");
        LinearLayout title=column(); add(title,text("Transaction history",23,INK,true),-2);
        space(title,5); add(title,text("All entries are simulated demo records.",12,MUTED,false),-2);
        add(content,title,-2);space(content,14);
        JSONArray a=history();
        if(a.length()==0){LinearLayout c=card();add(c,text("No transactions yet",16,INK,true),-2);space(c,6);add(c,text("Your demo activity will show here after you try a transfer.",13,MUTED,false),-2);add(content,c,-2);}
        else {
            for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o!=null){LinearLayout c=card();c.addView(historyRow(o));TextView tag=text("DEMO • SIMULATED SUCCESS",10,Color.rgb(24,128,56),true);pad(tag,54,0,0,0);c.addView(tag);add(content,c,-2);space(content,10);}}
        }
        TextView clear=button("CLEAR DEMO HISTORY",Color.rgb(232,240,254),BLUE);
        clear.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setMessage("Clear all demo history?").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{prefs.edit().remove("history").apply();showHistory();}).show());
        add(content,clear,50);
    }
}
