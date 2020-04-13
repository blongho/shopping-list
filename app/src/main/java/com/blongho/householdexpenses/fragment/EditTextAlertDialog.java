package com.blongho.householdexpenses.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.databinding.EditTextDialogBinding;

public class EditTextAlertDialog extends DialogFragment implements View.OnClickListener {

  private EditTextDialogBinding binding;
  private OnButtonClickListener listener;

  static EditTextAlertDialog newInstance() {
    return new EditTextAlertDialog();
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    binding = EditTextDialogBinding.inflate(inflater, container, false);

    return binding.getRoot();
  }

  public void setTitle(final String title) {
    binding.editTextDialogInputTitle.setText(title);
  }



  public void setListener(final OnButtonClickListener listener) {
    this.listener = listener;
  }

  @Override
  public void onClick(final View v) {

  }

  public interface OnButtonClickListener {

    void onPositiveButtonClicked(final String value);

    void onNegativeButtonClicked();
  }
  boolean isLargeLayout = true;
  public void showDialog(FragmentManager fragmentManager) {
    EditTextAlertDialog newFragment = EditTextAlertDialog.newInstance();

    if (isLargeLayout) {
      // The device is using a large layout, so show the fragment as a dialog
      newFragment.show(fragmentManager, "dialog");
    } else {
      // The device is smaller, so show the fragment fullscreen
      FragmentTransaction transaction = fragmentManager.beginTransaction();
      // For a little polish, specify a transition animation
      transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
      // To make it fullscreen, use the 'content' root view as the container
      // for the fragment, which is always the root view for the activity
      transaction.add(android.R.id.content, newFragment)
          .addToBackStack(null).commit();
    }
  }
}
