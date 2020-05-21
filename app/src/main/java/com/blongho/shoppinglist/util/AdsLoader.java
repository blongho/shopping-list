package com.blongho.shoppinglist.util;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

public class AdsLoader {

  private final AdView adView;
  private static final String TAG = "AdsLoader";

  public AdsLoader(final AdView adView) {
    this.adView = adView;
  }

  public void makeRequest() {
    AdRequest request = new AdRequest.Builder().build();
    adView.setAdListener(LISTENER);

    adView.loadAd(request);
  }

  private AdListener LISTENER = new AdListener() {
    @Override
    public void onAdClosed() {
      super.onAdClosed();
      AppLogger.info(TAG, "Ad closed " + adView.getAdUnitId());

    }

    @Override
    public void onAdFailedToLoad(final int i) {
      super.onAdFailedToLoad(i);
      AppLogger.info(TAG, "Ad failedToLoad with code " + i);

    }

    @Override
    public void onAdLeftApplication() {
      super.onAdLeftApplication();
      AppLogger.info(TAG, "Ad left application " + adView.getAdUnitId());

    }

    @Override
    public void onAdOpened() {
      super.onAdOpened();
      AppLogger.info(TAG, "Ad opened " + adView.getAdUnitId());
    }

    @Override
    public void onAdLoaded() {
      super.onAdLoaded();
      AppLogger.info(TAG, "Ad loaded " + adView.getAdUnitId());
    }

    @Override
    public void onAdClicked() {
      super.onAdClicked();
      AppLogger.info(TAG, "Ad clicked " + adView.getAdUnitId());
    }

    @Override
    public void onAdImpression() {
      super.onAdImpression();
      AppLogger.info(TAG, "Ad impression " + adView.getAdUnitId());

    }
  };

  public void resume() {
    if (adView != null) {
        makeRequest();
      adView.resume();
    }
  }

  public void pause() {
    if (adView != null) {
      adView.pause();
    }
  }

  public void destroy() {
    if (adView != null) {
      adView.destroy();
    }
  }

}
