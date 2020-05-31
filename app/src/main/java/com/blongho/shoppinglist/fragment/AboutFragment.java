package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import com.blongho.shoppinglist.R;
import com.danielstone.materialaboutlibrary.ConvenienceBuilder;
import com.danielstone.materialaboutlibrary.MaterialAboutFragment;
import com.danielstone.materialaboutlibrary.items.MaterialAboutActionItem;
import com.danielstone.materialaboutlibrary.items.MaterialAboutTitleItem;
import com.danielstone.materialaboutlibrary.model.MaterialAboutCard;
import com.danielstone.materialaboutlibrary.model.MaterialAboutList;
import com.danielstone.materialaboutlibrary.util.OpenSourceLicense;
import com.mikepenz.iconics.IconicsDrawable;

public class AboutFragment extends MaterialAboutFragment {

  private static final String TAG = "AboutFragment";

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);


  }

  @RequiresApi(api = VERSION_CODES.LOLLIPOP)
  private MaterialAboutList createMaterialAboutList(final Context c, final int theme) {
    MaterialAboutCard.Builder appCardBuilder = new MaterialAboutCard.Builder();

    appCardBuilder.addItem(new MaterialAboutTitleItem.Builder()
        .text(getString(R.string.app_name))
        .desc("© 2020 " + getString(R.string.author_name))
        .icon(R.mipmap.ic_sign_in_logo)
        .setOnClickAction(
            ConvenienceBuilder.createWebsiteOnClickAction(c,
                Uri.parse(getString(R.string.author_website))))
        .build());

    appCardBuilder.addItem(ConvenienceBuilder.createVersionActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.app_version),
        false));

    MaterialAboutCard.Builder authorCardBuilder = new MaterialAboutCard.Builder();
    authorCardBuilder.title(getString(R.string.app_author));
//        authorCardBuilder.titleColor(ContextCompat.getColor(c, R.color.colorAccent));

    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text(R.string.author_name)
        .subText(R.string.author_location)
        .icon(new IconicsDrawable(c)
            .sizeDp(18))
        .build());
    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("LinkedIn")
        .subText(getString(R.string.social_linkedIn))
        .icon(R.drawable.ic_linkedin)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c, Uri.parse(getString(R.string.author_linkedIn))))
        .build());
    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("Github")
        .subText(getString(R.string.social_github))
        .icon(R.drawable.ic_github)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c, Uri.parse(getString(R.string.author_github))))
        .build());

    authorCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .text("Twitter")
        .subText(getString(R.string.social_twitter))
        .icon(R.drawable.ic_twitter)
        .setOnClickAction(ConvenienceBuilder
            .createWebsiteOnClickAction(c, Uri.parse(getString(R.string.author_twitter))))
        .build());

    authorCardBuilder.addItem(ConvenienceBuilder.createEmailItem(c,
        c.getDrawable(R.drawable.ic_email),
        getString(R.string.app_send_author_email), false, getString(R.string.author_email),
        ""));



    MaterialAboutCard.Builder convenienceCardBuilder = new MaterialAboutCard.Builder();

    convenienceCardBuilder.title("Convenience Builder");

    convenienceCardBuilder.addItem(ConvenienceBuilder.createVersionActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        getString(R.string.app_version),
        false));

    convenienceCardBuilder.addItem(ConvenienceBuilder.createWebsiteActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Visit Website",
        true,
        Uri.parse("http://danstone.uk")));

    convenienceCardBuilder.addItem(ConvenienceBuilder.createRateActionItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Rate this app",
        null
    ));

    convenienceCardBuilder.addItem(ConvenienceBuilder.createEmailItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Send an email",
        true,
        "apps@danstone.uk",
        "Question concerning MaterialAboutLibrary"));

    convenienceCardBuilder.addItem(ConvenienceBuilder.createPhoneItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Call me",
        true,
        "+44 12 3456 7890"));

    convenienceCardBuilder.addItem(ConvenienceBuilder.createMapItem(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Visit London",
        null,
        "London Eye"));

    MaterialAboutCard.Builder otherCardBuilder = new MaterialAboutCard.Builder();
    otherCardBuilder.title("Other");

    otherCardBuilder.cardColor(Color.parseColor("#c0cfff"));

    otherCardBuilder.addItem(new MaterialAboutActionItem.Builder()
        .icon(new IconicsDrawable(c)
            .sizeDp(18))
        .text("HTML Formatted Sub Text")
        .subTextHtml(
            "This is <b>HTML</b> formatted <i>text</i> <br /> This is very cool because it allows lines to get very long which can lead to all kinds of possibilities. <br /> And line breaks. <br /> Oh and by the way, this card has a custom defined background.")
        .setIconGravity(MaterialAboutActionItem.GRAVITY_TOP)
        .build()
    );

    return new MaterialAboutList(appCardBuilder.build(), authorCardBuilder.build(),
        convenienceCardBuilder.build(), otherCardBuilder.build());
  }

  public static MaterialAboutList createMaterialAboutLicenseList(final Context c) {

    MaterialAboutCard materialAboutLibraryLicenseCard = ConvenienceBuilder.createLicenseCard(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "material-about-library", "2016", "Daniel Stone",
        OpenSourceLicense.APACHE_2);

    MaterialAboutCard androidIconicsLicenseCard = ConvenienceBuilder.createLicenseCard(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "Android Iconics", "2016", "Mike Penz",
        OpenSourceLicense.APACHE_2);

    MaterialAboutCard leakCanaryLicenseCard = ConvenienceBuilder.createLicenseCard(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "LeakCanary", "2015", "Square, Inc",
        OpenSourceLicense.APACHE_2);

    MaterialAboutCard mitLicenseCard = ConvenienceBuilder.createLicenseCard(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "MIT Example", "2017", "Matthew Ian Thomson",
        OpenSourceLicense.MIT);

    MaterialAboutCard gplLicenseCard = ConvenienceBuilder.createLicenseCard(c,
        new IconicsDrawable(c)
            .sizeDp(18),
        "GPL Example", "2017", "George Perry Lindsay",
        OpenSourceLicense.GNU_GPL_3);

    return new MaterialAboutList(
        materialAboutLibraryLicenseCard,
        androidIconicsLicenseCard,
        leakCanaryLicenseCard,
        mitLicenseCard,
        gplLicenseCard);
  }

  @RequiresApi(api = VERSION_CODES.LOLLIPOP)
  @Override
  protected MaterialAboutList getMaterialAboutList(final Context activityContext) {
    return createMaterialAboutList(activityContext, R.style.AppTheme);
  }


}