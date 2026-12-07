package com.example.paydemo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import java.io.OutputStream;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    final int BLUE=Color.rgb(26,115,232), DARK=Color.rgb(32,33,36), GREY=Color.rgb(95,99,104), BG=Color.rgb(255,255,255), PALE=Color.rgb(241,245,251);
    LinearLayout root,body; EditText name,account,ifsc,amount; SharedPreferences prefs; String screen="home"; LinearLayout receiptCard;
    int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable bg(int color,int rad){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(rad));return d;}
    GradientDrawable stroke(int color,int rad,int edge){GradientDrawable d=bg(color,rad);d.setStroke(dp(1),edge);return d;}
    TextView t(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    void add(LinearLayout p,View v,int h){p.addView(v,new LinearLayout.LayoutParams(-1,h<0?h:dp(h)));}
    void gap(LinearLayout p,int h){add(p,new View(this),h);}
    LinearLayout card(){LinearLayout c=col();pad(c,15,15,15,15);c.setBackground(stroke(Color.WHITE,18,Color.rgb(232,234,237)));return c;}
    TextView action(String s){TextView v=t(s,14,Color.WHITE,true);v.setGravity(Gravity.CENTER);v.setBackground(bg(BLUE,28));pad(v,16,13,16,13);return v;}
    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("paydemo",0);getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);home();}
    void shell(){
        root=col();root.setBackgroundColor(BG);setContentView(root);
        LinearLayout top=row();pad(top,18,12,18,10);
        TextView logo=t("Pay",22,BLUE,true);top.addView(logo);TextView demo=t(" Demo",22,DARK,true);top.addView(demo);
        View spacer=new View(this);top.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
        TextView avatar=t("P",16,BLUE,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(bg(Color.rgb(232,240,254),30));top.addView(avatar,new LinearLayout.LayoutParams(dp(38),dp(38)));add(root,top,-2);
        ScrollView scroll=new ScrollView(this);body=col();pad(body,16,8,16,18);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();nav.setBackgroundColor(Color.WHITE);pad(nav,10,8,10,8);
        nav.addView(nav("⌂","Home",screen.equals("home")),new LinearLayout.LayoutParams(0,dp(52),1));
        nav.addView(nav("◷","Activity",screen.equals("history")),new LinearLayout.LayoutParams(0,dp(52),1));
        nav.addView(nav("▣","Profile",false),new LinearLayout.LayoutParams(0,dp(52),1));add(root,nav,-2);
    }
    TextView nav(String icon,String label,boolean active){TextView v=t(icon+"\\n"+label,11,active?BLUE:GREY,true);v.setGravity(Gravity.CENTER);v.setOnClickListener(w->{if(label.equals("Activity"))history();else if(label.equals("Home"))home();else new android.app.AlertDialog.Builder(this).setMessage("Pay Demo • DEMO ONLY").setPositiveButton("OK",null).show();});return v;}
    void home(){
        screen="home";shell();
        LinearLayout search=row();search.setBackground(bg(PALE,28));pad(search,16,13,16,13);
        search.addView(t("⌕   Search people, bills & services",14,GREY,false));add(body,search,48);gap(body,16);
        LinearLayout banner=col();pad(banner,17,16,17,16);banner.setBackground(bg(Color.rgb(232,240,254),18));
        add(banner,t("PAY DEMO",11,BLUE,true),-2);gap(banner,5);add(banner,t("Payments made simple",21,DARK,true),-2);gap(banner,4);
        add(banner,t("Demo wallet • No real money involved",12,GREY,false),-2);gap(banner,12);
        TextView badge=t("DEMO ONLY  ·  NOT A REAL PAYMENT",10,Color.rgb(180,70,40),true);add(banner,badge,-2);add(body,banner,-2);gap(body,19);
        add(body,t("People",18,DARK,true),-2);gap(body,12);
        LinearLayout people=row();
        people.addView(person("＋","New","Transfer"),new LinearLayout.LayoutParams(0,-2,1));
        people.addView(person("A","Alex","Demo"),new LinearLayout.LayoutParams(0,-2,1));
        people.addView(person("R","Rahul","Demo"),new LinearLayout.LayoutParams(0,-2,1));
        people.addView(person("S","Sara","Demo"),new LinearLayout.LayoutParams(0,-2,1));
        people.addView(person("⋯","More",""),new LinearLayout.LayoutParams(0,-2,1));body.addView(people);gap(body,20);
        add(body,t("Businesses & bills",18,DARK,true),-2);gap(body,12);
        LinearLayout services=card();
        LinearLayout sr=row();
        sr.addView(service("▣","Mobile\\nrecharge"),new LinearLayout.LayoutParams(0,-2,1));
        sr.addView(service("⌂","Electricity"),new LinearLayout.LayoutParams(0,-2,1));
        sr.addView(service("▤","DTH"),new LinearLayout.LayoutParams(0,-2,1));
        sr.addView(service("＋","More"),new LinearLayout.LayoutParams(0,-2,1));
        services.addView(sr);add(body,services,-2);gap(body,20);
        LinearLayout title=row();title.addView(t("Manage your money",18,DARK,true),new LinearLayout.LayoutParams(0,-2,1));
        title.addView(t("DEMO",10,Color.rgb(180,70,40),true));body.addView(title);gap(body,12);
        LinearLayout bank=card();LinearLayout br=row();
        TextView bankIcon=t("▣",23,BLUE,true);bankIcon.setGravity(Gravity.CENTER);bankIcon.setBackground(bg(Color.rgb(232,240,254),14));br.addView(bankIcon,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout bt=col();pad(bt,12,0,0,0);bt.addView(t("Bank transfer",15,DARK,true));bt.addView(t("Account number & IFSC",12,GREY,false));br.addView(bt,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=t("›",26,GREY,false);br.addView(arrow);bank.addView(br);bank.setOnClickListener(v->transfer());add(body,bank,-2);gap(body,18);
        LinearLayout recent=card();LinearLayout rr=row();rr.addView(t("Recent activity",17,DARK,true),new LinearLayout.LayoutParams(0,-2,1));TextView see=t("See all  ›",12,BLUE,true);see.setOnClickListener(v->history());rr.addView(see);recent.addView(rr);gap(recent,10);
        JSONArray a=records();if(a.length()==0)add(recent,t("No transactions yet",13,GREY,false),-2);else for(int i=Math.max(0,a.length()-3);i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)add(recent,recordRow(o),-2);}
        add(body,recent,-2);gap(body,10);TextView disclaimer=t("DEMO APP • NO BANK CONNECTION • NO MONEY TRANSFERRED",10,GREY,true);disclaimer.setGravity(Gravity.CENTER);add(body,disclaimer,-2);
    }
    View person(String icon,String title,String sub){LinearLayout c=col();c.setGravity(Gravity.CENTER);TextView circle=t(icon,20,BLUE,true);circle.setGravity(Gravity.CENTER);circle.setBackground(stroke(Color.WHITE,50,Color.rgb(218,224,234)));c.addView(circle,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView a=t(title,12,DARK,true);a.setGravity(Gravity.CENTER);pad(a,0,7,0,0);c.addView(a);TextView b=t(sub,10,GREY,false);b.setGravity(Gravity.CENTER);c.addView(b);c.setOnClickListener(v->transfer());return c;}
    View service(String icon,String label){LinearLayout c=col();c.setGravity(Gravity.CENTER);TextView i=t(icon,21,BLUE,true);i.setGravity(Gravity.CENTER);i.setBackground(bg(Color.rgb(242,246,252),15));c.addView(i,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView l=t(label,11,DARK,true);l.setGravity(Gravity.CENTER);pad(l,0,7,0,0);c.addView(l);c.setOnClickListener(v->transfer());return c;}
    EditText field(LinearLayout p,String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(15);e.setTextColor(DARK);e.setHint(hint);e.setInputType(type);e.setBackground(stroke(Color.rgb(250,251,253),13,Color.rgb(218,224,234)));pad(e,13,3,13,3);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(51));lp.bottomMargin=dp(11);p.addView(e,lp);return e;}
    void transfer(){
        screen="transfer";shell();add(body,t("Bank transfer",23,DARK,true),-2);gap(body,5);add(body,t("Enter sample details to create a simulated transaction.",13,GREY,false),-2);gap(body,16);
        LinearLayout c=card();add(c,t("Recipient details",17,DARK,true),-2);gap(c,13);
        name=field(c,"Recipient name (optional)",InputType.TYPE_CLASS_TEXT);
        account=field(c,"Account number",InputType.TYPE_CLASS_NUMBER);
        ifsc=field(c,"IFSC code (e.g. DEMO0001234)",InputType.TYPE_CLASS_TEXT);
        ifsc.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.AllCaps()});
        amount=field(c,"Amount in ₹",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);gap(c,4);
        TextView pay=action("Continue • DEMO ONLY");pay.setOnClickListener(v->pay());add(c,pay,50);gap(c,12);
        TextView note=t("DEMO ONLY — NOT A REAL PAYMENT. No money will be transferred.",11,Color.rgb(180,70,40),true);note.setGravity(Gravity.CENTER);add(c,note,-2);add(body,c,-2);
    }
    void pay(){
        String ac=account.getText().toString().trim(),code=ifsc.getText().toString().trim(),amt=amount.getText().toString().trim();
        if(ac.length()<6){account.setError("Enter sample account number");return;}
        if(!code.matches("[A-Z]{4}0[A-Z0-9]{6}")){ifsc.setError("Example: DEMO0001234");return;}
        try{if(Double.parseDouble(amt)<=0)throw new Exception();}catch(Exception e){amount.setError("Enter valid amount");return;}
        try{JSONObject o=new JSONObject();o.put("name",name.getText().toString());o.put("account",ac);o.put("ifsc",code);o.put("amount",amt);o.put("date",new SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(new Date()));o.put("id","DEMO"+System.currentTimeMillis());JSONArray a=records();a.put(o);prefs.edit().putString("history",a.toString()).apply();receipt(o);}catch(Exception e){Toast.makeText(this,"Unable to save demo transaction",0).show();}
    }
    JSONArray records(){try{return new JSONArray(prefs.getString("history","[]"));}catch(Exception e){return new JSONArray();}}
    String mask(String s){return s.length()>4?"••••"+s.substring(s.length()-4):s;}
    void receipt(JSONObject o){
        screen="receipt";shell();LinearLayout c=card();receiptCard=c;c.setGravity(Gravity.CENTER_HORIZONTAL);gap(c,8);
        TextView tick=t("✓",36,Color.rgb(24,128,56),true);tick.setGravity(Gravity.CENTER);tick.setBackground(bg(Color.rgb(230,244,234),50));c.addView(tick,new LinearLayout.LayoutParams(dp(72),dp(72)));gap(c,14);
        add(c,t("Demo payment successful",20,DARK,true),-2);gap(c,5);add(c,t("SIMULATED SUCCESS • NOT A REAL PAYMENT",10,Color.rgb(180,70,40),true),-2);gap(c,18);
        add(c,t("₹"+o.optString("amount"),30,DARK,true),-2);gap(c,16);
        add(c,t("Recipient: "+o.optString("name"),13,GREY,false),-2);gap(c,7);add(c,t("Account: "+mask(o.optString("account")),13,GREY,false),-2);gap(c,7);add(c,t("IFSC: "+o.optString("ifsc"),13,GREY,false),-2);gap(c,7);add(c,t("Date: "+o.optString("date"),13,GREY,false),-2);gap(c,7);add(c,t("Reference: "+o.optString("id"),11,GREY,false),-2);gap(c,18);
        TextView share=action("Share demo receipt");share.setOnClickListener(v->share(o));add(c,share,50);gap(c,10);
        TextView home=action("Back to home");home.setBackground(bg(Color.rgb(232,240,254),28));home.setTextColor(BLUE);home.setOnClickListener(v->home());add(c,home,50);gap(c,10);
        add(c,t("NO MONEY TRANSFERRED",11,Color.rgb(180,70,40),true),-2);add(body,c,-2);
    }
    void saveReceiptScreenshot(){
        if(receiptCard==null)return;
        try{
            int w=receiptCard.getWidth();
            int h=receiptCard.getHeight();
            if(w<=0||h<=0){Toast.makeText(this,"Receipt is not ready yet",Toast.LENGTH_SHORT).show();return;}
            Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(bitmap);receiptCard.draw(canvas);
            ContentValues values=new ContentValues();
            String file="PayDemo-Receipt-"+System.currentTimeMillis()+".png";
            values.put(MediaStore.Images.Media.DISPLAY_NAME,file);
            values.put(MediaStore.Images.Media.MIME_TYPE,"image/png");
            if(Build.VERSION.SDK_INT>=29)values.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/PayDemo");
            Uri uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);
            if(uri==null)throw new Exception("Could not create image");
            OutputStream out=getContentResolver().openOutputStream(uri);
            if(out==null)throw new Exception("Could not save image");
            bitmap.compress(Bitmap.CompressFormat.PNG,100,out);out.close();bitmap.recycle();
            Toast.makeText(this,"Demo receipt screenshot saved to Pictures/PayDemo",Toast.LENGTH_LONG).show();
        }catch(Exception e){Toast.makeText(this,"Could not save screenshot on this device",Toast.LENGTH_LONG).show();}
    }
    void share(JSONObject o){String s="PAY DEMO — DEMO RECEIPT\\nNOT A REAL PAYMENT\\n\\nSIMULATED SUCCESS\\nAmount: ₹"+o.optString("amount")+"\\nRecipient: "+o.optString("name")+"\\nAccount: "+mask(o.optString("account"))+"\\nIFSC: "+o.optString("ifsc")+"\\nDate: "+o.optString("date")+"\\nReference: "+o.optString("id")+"\\n\\nNO MONEY TRANSFERRED.";Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,s);startActivity(Intent.createChooser(i,"Share demo receipt"));}
    View recordRow(JSONObject o){LinearLayout r=row();pad(r,0,10,0,10);TextView ic=t("↗",19,BLUE,true);ic.setGravity(Gravity.CENTER);ic.setBackground(bg(Color.rgb(232,240,254),40));r.addView(ic,new LinearLayout.LayoutParams(dp(40),dp(40)));LinearLayout mid=col();pad(mid,11,0,0,0);mid.addView(t(o.optString("name").isEmpty()?"Demo transfer":o.optString("name"),14,DARK,true));mid.addView(t(o.optString("date"),11,GREY,false));r.addView(mid,new LinearLayout.LayoutParams(0,-2,1));LinearLayout right=col();right.setGravity(Gravity.RIGHT);right.addView(t("₹"+o.optString("amount"),14,DARK,true));TextView sh=t("Share",11,BLUE,true);sh.setGravity(Gravity.RIGHT);sh.setOnClickListener(v->{share(o);});right.addView(sh);r.addView(right);r.setOnClickListener(v->receipt(o));return r;}
    void history(){screen="history";shell();add(body,t("Activity",24,DARK,true),-2);gap(body,5);add(body,t("Your simulated demo transactions",13,GREY,false),-2);gap(body,14);JSONArray a=records();if(a.length()==0){LinearLayout c=card();add(c,t("No activity yet",16,DARK,true),-2);gap(c,5);add(c,t("Your demo transfers will appear here.",13,GREY,false),-2);add(body,c,-2);}else for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o!=null){LinearLayout c=card();c.addView(recordRow(o));add(c,t("DEMO • SIMULATED SUCCESS",10,Color.rgb(24,128,56),true),-2);add(body,c,-2);gap(body,9);}}}
            }
