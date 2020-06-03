package com.blongho.shoppinglist.util;

import android.app.Activity;
import android.content.Context;
import android.util.DisplayMetrics;
import android.view.Display;
import android.widget.LinearLayout;
import com.blongho.shoppinglist.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;

public class AdsUtil {

  private final LinearLayout container;
  private final Context appContext;
  private AdView adView;
  private InterstitialAd interstitialAd;

  public AdsUtil(final LinearLayout container, final Context context) {
    this.container = container;
    this.appContext = context;
  }

  public InterstitialAd initInterstitialAd() {
    interstitialAd = new InterstitialAd(appContext);
    interstitialAd.setAdUnitId(appContext.getString(R.string.admob_interstitial_id));
    return interstitialAd;
  }

  public void loadInterstitialAd() {
    if (!interstitialAd.isLoading() && !interstitialAd.isLoaded()) {
      AdRequest adRequest = new AdRequest.Builder().build();
      interstitialAd.loadAd(adRequest);
    }
  }

  public void pause() {
    if (adView != null) {
      adView.pause();
    }
  }

  public void resume() {
    if (adView != null) {
      adView.resume();
    }
  }

  public void destroy() {
    if (adView != null) {
      adView.destroy();
    }
  }

  public void loadBanner() {
    // Create an ad request.
    adView = new AdView(appContext);
    adView.setAdUnitId(appContext.getString(R.string.admob_banner_id));
    container.removeAllViews();
    container.addView(adView);

    AdSize adSize = getAdSize();
    adView.setAdSize(adSize);

    AdRequest adRequest = new AdRequest.Builder().build();

    // Start loading the ad in the background.
    adView.loadAd(adRequest);
  }

  private AdSize getAdSize() {
    // Determine the screen width (less decorations) to use for the ad width.
    Display display = ((Activity) appContext).getWindowManager().getDefaultDisplay();
    DisplayMetrics outMetrics = new DisplayMetrics();
    display.getMetrics(outMetrics);

    float density = outMetrics.density;

    float adWidthPixels = container.getWidth();

    // If the ad hasn't been laid out, default to the full screen width.
    if (adWidthPixels == 0) {
      adWidthPixels = outMetrics.widthPixels;
    }

    int adWidth = (int) (adWidthPixels / density);

    return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(appContext, adWidth);
  }
}
