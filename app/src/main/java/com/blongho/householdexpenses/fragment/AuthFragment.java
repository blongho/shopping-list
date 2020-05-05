package com.blongho.householdexpenses.fragment;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.AuthUI.IdpConfig;
import com.firebase.ui.auth.ErrorCodes;
import com.firebase.ui.auth.IdpResponse;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.Arrays;
import java.util.List;


/**
 * A simple {@link Fragment} subclass. Use the {@link AuthFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AuthFragment extends Fragment {

  // TODO: Rename parameter arguments, choose names that match
  // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
  private static final String ARG_PARAM1 = "param1";
  private static final String ARG_PARAM2 = "param2";
  private static final int RC_SIGN_IN = 21;
  private static final String TAG = "AuthFragment";
  // TODO: Rename and change types of parameters
  private String mParam1;
  private String mParam2;

  public AuthFragment() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param param1 Parameter 1.
   * @param param2 Parameter 2.
   * @return A new instance of fragment AuthFragment.
   */
  // TODO: Rename and change types and number of parameters
  public static AuthFragment newInstance(String param1, String param2) {
    AuthFragment fragment = new AuthFragment();
    Bundle args = new Bundle();
    args.putString(ARG_PARAM1, param1);
    args.putString(ARG_PARAM2, param2);
    fragment.setArguments(args);
    return fragment;
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (getArguments() != null) {
      mParam1 = getArguments().getString(ARG_PARAM1);
      mParam2 = getArguments().getString(ARG_PARAM2);
    }
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    return inflater.inflate(R.layout.layout_fragment_auth, container, false);
    //return null;
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    // Choose authentication providers
    List<IdpConfig> providers = Arrays.asList(
        new AuthUI.IdpConfig.EmailBuilder().build(),
        new AuthUI.IdpConfig.GoogleBuilder().build(),
        new AuthUI.IdpConfig.AnonymousBuilder().build()
    );

// Create and launch sign-in intent
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setLogo(R.mipmap.ic_sign_in_logo)
            .setTheme(R.style.AppTheme)
            .enableAnonymousUsersAutoUpgrade()
            .setTosAndPrivacyPolicyUrls("http://www.example.com", "http://www.example.com")
            .build(),
        RC_SIGN_IN);
  }

  @Override
  public void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == RC_SIGN_IN) {
      IdpResponse response = IdpResponse.fromResultIntent(data);
      if (response != null) {
        AppLogger.info(TAG, "onActivityResult: " + response.toString());
      }

      if (resultCode == RESULT_OK) {
        // Successfully signed in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        AppLogger
            .info(TAG, "onActivityResult: current user " + user.getEmail() + " " + user.getUid()
                + " " + user.getDisplayName() + " " + user.getPhoneNumber());
        // ...
      } else {
        // Sign in failed. If response is null the user canceled the
        // sign-in flow using the back button. Otherwise check
        // response.getError().getErrorCode() and handle the error.
        // ...
        AppLogger.info(TAG, "onActivityResult: error occured");
        // Sign in failed
        if (response == null) {
          // User pressed back button
          showSnackbar(R.string.error_sign_in_cancelled);
          return;
        }

        if (response.getError().getErrorCode() == ErrorCodes.NO_NETWORK) {
          showSnackbar(R.string.error_no_internet_connection);
          return;
        }

        showSnackbar(R.string.error_sign_in_unknown);
        AppLogger.error(TAG, "Sign-in error: " + response.getError());


      }
    }
  }

  private void showSnackbar(@StringRes final int message) {
    Snackbar.make(requireView(), message, Snackbar.LENGTH_SHORT).show();
  }

}
