package com.blongho.shoppinglist.util;

import android.app.ProgressDialog;
import android.content.Context;

import com.blongho.shoppinglist.R;

public class LoadingDialog extends ProgressDialog {

    /**
     * Creates a Progress dialog.
     *
     * @param context the parent context use the parent {@code context}'s default alert dialog theme
     */
    public LoadingDialog(final Context context) {
        super(context, R.style.AppTheme);
        setIndeterminate(true);
    }

    public static LoadingDialog getDefault(Context context) {
        LoadingDialog loadingDialog = new LoadingDialog(context);
        loadingDialog.setTitle(context.getString(R.string.info_page_loading));
        loadingDialog.setMessage(context.getString(R.string.prompt_polite_wait));
        return loadingDialog;
    }

    public void setup(final String title, final String message) {
        setTitle(title);
        setMessage(message);
    }

    public void close() {
        super.cancel();
    }
}
