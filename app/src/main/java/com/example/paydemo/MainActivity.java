
package com.example.paydemo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout root, history;
    EditText account, ifsc, amount;
    SharedPreferences prefs;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("demo", MODE_PRIVATE);
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(24,24,24,24);
        root.setBackgroundColor(Color.WHITE);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Pay Demo");
        title.setTextSize(28);
        title.setTextColor(Color.BLUE);
        root.addView(title);

        TextView warning = new TextView(this);
        warning.setText("DEMO ONLY - NOT A REAL PAYMENT");
        warning.setTextColor(Color.RED);
        root.addView(warning);

        account = field("Account Number");
        ifsc = field("IFSC Code");
        amount = field("Amount ₹");

        Button pay = new Button(this);
        pay.setText("Simulate Payment");
        root.addView(pay);
        pay.setOnClickListener(v -> payDemo());

        TextView heading = new TextView(this);
        heading.setText("Demo Transaction History");
        heading.setTextSize(20);
        root.addView(heading);

        history = new LinearLayout(this);
        history.setOrientation(1);
        root.addView(history);
        showHistory();
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        root.addView(e);
        return e;
    }

    void payDemo() {
        String a = account.getText().toString().trim();
        String f = ifsc.getText().toString().trim();
        String m = amount.getText().toString().trim();

        if(a.length()<6 || f.length()<4 || m.isEmpty()) {
            Toast.makeText(this,"Enter all details",Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double value = Double.parseDouble(m);
            if(value<=0) throw new Exception();

            JSONObject item = new JSONObject();
            item.put("account","****"+a.substring(a.length()-4));
            item.put("ifsc",f);
            item.put("amount",String.format(Locale.US,"%.2f",value));
            item.put("date",new SimpleDateFormat("dd MMM yyyy HH:mm",Locale.getDefault()).format(new Date()));

            JSONArray arr = new JSONArray(prefs.getString("history","[]"));
            arr.put(0,item);
            prefs.edit().putString("history",arr.toString()).apply();
            showHistory();
            share(item);

        } catch(Exception e) {
            Toast.makeText(this,"Invalid amount",Toast.LENGTH_SHORT).show();
        }
    }

    void share(JSONObject x) {
        String receipt = "PAY DEMO RECEIPT\nDEMO ONLY - NO MONEY TRANSFERRED\n"+
            "Status: DEMO SUCCESS\nAmount: ₹"+x.optString("amount")+
            "\nAccount: "+x.optString("account")+
            "\nIFSC: "+x.optString("ifsc")+
            "\nDate: "+x.optString("date");

        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT,receipt);
        startActivity(Intent.createChooser(i,"Share demo receipt"));
    }

    void showHistory() {
        history.removeAllViews();
        try {
            JSONArray arr = new JSONArray(prefs.getString("history","[]"));
            for(int i=0;i<arr.length();i++) {
                JSONObject x=arr.getJSONObject(i);
                TextView t = new TextView(this);
                t.setPadding(12,16,12,16);
                t.setText("DEMO SUCCESS ₹"+x.optString("amount")+
                    "\nAccount: "+x.optString("account")+
                    "\nIFSC: "+x.optString("ifsc")+
                    "\n"+x.optString("date"));
                history.addView(t);
                Button shareBtn = new Button(this);
                shareBtn.setText("Share DEMO Receipt");
                shareBtn.setOnClickListener(v -> share(x));
                history.addView(shareBtn);
            }
        } catch(Exception ignored) {}
    }
}
