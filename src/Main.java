package app.nikosoft.tv;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Main extends Activity {
    private WebView web;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setBackgroundColor(0xff140207);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req != null && !req.isForMainFrame()) return;
                h.removeCallbacks(retry); h.postDelayed(retry, 3000);
            }
        });
        setContentView(web);
        immersive();

        SharedPreferences sp = getSharedPreferences("niko", 0);
        if (sp.getString("ip", "").isEmpty()) settings();
        else load();
    }

    private final Runnable retry = new Runnable() { public void run() { load(); } };

    private void load() {
        SharedPreferences sp = getSharedPreferences("niko", 0);
        String ip = sp.getString("ip", "");
        String sony = sp.getString("sony", "");
        if (ip.isEmpty()) { settings(); return; }
        String url = "http://" + ip + ":17777/index.html?poll=/stanje&qr=http://" + ip + ":17777/pozovi";
        if (!sony.isEmpty()) url += "&sony=" + sony;
        web.loadUrl(url);
    }

    private void settings() {
        final SharedPreferences sp = getSharedPreferences("niko", 0);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        int pad = 48; ll.setPadding(pad, pad, pad, pad);
        TextView t = new TextView(this); t.setText("IP adresa pulta (npr 192.168.1.50):"); ll.addView(t);
        final EditText eip = new EditText(this);
        eip.setInputType(InputType.TYPE_CLASS_TEXT);
        eip.setText(sp.getString("ip", "")); ll.addView(eip);
        TextView t2 = new TextView(this); t2.setText("Broj Sony stanice (npr 3):"); ll.addView(t2);
        final EditText es = new EditText(this);
        es.setInputType(InputType.TYPE_CLASS_NUMBER);
        es.setText(sp.getString("sony", "")); ll.addView(es);
        new AlertDialog.Builder(this)
                .setTitle("NiKo TV - podesavanje")
                .setView(ll)
                .setCancelable(false)
                .setPositiveButton("Sacuvaj", (d, w) -> {
                    sp.edit()
                      .putString("ip", eip.getText().toString().trim())
                      .putString("sony", es.getText().toString().trim())
                      .apply();
                    load();
                })
                .show();
    }

    private void immersive() {
        web.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }

    @Override public boolean onKeyDown(int k, KeyEvent e) {
        if (k == KeyEvent.KEYCODE_MENU) { settings(); return true; }
        if (k == KeyEvent.KEYCODE_BACK) { return true; }
        return super.onKeyDown(k, e);
    }
}
