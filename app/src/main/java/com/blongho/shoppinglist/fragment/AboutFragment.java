package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import com.blongho.shoppinglist.BuildConfig;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.danielstone.materialaboutlibrary.ConvenienceBuilder;
import com.danielstone.materialaboutlibrary.MaterialAboutFragment;
import com.danielstone.materialaboutlibrary.items.MaterialAboutActionItem;
import com.danielstone.materialaboutlibrary.items.MaterialAboutTitleItem;
import com.danielstone.materialaboutlibrary.model.MaterialAboutCard.Builder;
import com.danielstone.materialaboutlibrary.model.MaterialAboutList;
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity;
import com.mikepenz.iconics.IconicsDrawable;

public class AboutFragment extends MaterialAboutFragment {

  private static final String TAG = "AboutFragment";
  private MaterialAboutList createMaterialAboutList(final Context c) {
    Builder appCardBuilder = new Builder();

    appCardBuilder.addItem(new MaterialAboutTitleItem.Builder()
        .text(getString(R.string.app_name))
        .desc("© 2020 " + getString(R.string.author_name))
        .icon(R.mipmap.ic_launcher)
        .build());

    appCardBuilder.addItem(ConvenienceBuilder.createVersionActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.app_version),
        false)
        .setIconRes(R.drawable.ic_info));

    appCardBuilder.addItem(ConvenienceBuilder.createWebsiteActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.report_an_issue),
        false,
        Uri.parse(getString(R.string.app_issue_report_url)))
        .setIconRes(R.drawable.ic_bug));

    Builder authorCardBuilder = new Builder();
    authorCardBuilder.title(getString(R.string.app_author));
    //authorCardBuilder.titleColor(ContextCompat.getColor(c, R.color.colorAccent));

    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text(R.string.author_name)
        .subText(R.string.author_location)
        .icon(new IconicsDrawable(c)
            .sizeDp(18))
        .setOnClickAction(
            ConvenienceBuilder.createWebsiteOnClickAction(c,
                Uri.parse(getString(R.string.author_website))))
        .build());

    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("LinkedIn")
        .subText(getString(R.string.author_social_handle_linkedIn))
        .icon(R.drawable.ic_linkedin)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c,
                Uri.parse(getString(R.string.author_social_url_linkedIn))))
        .build());
    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("Github")
        .subText(getString(R.string.author_social_handle_github))
        .icon(R.drawable.ic_github)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c, Uri.parse(getString(R.string.author_social_url_github))))
        .build());

    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("Twitter")
        .subText(getString(R.string.author_social_handle_twitter))
        .icon(R.drawable.ic_twitter)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c,
                Uri.parse(getString(R.string.author_social_url_twitter))))
        .build());

    authorCardBuilder.addItem(ConvenienceBuilder.createEmailItem(c,
        ContextCompat.getDrawable(c, R.drawable.ic_email),
        getString(R.string.app_send_author_email), false, getString(R.string.author_social_email),
        ""));

    Builder communicationBuilder = new Builder();
    communicationBuilder.title(getString(R.string.communication));
    communicationBuilder.addItem(ConvenienceBuilder.createRateActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.rate_this_app),
        null
    )
        .setIconRes(R.drawable.ic_rate));

    communicationBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text(getString(R.string.menu_share_app_extended, getString(R.string.app_name)))
        .icon(R.drawable.ic_share)
        .setOnClickAction(this::shareApp)
        .build()
    );

    Builder info = new Builder();
    info.title(getString(R.string.about_app));
    info.addItem(ConvenienceBuilder.createWebsiteActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.privacy_policy),
        false,
        Uri.parse(getString(R.string.url_privacy_policy)))
        .setIconRes(R.drawable.ic_privacy));

    info.addItem(ConvenienceBuilder.createWebsiteActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.terms_of_service),
        false,
        Uri.parse(getString(R.string.app_tos_url)))
        .setIconRes(R.drawable.ic_info));

    info.addItem(new MaterialAboutActionItem.Builder()
        .text(R.string.oss_libraries)
        .setOnClickAction(this::openSources)
        .build());
    return new MaterialAboutList(appCardBuilder.build(), authorCardBuilder.build());
  }

  private void openSources() {
    startActivity(new Intent(requireContext(), OssLicensesMenuActivity.class));
  }

  private void shareApp() {
    try {
      Intent shareIntent = new Intent(Intent.ACTION_SEND);
      shareIntent.setType("text/plain");
      shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
      String shareString =
          getString(R.string.share_with_friends_text_and_link, getString(R.string.app_name));
      shareString += BuildConfig.APPLICATION_ID;
      shareIntent.putExtra(Intent.EXTRA_TEXT, shareString);
      startActivity(Intent.createChooser(shareIntent, getString(R.string.share_with_title)));
    } catch (Exception e) {
      AppLogger.error(TAG, e.getLocalizedMessage());
    }
  }


  @Override
  protected MaterialAboutList getMaterialAboutList(final Context activityContext) {

    return createMaterialAboutList(activityContext);
  }


}