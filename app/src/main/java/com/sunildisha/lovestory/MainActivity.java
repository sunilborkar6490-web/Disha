package com.sunildisha.lovestory;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends Activity {
  private static final String ASSET_HOST = "appassets.androidplatform.net";

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    WebView web = new WebView(this);
    web.setFitsSystemWindows(true);
    WebSettings settings = web.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setAllowFileAccess(true);
    web.setWebChromeClient(new WebChromeClient());
    web.setWebViewClient(new WebViewClient() {
      @Override
      public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Uri uri = request.getUrl();
        if (ASSET_HOST.equals(uri.getHost())) {
          String path = uri.getPath();
          if (path == null || path.equals("/") || path.isEmpty()) {
            path = "index.html";
          } else if (path.startsWith("/")) {
            path = path.substring(1);
          }
          try {
            InputStream stream = getAssets().open(path);
            String mime = getMimeType(path);
            String encoding = mime.startsWith("image/") ? null : "UTF-8";
            return new WebResourceResponse(mime, encoding, stream);
          } catch (IOException ignored) {
            return new WebResourceResponse(
                "text/plain",
                "UTF-8",
                404,
                "Not Found",
                null,
                new ByteArrayInputStream(new byte[0]));
          }
        }
        return super.shouldInterceptRequest(view, request);
      }
    });
    setContentView(web);
    web.loadUrl("https://" + ASSET_HOST + "/index.html");
  }

  private static String getMimeType(String path) {
    if (path.endsWith(".html")) return "text/html";
    if (path.endsWith(".json")) return "application/json";
    if (path.endsWith(".js")) return "application/javascript";
    if (path.endsWith(".css")) return "text/css";
    if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
    if (path.endsWith(".png")) return "image/png";
    if (path.endsWith(".svg")) return "image/svg+xml";
    return "application/octet-stream";
  }
}
