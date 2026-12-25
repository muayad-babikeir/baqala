package com.codeup.baqala;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.*;

public class MainActivity extends Activity {
    static final String BASE = "https://muayad-babikeir.github.io/baqala/";
    private ValueCallback<Uri[]> picker;
    private String caption = "", geoOrigin;
    private GeolocationPermissions.Callback geo;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        WebView w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.addJavascriptInterface(this, "Android");
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(BASE)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) { }
                return true;
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") == 0) { cb.invoke(origin, true, false); return; }
                geo = cb; geoOrigin = origin;
                requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 2);
            }
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                try { startActivityForResult(p.createIntent(), 1); }
                catch (Exception e) { picker = null; return false; }
                return true;
            }
        });
        setContentView(w);
        w.loadUrl(BASE + getString(R.string.page));
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == 1 && picker != null) {
            picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            picker = null;
        }
    }
    @Override public void onRequestPermissionsResult(int req, String[] p, int[] r) {
        if (geo != null) geo.invoke(geoOrigin, checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") == 0, false);
        geo = null;
    }
    @JavascriptInterface public void setCaption(String text) { caption = text; }
    @JavascriptInterface public void copy(String text) {
        runOnUiThread(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("account", text)));
    }
    @JavascriptInterface public void shareInvoice(String data, String phone) {
        try {
            File f = new File(getCacheDir(), "invoice.png");
            try (FileOutputStream o = new FileOutputStream(f)) { o.write(Base64.decode(data, Base64.DEFAULT)); }
            Uri u = FileProvider.getUriForFile(this, getPackageName() + ".files", f);
            Intent i = new Intent(Intent.ACTION_SEND).setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!caption.isEmpty()) i.putExtra(Intent.EXTRA_TEXT, caption);
            for (String app : new String[]{"com.whatsapp", "com.whatsapp.w4b"}) {
                try {
                    startActivity(new Intent(i).setPackage(app).putExtra("jid", phone + "@s.whatsapp.net"));
                    return;
                } catch (ActivityNotFoundException e) { }
            }
            startActivity(Intent.createChooser(i, "إرسال الفاتورة"));
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(this, "تعذر إرسال الفاتورة", Toast.LENGTH_LONG).show());
        }
    }
}
