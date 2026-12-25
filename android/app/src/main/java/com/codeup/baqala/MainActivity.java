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
    static final String URL = "https://muayad-babikeir.github.io/baqala/";
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        WebView w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.addJavascriptInterface(this, "Android");
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(URL)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) { }
                return true;
            }
        });
        setContentView(w);
        w.loadUrl(URL);
    }
    @JavascriptInterface public void shareInvoice(String data, String phone) {
        try {
            File f = new File(getCacheDir(), "invoice.png");
            try (FileOutputStream o = new FileOutputStream(f)) { o.write(Base64.decode(data, Base64.DEFAULT)); }
            Uri u = FileProvider.getUriForFile(this, getPackageName() + ".files", f);
            Intent i = new Intent(Intent.ACTION_SEND).setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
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
