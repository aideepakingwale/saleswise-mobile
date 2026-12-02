package com.logicowise.lwsaleswise.about_lwsaleswise;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;


public class AboutLwSaleswiseActivity extends AppCompatActivity {

    ScrollWebView webView;
    private String mCurrentUrl;
    private static final String HTTP = "http://";

    private FrameLayout flContent;

    private ProgressBar progressBar;
    TextView isEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.about_lwsaleswise_activity);
        setTitle(getResources().getString(R.string.about_lwsalswise));

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        try {
            initvView();
            loadUrl();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void initvView() {
        webView = findViewById(R.id.wv_print_web_page_web_page);
        flContent = this.findViewById(R.id.fl_print_web_page_content);
        progressBar = this.findViewById(R.id.pb_print_web_page_progress_bar);
        isEmpty = findViewById(R.id.tv_print_web_page_empty);

        WebSettings webSettings = webView.getSettings();
        webSettings.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setSupportZoom(true);
        webSettings.setJavaScriptEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                mCurrentUrl = url;
                System.out.println("page started");
                progressBar.setVisibility(View.VISIBLE);
              //  SettingsMain.showDilog(AboutLwSaleswiseActivity.this);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                System.out.println("page finished");
                progressBar.setVisibility(View.GONE);
               // SettingsMain.hideDilog();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
            }
        });
        webView.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
    }

    private void loadUrl() {
        mCurrentUrl = "www.logicowise.com/";
        if (!mCurrentUrl.contains(HTTP)) {
            mCurrentUrl = HTTP.concat(mCurrentUrl);
            System.out.println("mCurrentUrl :: " + mCurrentUrl);
        }

        flContent.setVisibility(View.VISIBLE);
        isEmpty.setVisibility(View.GONE);
        webView.loadUrl(mCurrentUrl);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                //Write your logic here
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}
