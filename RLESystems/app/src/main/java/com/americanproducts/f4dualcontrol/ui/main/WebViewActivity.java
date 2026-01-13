package com.americanproducts.f4dualcontrol.ui.main;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.americanproducts.f4dualcontrol.databinding.ActivityWebviewBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseActivity;

public class WebViewActivity extends BaseActivity<ActivityWebviewBinding> {
    private static final String TAG = WebViewActivity.class.getSimpleName();

    public static final String WEB_URL = "web_url";
    public static final String TITLE = "title";

    private String url = "";
    private String title = "";

    @Override
    protected ActivityWebviewBinding inflateBinding(LayoutInflater layoutInflater) {
        return ActivityWebviewBinding.inflate(layoutInflater);
    }

    @Override
    protected void initializeUI() {
        url = getIntent().getStringExtra(WEB_URL);
        title = getIntent().getStringExtra(TITLE);

        binding.titlebar.back.setOnClickListener(v -> goBack());
        binding.titlebar.title.setText(title);

        setWebSettingsAndLoad();
    }

    @Override
    protected void initializeVM() {

    }

    @Override
    protected void observeViewModel() {

    }

    private void setWebSettingsAndLoad() {
        WebSettings webSettings = binding.webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        binding.webView.setWebViewClient(new WebViewClient(){
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);

                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                showProgressDialog(true);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                showProgressDialog(false);

                binding.titlebar.title.setText(view.getTitle().trim());

            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);

                showProgressDialog(false);
            }


        });

        binding.webView.loadUrl(url);
    }

    private void goBack() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack();
        }else {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        goBack();
    }
}
