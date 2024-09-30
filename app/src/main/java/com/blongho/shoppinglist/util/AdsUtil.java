package com.blongho.shoppinglist.util;


import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Display;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.blongho.shoppinglist.R;
import com.google.ads.consent.ConsentForm;
import com.google.ads.consent.ConsentFormListener;
import com.google.ads.consent.ConsentStatus;
import com.google.ads.mediation.admob.AdMobAdapter;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.ResponseInfo;
import com.google.android.gms.ads.interstitial.InterstitialAd;

import java.net.MalformedURLException;
import java.net.URL;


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
        interstitialAd = new InterstitialAd() {
            @Nullable
            @Override
            public FullScreenContentCallback getFullScreenContentCallback() {
                return null;
            }

            @Nullable
            @Override
            public OnPaidEventListener getOnPaidEventListener() {
                return null;
            }

            @NonNull
            @Override
            public ResponseInfo getResponseInfo() {
                return null;
            }

            @NonNull
            @Override
            public String getAdUnitId() {
                return "";
            }

            @Override
            public void setFullScreenContentCallback(@Nullable FullScreenContentCallback fullScreenContentCallback) {

            }

            @Override
            public void setImmersiveMode(boolean b) {

            }

            @Override
            public void setOnPaidEventListener(@Nullable OnPaidEventListener onPaidEventListener) {

            }

            @Override
            public void show(@NonNull Activity activity) {

            }
        };
        //interstitialAd.setAdUnitId(appContext.getString(R.admob_interstitial_id));
        return interstitialAd;
    }

    public void loadInterstitialAd() {
    /*if (!interstitialAd.isLoading() && !interstitialAd.isLoaded()) {
      AdRequest adRequest = new AdRequest.Builder().build();
      interstitialAd.loadAd(adRequest);
    }*/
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

        // AdRequest adRequest = new AdRequest.Builder().build();

        // Start loading the ad in the background.
        AdRequest request = new AdRequest.Builder().build();
        adView.loadAd(request);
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

    public void buildConsentForm() {
        URL privacyUrl = null;
        try {
            privacyUrl = new URL(appContext.getResources().getString(R.string.url_privacy_policy));
        } catch (MalformedURLException e) {
            e.printStackTrace();
            // Handle error.
        }
        // Consent form loaded successfully.
        // Consent form was displayed.
        // Consent form error.
        final ConsentForm consentForm = new ConsentForm.Builder(appContext, privacyUrl)
                .withListener(new ConsentFormListener() {
                    @Override
                    public void onConsentFormLoaded() {
                        // Consent form loaded successfully.
                    }

                    @Override
                    public void onConsentFormOpened() {
                        // Consent form was displayed.
                    }

                    @Override
                    public void onConsentFormClosed(
                            ConsentStatus consentStatus, Boolean userPrefersAdFree) {
                        Bundle extras = new Bundle();
                        switch (consentStatus) {
                            case NON_PERSONALIZED:
                                extras.putString("npa", "1");
                                break;
                            case PERSONALIZED:
                                extras.putString("npa", "0");
                                break;
                        }
                        AdRequest request = new AdRequest.Builder()
                                .addNetworkExtrasBundle(AdMobAdapter.class, extras)
                                .build();
                    }

                    @Override
                    public void onConsentFormError(String errorDescription) {
                        // Consent form error.
                    }
                })
                .withPersonalizedAdsOption()
                .withNonPersonalizedAdsOption()
                .withAdFreeOption()
                .build();
        consentForm.load();
        consentForm.show();
    }

}
