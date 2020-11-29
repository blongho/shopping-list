package com.blongho.shoppinglist.util;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import com.blongho.shoppinglist.R;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.VideoController;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.formats.MediaView;
import com.google.android.gms.ads.formats.NativeAdOptions;
import com.google.android.gms.ads.formats.UnifiedNativeAd;
import com.google.android.gms.ads.formats.UnifiedNativeAdView;

/**
 * Created by Bernard Longho on 29,November,2020 blongho blongho02@gmail.com
 **/
public class UnifiedAdsUtil {

  private final String TAG = getClass().getSimpleName();
  private UnifiedNativeAd nativeAd;
  private final UnifiedNativeAdView adView;
  private final Context context;
  private final LinearLayout adsContainer;

  public UnifiedAdsUtil(final LinearLayout adsContainer,
      final UnifiedNativeAdView adView) {
    this.adsContainer = adsContainer;
    this.context = adsContainer.getContext();
    this.adView = adView;
  }


  /**
   * Populates a {@link UnifiedNativeAdView} object with data from a given {@link UnifiedNativeAd}.
   */
  private void populateUnifiedNativeAdView(final UnifiedNativeAd nativeAd) {
    // Set the media view.
    adView.setMediaView((MediaView) adView.findViewById(R.id.ad_media));

    // Set other ad assets.
    adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
    adView.setBodyView(adView.findViewById(R.id.ad_body));
    adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
    adView.setIconView(adView.findViewById(R.id.ad_app_icon));
    adView.setPriceView(adView.findViewById(R.id.ad_price));
    adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
    adView.setStoreView(adView.findViewById(R.id.ad_store));
    adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));

    // The headline and mediaContent are guaranteed to be in every UnifiedNativeAd.
    ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
    adView.getMediaView().setMediaContent(nativeAd.getMediaContent());

    // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
    // check before trying to display them.
    if (nativeAd.getBody() == null) {
      adView.getBodyView().setVisibility(View.INVISIBLE);
    } else {
      adView.getBodyView().setVisibility(View.VISIBLE);
      ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
    }

    if (nativeAd.getCallToAction() == null) {
      adView.getCallToActionView().setVisibility(View.INVISIBLE);
    } else {
      adView.getCallToActionView().setVisibility(View.VISIBLE);
      ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
    }

    if (nativeAd.getIcon() == null) {
      adView.getIconView().setVisibility(View.GONE);
    } else {
      ((ImageView) adView.getIconView()).setImageDrawable(
          nativeAd.getIcon().getDrawable());
      adView.getIconView().setVisibility(View.VISIBLE);
    }

    if (nativeAd.getPrice() == null) {
      adView.getPriceView().setVisibility(View.INVISIBLE);
    } else {
      adView.getPriceView().setVisibility(View.VISIBLE);
      ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
    }

    if (nativeAd.getStore() == null) {
      adView.getStoreView().setVisibility(View.INVISIBLE);
    } else {
      adView.getStoreView().setVisibility(View.VISIBLE);
      ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
    }

    if (nativeAd.getStarRating() == null) {
      adView.getStarRatingView().setVisibility(View.INVISIBLE);
    } else {
      ((RatingBar) adView.getStarRatingView())
          .setRating(nativeAd.getStarRating().floatValue());
      adView.getStarRatingView().setVisibility(View.VISIBLE);
    }

    if (nativeAd.getAdvertiser() == null) {
      adView.getAdvertiserView().setVisibility(View.INVISIBLE);
    } else {
      ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
      adView.getAdvertiserView().setVisibility(View.VISIBLE);
    }

    // This method tells the Google Mobile Ads SDK that you have finished populating your
    // native ad view with this native ad.
    adView.setNativeAd(nativeAd);

    // Get the video controller for the ad. One will always be provided, even if the ad doesn't
    // have a video asset.
    VideoController vc = nativeAd.getVideoController();

    // Create a new VideoLifecycleCallbacks object and pass it to the VideoController. The
    // VideoController will call methods on this object when events occur in the video
    // lifecycle.
    vc.setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
      @Override
      public void onVideoEnd() {
        // Publishers should allow native ads to complete video playback before
        // refreshing or replacing them with another ad in the same UI location.
        super.onVideoEnd();
      }
    });
  }

  public void requestAd() {
    AdLoader.Builder builder = new AdLoader.Builder(context,
        context.getString(R.string.admob_native_advanced));

    // OnUnifiedNativeAdLoadedListener implementation.
    builder.forUnifiedNativeAd(unifiedNativeAd -> {
      // You must call destroy on old ads when you are done with them,
      // otherwise you will have a memory leak.
      if (nativeAd != null) {
        nativeAd.destroy();
      }
      nativeAd = unifiedNativeAd;

      populateUnifiedNativeAdView(unifiedNativeAd);
      adsContainer.removeAllViews();
      adsContainer.addView(adView);
      AppLogger.info(TAG, "Native ad loaded " + unifiedNativeAd.getBody());
    });

    VideoOptions videoOptions = new VideoOptions.Builder()
        .setStartMuted(true)
        .build();

    NativeAdOptions adOptions = new NativeAdOptions.Builder()
        .setVideoOptions(videoOptions)
        .build();

    builder.withNativeAdOptions(adOptions);

    AdLoader adLoader = builder.withAdListener(new AdListener() {
      @Override
      public void onAdFailedToLoad(int errorCode) {
        AppLogger.error(TAG, "Failed to load ads with error code " + errorCode);
      }

      @Override
      public void onAdLoaded() {
        AppLogger.info(TAG, "Native ad loaded correctly");
      }
    }).build();

    adLoader.loadAd(new AdRequest.Builder().build());

  }


  public void destroy() {
    if (nativeAd != null) {
      nativeAd.destroy();
    }
  }
}
