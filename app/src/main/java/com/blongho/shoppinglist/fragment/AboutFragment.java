package com.blongho.shoppinglist.fragment;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.ContextCompat;

import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppUtils;
import com.danielstone.materialaboutlibrary.ConvenienceBuilder;
import com.danielstone.materialaboutlibrary.MaterialAboutFragment;
import com.danielstone.materialaboutlibrary.items.MaterialAboutActionItem;
import com.danielstone.materialaboutlibrary.items.MaterialAboutTitleItem;
import com.danielstone.materialaboutlibrary.model.MaterialAboutCard.Builder;
import com.danielstone.materialaboutlibrary.model.MaterialAboutList;
import com.github.javiersantos.appupdater.AppUpdater;
import com.github.javiersantos.appupdater.enums.Display;
import com.github.javiersantos.appupdater.enums.UpdateFrom;
import com.mikepenz.iconics.IconicsDrawable;

public class AboutFragment extends MaterialAboutFragment {

    private static final String TAG = "AboutFragment";

    private MaterialAboutList createMaterialAboutList(final Context c) {
        Builder appCardBuilder = new Builder();
        final int beginning = 2020;
        final int now = Integer.parseInt(AppUtils.currentYear().trim());
        String year = "";
        if (now > beginning) {
            year += beginning + " - " + now;
        } else {
            year += beginning;
        }
        appCardBuilder.addItem(new MaterialAboutTitleItem.Builder()
                .text(getString(R.string.app_name))
                .desc("© " + year + " " + getString(R.string.author_name))
                .icon(R.mipmap.ic_launcher)
                .build()
                .setOnClickAction(() -> {
                    Uri uri = Uri.parse("market://details?id=" + requireContext().getPackageName());
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
                            | Intent.FLAG_ACTIVITY_NEW_DOCUMENT // requires android 5+
                            | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                    try {
                        startActivity(Intent.createChooser(intent, getString(R.string.menu_rate_app)));
                    } catch (ActivityNotFoundException e) {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse(
                                        "https://play.google.com/store/apps/details?id=" + requireContext()
                                                .getPackageName())));
                    }
                })
        );

        appCardBuilder.addItem(ConvenienceBuilder.createVersionActionItem(c,
                        new IconicsDrawable(c)
                                .sizeDp(18),
                        getString(R.string.app_version),
                        false)
                .setIconRes(R.drawable.ic_info).setOnClickAction(() -> new AppUpdater(requireActivity())
                        .setUpdateFrom(UpdateFrom.GOOGLE_PLAY)
                        .setDisplay(Display.DIALOG)
                        .showAppUpdated(true)
                        .start())
        );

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
                .icon(R.drawable.ic_person)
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

        Builder otherCardBuilder = new Builder();
        otherCardBuilder.title(R.string.other_contributors);

        // otherCardBuilder.cardColor(getResources().getColor(R.color.infoColor));

        otherCardBuilder.addItem(new MaterialAboutActionItem.Builder()
                .icon(new IconicsDrawable(c)
                        .sizeDp(18))
                .icon(R.drawable.ic_person)
                .text("JP Kouma")
                .subTextHtml(getString(R.string.helped_translate, getString(R.string.french)))
                .setIconGravity(MaterialAboutActionItem.GRAVITY_TOP)
                .build()
        );
        otherCardBuilder.addItem(new MaterialAboutActionItem.Builder()
                .icon(new IconicsDrawable(c)
                        .sizeDp(18))
                .icon(R.drawable.ic_person)
                .text("Anton W")
                .subTextHtml(getString(R.string.helped_translate, getString(R.string.swedish)))
                .setIconGravity(MaterialAboutActionItem.GRAVITY_TOP)
                .build()
        );

        return new MaterialAboutList(appCardBuilder.build(), authorCardBuilder.build(),
                otherCardBuilder.build());
    }


    @Override
    protected MaterialAboutList getMaterialAboutList(final Context activityContext) {

        return createMaterialAboutList(activityContext);
    }


}