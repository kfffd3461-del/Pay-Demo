package com.example.paydemo;

import android.app.Activity;
import android.app.AlertDialog;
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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BLUE = Color.rgb(26,115,232);
    private final int DARK = Color.rgb(32,33,36);
    private final int GREY = Color.rgb(95,99,104);
    private final int BG = Color.rgb(247,249,252);
    private final int PALE = Color.rgb(232,240,254);
    private LinearLayout root, body;
    private EditText nameField, accountField, ifscField, amountField;
    private SharedPreferences prefs;
    private String screen = "home";
    private LinearLayout receiptCard;

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable outlined(int color, int radius, int border) {
        GradientDrawable d = shape(color, radius);
        d.setStroke(dp(1), border);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void padding(View v, int left, int top, int right, int bottom) {
        v.setPadding(dp(left), dp(top), dp(right), dp(bottom));
    }

    private void add(LinearLayout parent, View child, int height) {
        parent.addView(child, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height < 0 ? height : dp(height)));
    }

    private void space(LinearLayout parent, int height) {
        add(parent, new View(this), height);
    }

    private LinearLayout card() {
        LinearLayout c = column();
        padding(c, 16, 15, 16, 15);
        c.setBackground(roundedCard());
        return c;
    }

    private GradientDrawable roundedCard() {
        GradientDrawable d = shape(Color.WHITE, 20);
        d.setStroke(dp(1), Color.rgb(235,238,243));
        return d;
    }

    private TextView pill(String label, int color, int background) {
        TextView v = text(label, 10, color, true);
        v.setGravity(Gravity.CENTER);
        padding(v, 10, 6, 10, 6);
        v.setBackground(shape(background, 30));
        return v;
    }

    private TextView primaryButton(String label) {
        TextView v = text(label, 15, Color.WHITE, true);
        v.setGravity(Gravity.CENTER);
        padding(v, 16, 14, 16, 14);
        v.setBackground(shape(BLUE, 30));
        return v;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("paydemo", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        home();
    }

    private void shell() {
        root = column();
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout header = horizontal();
        padding(header, 18, 12, 18, 12);
        TextView brand = text("Pay", 25, BLUE, true);
        TextView demo = text(" Demo", 25, DARK, true);
        header.addView(brand);
        header.addView(demo);
        View fill = new View(this);
        header.addView(fill, new LinearLayout.LayoutParams(0, 1, 1));
        TextView avatar = text("P", 16, BLUE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(PALE, 30));
        header.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
        add(root, header, -2);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        body = column();
        padding(body, 16, 8, 16, 22);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = horizontal();
        nav.setBackgroundColor(Color.WHITE);
        padding(nav, 10, 7, 10, 7);
        nav.addView(navItem("⌂", "Home", screen.equals("home")), new LinearLayout.LayoutParams(0, dp(55), 1));
        nav.addView(navItem("◷", "Activity", screen.equals("history")), new LinearLayout.LayoutParams(0, dp(55), 1));
        nav.addView(navItem("☺", "Profile", false), new LinearLayout.LayoutParams(0, dp(55), 1));
        add(root, nav, -2);
    }

    private View navItem(String symbol, String label, boolean active) {
        TextView v = text(symbol + "\n" + label, 11, active ? BLUE : GREY, true);
        v.setGravity(Gravity.CENTER);
        v.setOnClickListener(view -> {
            if ("Home".equals(label)) home();
            else if ("Activity".equals(label)) history();
            else new AlertDialog.Builder(this)
                    .setTitle("Pay Demo")
                    .setMessage("DEMO ONLY • No bank connection")
                    .setPositiveButton("OK", null).show();
        });
        return v;
    }

    private void home() {
        screen = "home";
        shell();

        LinearLayout search = horizontal();
        search.setBackground(shape(Color.WHITE, 28));
        padding(search, 16, 13, 16, 13);
        search.addView(text("⌕   Search people, bills & services", 14, GREY, false));
        add(body, search, 48);
        space(body, 15);

        LinearLayout banner = column();
        padding(banner, 18, 17, 18, 17);
        GradientDrawable bannerBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(226,239,255), Color.rgb(241,246,255)});
        bannerBg.setCornerRadius(dp(22));
        banner.setBackground(bannerBg);
        add(banner, text("PAY DEMO WALLET", 11, BLUE, true), -2);
        space(banner, 8);
        add(banner, text("Payments made simple", 22, DARK, true), -2);
        space(banner, 5);
        add(banner, text("Try a simulated bank transfer", 13, GREY, false), -2);
        space(banner, 13);
        add(banner, pill("DEMO ONLY  •  NOT A REAL PAYMENT",
                Color.rgb(165,65,35), Color.rgb(255,238,230)), -2);
        add(body, banner, -2);
        space(body, 22);

        add(body, text("People", 19, DARK, true), -2);
        space(body, 12);
        LinearLayout people = horizontal();
        people.addView(person("＋", "New", "Transfer"), new LinearLayout.LayoutParams(0, -2, 1));
        people.addView(person("A", "Alex", "Demo"), new LinearLayout.LayoutParams(0, -2, 1));
        people.addView(person("R", "Rahul", "Demo"), new LinearLayout.LayoutParams(0, -2, 1));
        people.addView(person("S", "Sara", "Demo"), new LinearLayout.LayoutParams(0, -2, 1));
        people.addView(person("⋯", "More", ""), new LinearLayout.LayoutParams(0, -2, 1));
        body.addView(people);
        space(body, 23);

        add(body, text("Businesses & bills", 19, DARK, true), -2);
        space(body, 12);
        LinearLayout services = card();
        LinearLayout serviceRow = horizontal();
        serviceRow.addView(service("▣", "Mobile\nrecharge"), new LinearLayout.LayoutParams(0, -2, 1));
        serviceRow.addView(service("⌂", "Electricity"), new LinearLayout.LayoutParams(0, -2, 1));
        serviceRow.addView(service("▤", "DTH"), new LinearLayout.LayoutParams(0, -2, 1));
        serviceRow.addView(service("＋", "More"), new LinearLayout.LayoutParams(0, -2, 1));
        services.addView(serviceRow);
        add(body, services, -2);
        space(body, 22);

        LinearLayout moneyTitle = horizontal();
        moneyTitle.addView(text("Manage your money", 19, DARK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        moneyTitle.addView(pill("DEMO", Color.rgb(165,65,35), Color.rgb(255,238,230)));
        body.addView(moneyTitle);
        space(body, 12);

        LinearLayout bank = card();
        LinearLayout bankRow = horizontal();
        TextView bankIcon = text("▣", 24, BLUE, true);
        bankIcon.setGravity(Gravity.CENTER);
        bankIcon.setBackground(shape(PALE, 15));
        bankRow.addView(bankIcon, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout bankText = column();
        padding(bankText, 13, 0, 0, 0);
        bankText.addView(text("Bank transfer", 16, DARK, true));
        bankText.addView(text("Account number & IFSC", 12, GREY, false));
        bankRow.addView(bankText, new LinearLayout.LayoutParams(0, -2, 1));
        bankRow.addView(text("›", 28, GREY, false));
        bank.addView(bankRow);
        bank.setOnClickListener(v -> transfer());
        add(body, bank, -2);
        space(body, 22);

        LinearLayout recent = card();
        LinearLayout recentHead = horizontal();
        recentHead.addView(text("Recent activity", 18, DARK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView seeAll = text("See all  ›", 12, BLUE, true);
        seeAll.setOnClickListener(v -> history());
        recentHead.addView(seeAll);
        recent.addView(recentHead);
        space(recent, 10);
        JSONArray list = records();
        if (list.length() == 0) {
            add(recent, text("No transactions yet", 13, GREY, false), -2);
        } else {
            for (int i = Math.max(0, list.length() - 3); i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item != null) add(recent, recordRow(item), -2);
            }
        }
        add(body, recent, -2);
        space(body, 14);
        TextView disclaimer = text("DEMO APP  •  NO BANK CONNECTION  •  NO MONEY TRANSFERRED", 9, GREY, true);
        disclaimer.setGravity(Gravity.CENTER);
        add(body, disclaimer, -2);
    }

    private View person(String symbol, String title, String subtitle) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        TextView circle = text(symbol, 20, BLUE, true);
        circle.setGravity(Gravity.CENTER);
        circle.setBackground(roundedCard());
        item.addView(circle, new LinearLayout.LayoutParams(dp(50), dp(50)));
        TextView label = text(title, 12, DARK, true);
        label.setGravity(Gravity.CENTER);
        padding(label, 0, 7, 0, 0);
        item.addView(label);
        TextView sub = text(subtitle, 10, GREY, false);
        sub.setGravity(Gravity.CENTER);
        item.addView(sub);
        item.setOnClickListener(v -> transfer());
        return item;
    }

    private View service(String symbol, String label) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        TextView icon = text(symbol, 22, BLUE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(243,247,253), 16));
        item.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView caption = text(label, 11, DARK, true);
        caption.setGravity(Gravity.CENTER);
        padding(caption, 0, 8, 0, 0);
        item.addView(caption);
        item.setOnClickListener(v -> transfer());
        return item;
    }

    private EditText field(LinearLayout parent, String hint, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(DARK);
        e.setHintTextColor(Color.rgb(145,150,158));
        e.setHint(hint);
        e.setInputType(inputType);
        e.setBackground(outlined(Color.rgb(250,251,253), 14, Color.rgb(224,228,235)));
        padding(e, 14, 4, 14, 4);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(53));
        lp.bottomMargin = dp(12);
        parent.addView(e, lp);
        return e;
    }

    private void transfer() {
        screen = "transfer";
        shell();
        add(body, text("Bank transfer", 24, DARK, true), -2);
        space(body, 5);
        add(body, text("Create a sample transaction for preview.", 13, GREY, false), -2);
        space(body, 17);

        LinearLayout form = card();
        add(form, text("Recipient details", 18, DARK, true), -2);
        space(form, 13);
        nameField = field(form, "Recipient name (optional)", InputType.TYPE_CLASS_TEXT);
        accountField = field(form, "Sample account number", InputType.TYPE_CLASS_NUMBER);
        ifscField = field(form, "IFSC code (e.g. DEMO0001234)", InputType.TYPE_CLASS_TEXT);
        ifscField.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        amountField = field(form, "Amount in ₹", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        space(form, 3);
        TextView continueButton = primaryButton("Continue  •  DEMO ONLY");
        continueButton.setOnClickListener(v -> makeDemoPayment());
        add(form, continueButton, 52);
        space(form, 12);
        TextView warning = text("DEMO ONLY — NOT A REAL PAYMENT.\nNo money will be transferred.", 11,
                Color.rgb(170,65,35), true);
        warning.setGravity(Gravity.CENTER);
        add(form, warning, -2);
        add(body, form, -2);
    }

    private void makeDemoPayment() {
        String account = accountField.getText().toString().trim();
        String ifsc = ifscField.getText().toString().trim();
        String amount = amountField.getText().toString().trim();
        if (account.length() < 6) {
            accountField.setError("Enter at least 6 sample digits");
            return;
        }
        if (!ifsc.matches("[A-Z]{4}0[A-Z0-9]{6}")) {
            ifscField.setError("Example: DEMO0001234");
            return;
        }
        try {
            if (Double.parseDouble(amount) <= 0) throw new Exception();
        } catch (Exception e) {
            amountField.setError("Enter a valid amount");
            return;
        }
        try {
            JSONObject item = new JSONObject();
            item.put("name", nameField.getText().toString().trim());
            item.put("account", account);
            item.put("ifsc", ifsc);
            item.put("amount", amount);
            item.put("date", new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date()));
            item.put("id", "DEMO" + System.currentTimeMillis());
            JSONArray all = records();
            all.put(item);
            prefs.edit().putString("history", all.toString()).apply();
            receipt(item);
        } catch (Exception e) {
            Toast.makeText(this, "Could not save demo transaction", Toast.LENGTH_SHORT).show();
        }
    }

    private JSONArray records() {
        try {
            return new JSONArray(prefs.getString("history", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private String masked(String value) {
        return value.length() > 4 ? "•••• " + value.substring(value.length() - 4) : value;
    }

    private void receipt(JSONObject item) {
        screen = "receipt";
        shell();
        LinearLayout receipt = card();
        receiptCard = receipt;
        receipt.setGravity(Gravity.CENTER_HORIZONTAL);
        space(receipt, 7);

        TextView tick = text("✓", 35, Color.rgb(24,128,56), true);
        tick.setGravity(Gravity.CENTER);
        tick.setBackground(shape(Color.rgb(230,244,234), 50));
        receipt.addView(tick, new LinearLayout.LayoutParams(dp(72), dp(72)));
        space(receipt, 13);
        add(receipt, text("Demo payment successful", 20, DARK, true), -2);
        space(receipt, 6);
        add(receipt, pill("SIMULATED SUCCESS  •  NOT REAL", Color.rgb(165,65,35),
                Color.rgb(255,238,230)), -2);
        space(receipt, 18);
        add(receipt, text("₹" + item.optString("amount"), 31, DARK, true), -2);
        space(receipt, 17);
        add(receipt, text("Recipient: " + item.optString("name"), 13, GREY, false), -2);
        space(receipt, 8);
        add(receipt, text("Account: " + masked(item.optString("account")), 13, GREY, false), -2);
        space(receipt, 8);
        add(receipt, text("IFSC: " + item.optString("ifsc"), 13, GREY, false), -2);
        space(receipt, 8);
        add(receipt, text("Date: " + item.optString("date"), 13, GREY, false), -2);
        space(receipt, 8);
        add(receipt, text("Reference: " + item.optString("id"), 11, GREY, false), -2);
        space(receipt, 18);

        TextView share = primaryButton("Share demo receipt");
        share.setOnClickListener(v -> shareReceipt(item));
        add(receipt, share, 52);
        space(receipt, 10);
        TextView save = primaryButton("Save receipt screenshot");
        save.setTextColor(BLUE);
        save.setBackground(shape(PALE, 30));
        save.setOnClickListener(v -> saveReceiptScreenshot());
        add(receipt, save, 52);
        space(receipt, 10);
        TextView back = primaryButton("Back to home");
        back.setTextColor(BLUE);
        back.setBackground(shape(Color.rgb(245,247,250), 30));
        back.setOnClickListener(v -> home());
        add(receipt, back, 52);
        space(receipt, 13);
        add(receipt, text("NO MONEY TRANSFERRED", 11, Color.rgb(170,65,35), true), -2);
        add(body, receipt, -2);
    }

    private void saveReceiptScreenshot() {
        if (receiptCard == null) return;
        try {
            int width = receiptCard.getWidth();
            int height = receiptCard.getHeight();
            if (width <= 0 || height <= 0) {
                Toast.makeText(this, "Receipt is not ready yet", Toast.LENGTH_SHORT).show();
                return;
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            receiptCard.draw(new Canvas(bitmap));
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "PayDemo-Receipt-" + System.currentTimeMillis() + ".png");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= 29) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PayDemo");
            }
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new Exception("Image not created");
            OutputStream output = getContentResolver().openOutputStream(uri);
            if (output == null) throw new Exception("Output unavailable");
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
            output.close();
            bitmap.recycle();
            Toast.makeText(this, "Saved in Pictures/PayDemo", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save screenshot", Toast.LENGTH_LONG).show();
        }
    }

    private void shareReceipt(JSONObject item) {
        String message = "PAY DEMO — DEMO RECEIPT\nNOT A REAL PAYMENT\n\nSIMULATED SUCCESS\n" +
                "Amount: ₹" + item.optString("amount") + "\n" +
                "Recipient: " + item.optString("name") + "\n" +
                "Account: " + masked(item.optString("account")) + "\n" +
                "IFSC: " + item.optString("ifsc") + "\n" +
                "Date: " + item.optString("date") + "\n" +
                "Reference: " + item.optString("id") +
                "\n\nNO MONEY TRANSFERRED.";
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, message);
        startActivity(Intent.createChooser(intent, "Share demo receipt"));
    }

    private View recordRow(JSONObject item) {
        LinearLayout row = horizontal();
        padding(row, 0, 10, 0, 10);
        TextView icon = text("↗", 20, BLUE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(PALE, 40));
        row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout middle = column();
        padding(middle, 11, 0, 0, 0);
        String recipient = item.optString("name");
        middle.addView(text(recipient.isEmpty() ? "Demo transfer" : recipient, 14, DARK, true));
        middle.addView(text(item.optString("date"), 11, GREY, false));
        row.addView(middle, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout right = column();
        right.setGravity(Gravity.RIGHT);
        right.addView(text("₹" + item.optString("amount"), 14, DARK, true));
        TextView share = text("Share", 11, BLUE, true);
        share.setGravity(Gravity.RIGHT);
        share.setOnClickListener(v -> shareReceipt(item));
        right.addView(share);
        row.addView(right);
        row.setOnClickListener(v -> receipt(item));
        return row;
    }

    private void history() {
        screen = "history";
        shell();
        add(body, text("Activity", 24, DARK, true), -2);
        space(body, 5);
        add(body, text("Your simulated demo transactions", 13, GREY, false), -2);
        space(body, 15);

        JSONArray all = records();
        if (all.length() == 0) {
            LinearLayout empty = card();
            add(empty, text("No activity yet", 16, DARK, true), -2);
            space(empty, 5);
            add(empty, text("Your demo transfers will appear here.", 13, GREY, false), -2);
            add(body, empty, -2);
        } else {
            for (int i = all.length() - 1; i >= 0; i--) {
                JSONObject item = all.optJSONObject(i);
                if (item != null) {
                    LinearLayout itemCard = card();
                    itemCard.addView(recordRow(item));
                    space(itemCard, 4);
                    add(itemCard, text("DEMO  •  SIMULATED SUCCESS", 10,
                            Color.rgb(24,128,56), true), -2);
                    add(body, itemCard, -2);
                    space(body, 10);
                }
            }
        }
        space(body, 8);
        TextView transfer = primaryButton("＋  New demo transfer");
        transfer.setOnClickListener(v -> transfer());
        add(body, transfer, 52);
    }
}
