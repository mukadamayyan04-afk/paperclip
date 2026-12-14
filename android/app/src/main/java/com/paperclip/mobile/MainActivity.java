package com.paperclip.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.view.Gravity;
import android.view.ViewGroup;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;

public class MainActivity extends Activity {
    private static final String PREFS = "paperclip_mobile";
    private static final String SERVER_KEY = "server_url";
    private FrameLayout root;
    private WebView webView;
    private EditText serverInput;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showConnectScreen();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void showConnectScreen() {
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 12, 24));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setPadding(dp(26), dp(28), dp(26), dp(28));

        TextView mark = text("P", 28, Color.rgb(0, 229, 255), true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(rounded(Color.rgb(10, 35, 52), 18, Color.rgb(0, 140, 170)));
        LinearLayout.LayoutParams markLp = new LinearLayout.LayoutParams(dp(58), dp(58));
        page.addView(mark, markLp);

        TextView title = text("PAPERCLIP", 25, Color.WHITE, true);
        title.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(24);
        page.addView(title, titleLp);

        TextView subtitle = text("Connect to your Paperclip workspace", 15, Color.rgb(164, 180, 201), false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(8);
        page.addView(subtitle, subLp);

        TextView label = text("SERVER URL", 11, Color.rgb(0, 210, 235), true);
        label.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-1, -2);
        labelLp.topMargin = dp(34);
        page.addView(label, labelLp);

        serverInput = new EditText(this);
        serverInput.setSingleLine(true);
        serverInput.setTextSize(15);
        serverInput.setTextColor(Color.WHITE);
        serverInput.setHintTextColor(Color.rgb(110, 130, 154));
        serverInput.setHint("https://your-paperclip-server.example");
        serverInput.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI );
        serverInput.setPadding(dp(15), 0, dp(15), 0);
        serverInput.setBackground(rounded(Color.rgb(15, 25, 42), 12, Color.rgb(44, 67, 91)));
        String saved = getPreferences(MODE_PRIVATE).getString(SERVER_KEY, "");
        serverInput.setText(saved);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(-1, dp(54));
        inputLp.topMargin = dp(10);
        page.addView(serverInput, inputLp);

        Button connect = new Button(this);
        connect.setText("CONNECT TO PAPERCLIP");
        connect.setTextColor(Color.rgb(3, 16, 25));
        connect.setAllCaps(false);
        connect.setTextSize(14);
        connect.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        connect.setBackground(rounded(Color.rgb(0, 229, 255), 12, 0));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, dp(54));
        btnLp.topMargin = dp(16);
        page.addView(connect, btnLp);
        connect.setOnClickListener(v -> connectToServer());

        TextView note = text("Your Paperclip server must already be running and reachable from this phone. HTTPS is recommended.", 12, Color.rgb(130, 148, 172), false);
        note.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1, -2);
        noteLp.topMargin = dp(20);
        page.addView(note, noteLp);

        status = text("", 12, Color.rgb(0, 210, 235), false);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(14);
        page.addView(status, statusLp);

        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }

    private void connectToServer() {
        String raw = serverInput.getText().toString().trim();
        if (raw.isEmpty()) {
            serverInput.setError("Enter your Paperclip server URL");
            return;
        }
        if (!raw.matches("(?i)^https?://.+")) raw = "https://" + raw;
        Uri uri = Uri.parse(raw);
        if (uri.getHost() == null || !( "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()) )) {
            serverInput.setError("Enter a valid http:// or https:// URL");
            return;
        }
        String clean = raw.replaceAll("/+$", "");
        getPreferences(MODE_PRIVATE).edit().putString(SERVER_KEY, clean).apply();
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(serverInput.getWindowToken(), 0);
        showWorkspace(clean);
    }

    private void showWorkspace(String url) {
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 12, 24));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14), dp(6), dp(8), dp(6));
        top.setBackgroundColor(Color.rgb(10, 18, 32));

        TextView brand = text("PAPERCLIP", 14, Color.WHITE, true);
        brand.setLetterSpacing(0.08f);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(48), 1));

        Button settings = new Button(this);
        settings.setText("Server");
        settings.setTextSize(12);
        settings.setAllCaps(false);
        settings.setTextColor(Color.rgb(0, 229, 255));
        settings.setBackgroundColor(Color.TRANSPARENT);
        top.addView(settings, new LinearLayout.LayoutParams(-2, dp(48)));
        settings.setOnClickListener(v -> {
            if (webView != null) webView.stopLoading();
            showConnectScreen();
        });
        shell.addView(top);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setLoadsImagesAutomatically(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(false);
        ws.setSupportMultipleWindows(false);
        ws.setAllowFileAccess(false);
        ws.setAllowContentAccess(true);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri target = request.getUrl();
                String scheme = target.getScheme();
                return !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme));
            }
        });
        shell.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(shell, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        webView.loadUrl(url);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else if (webView != null) {
            webView = null;
            showConnectScreen();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
