package com.app.barsys.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;

import com.app.barsys.R;
import com.app.barsys.baseclass.BaseActivity;
import com.app.barsys.utils.Config;
import com.app.barsys.utils.Constants;

public class TermsConditionsScreen extends BaseActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        registerScreenName(this.getClass().getSimpleName());

        ImageView leftIcon = findViewById(R.id.leftIcon);
        TextView titleTextView = findViewById(R.id.titleTextView);
        webView = findViewById(R.id.webView);

        leftIcon.setOnClickListener(view -> finish());

        String terms = getIntent().getStringExtra("terms");
        String phoneNumber = Config.Companion.getPrefString(Constants.phoneNumber);
        String url = getIntent().getStringExtra("url");
        /*String url = "";
        if (phoneNumber != null && phoneNumber.startsWith("+91")) {
            url = "https://barsys.com/products?cn=in";
        }else {
            getIntent().getStringExtra("url");
        }*/
        titleTextView.setText(terms);

        if (url == null || url.equalsIgnoreCase("")) {
            return;
        }

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setDomStorageEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);

        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.contains("go-back")) {
                    finish();
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                // Show a loading indicator
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Hide the loading indicator
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                // Update progress bar or other UI elements to show loading progress
            }
        });
        webView.loadUrl(url);
    }
}