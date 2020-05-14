package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.blongho.shoppinglist.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public abstract class AuthBaseFragment extends Fragment {

  private ProgressBar mProgressBar;
  protected FirebaseAuth firebaseAuth;
  @Override
  public void onStart() {
    super.onStart();
    firebaseAuth = FirebaseAuth.getInstance();
  }

  protected void setProgressBar(ProgressBar progressBar) {
    mProgressBar = progressBar;
  }

  protected void showProgressBar() {
    if (mProgressBar != null) {
      mProgressBar.setVisibility(View.VISIBLE);
    }
  }

  protected void hideProgressBar() {
    if (mProgressBar != null) {
      mProgressBar.setVisibility(View.INVISIBLE);
    }
  }

  protected void hideKeyboard(View view) {
    final InputMethodManager imm =
        (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
    if (imm != null) {
      imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
  }

  @Override
  public void onStop() {
    super.onStop();
    hideProgressBar();
  }

  /**
   * Update the UI based on the inputs gotten
   *
   * @param firebaseUser the firebase user. This can be null
   */
  abstract void updateUI(@Nullable final FirebaseUser firebaseUser);


}
