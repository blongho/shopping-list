package com.blongho.shoppinglist.fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.LayoutFragmentWebViewBinding;

/**
 * A simple {@link Fragment} subclass.
 */
public class WebViewFragment extends Fragment {

  private LayoutFragmentWebViewBinding binding;
  private WebView webView;

  public WebViewFragment() {
    // Required empty public constructor
  }


  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentWebViewBinding.inflate(inflater, container, false);
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    webView = binding.webview;

    final String url = WebViewFragmentArgs.fromBundle(requireArguments()).getUrl();
    if (url != null | !url.isEmpty()) {
      webView.setWebViewClient(new MyWebClient());
      // Enable responsive layout
      webView.getSettings().setUseWideViewPort(true);
// Zoom out if the content width is greater than the width of the viewport
      WebSettings webSettings = webView.getSettings();
      webSettings.setJavaScriptEnabled(true);
      webView.getSettings().setLoadWithOverviewMode(true);
      webView.getSettings().setSupportZoom(true);
      webView.getSettings().setBuiltInZoomControls(true); // allow pinch to zooom
      webView.getSettings().setDisplayZoomControls(false); // disable the default zoom controls
      // on the page
      webView.loadUrl(url);
    }
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    Activity activity = requireActivity();
    if (webView.canGoBack()) {
      webView.goBack();
    } else {
      activity.onBackPressed();
    }
  }

  private class MyWebClient extends WebViewClient {

    CountDownTimer countDownTimer;
    ProgressDialog progressDialog = new ProgressDialog(requireContext());

    MyWebClient() {

    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
      if (Uri.parse(url).getHost().length() == 0) {
        return false;
      }

      Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
      view.getContext().startActivity(intent);
      return true;
    }

    @Override
    public void onPageStarted(final WebView view, final String url, final Bitmap favicon) {
      super.onPageStarted(view, url, favicon);
      progressDialog.setTitle(getResources().getString(R.string.info_page_loading));
      progressDialog.setMessage(getResources().getString(R.string.prompt_polite_waite));
      progressDialog.setCancelable(false);
      progressDialog.show();
      countDownTimer = new CountDownTimer(0, 5000) {
        @Override
        public void onTick(final long millisUntilFinished) {

        }

        @Override
        public void onFinish() {
          progressDialog.setCancelable(true);
        }
      };
      countDownTimer.start();
    }

    @Override
    public void onPageCommitVisible(final WebView view, final String url) {
      super.onPageCommitVisible(view, url);
      if (progressDialog != null) {
        countDownTimer.cancel();
        progressDialog.dismiss();
      }
    }
  }


}
