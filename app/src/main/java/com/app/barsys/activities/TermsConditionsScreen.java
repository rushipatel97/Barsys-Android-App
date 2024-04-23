package com.app.barsys.activities;

import android.os.Bundle;
import android.os.Handler;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.app.barsys.R;

public class TermsConditionsScreen extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        ImageView leftIcon = findViewById(R.id.leftIcon);
        TextView titleTextView = findViewById(R.id.titleTextView);
        webView = findViewById(R.id.webView);

        leftIcon.setOnClickListener(view -> finish());

        String url = getIntent().getStringExtra("url");
        String terms = getIntent().getStringExtra("terms");

        titleTextView.setText(terms);

        if (url == null || url.equalsIgnoreCase("")) {
            return;
        }

        webView.getSettings().setJavaScriptEnabled(getIntent().getBooleanExtra("javaScript", false));

        new Handler().postDelayed(() -> {
            webView.loadUrl(url);
            webView.setWebViewClient(new WebViewClient() {
                public void onPageFinished(WebView view, String url) {

                }
            });
        }, 500);
    }
}