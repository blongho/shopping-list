package com.blongho.shoppinglist.fragment;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.ErrorCodes;
import com.firebase.ui.auth.IdpResponse;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Bernard Longho on 16,December,2020 blongho blongho02@gmail.com
 **/
abstract class AuthBaseFragment extends Fragment {

  private static final List<AuthUI.IdpConfig> providers = Arrays.asList(
      new AuthUI.IdpConfig.PhoneBuilder().build(),
      new AuthUI.IdpConfig.EmailBuilder().build(),
      new AuthUI.IdpConfig.GoogleBuilder().build(),
      new AuthUI.IdpConfig.FacebookBuilder().build());

  private UserAuthenticationListener listener;
  private static final String TAG = "AuthBaseFragment";

  abstract void updateUser(@Nullable final FirebaseUser firebaseUser);

  private static final int RC_SIGN_IN = 123;


  public void createSignInIntent() {

    // Create and launch sign-in intent
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setTheme(R.style.AppTheme)
            .setIsSmartLockEnabled(true, true)
            .setTosAndPrivacyPolicyUrls(getString(R.string.app_tos_url),
                getString(R.string.url_privacy_policy))
            .setLogo(R.mipmap.ic_launcher_round)      // Set logo drawable
            .build(),
        RC_SIGN_IN);
  }

  @Override
  public void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == RC_SIGN_IN) {
      IdpResponse response = IdpResponse.fromResultIntent(data);

      if (resultCode == RESULT_OK) {
        // Successfully signed in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        updateUser(user);
        listener.onAuthSuccess(user);
        // ...
      } else {
        if (response != null) {
          try {
            if (response.getError() != null) {
              final int errorCode = response.getError().getErrorCode();

              if (errorCode == ErrorCodes.INVALID_EMAIL_LINK_ERROR) {
                listener.onAuthFailure(getString(R.string.fui_email_link_wrong_device_message));
              } else if (errorCode == ErrorCodes.EMAIL_LINK_DIFFERENT_ANONYMOUS_USER_ERROR) {
                listener.onAuthFailure(
                    getString(R.string.fui_email_link_different_anonymous_user_message));
              } else if (errorCode == ErrorCodes.EMAIL_LINK_CROSS_DEVICE_LINKING_ERROR) {
                listener
                    .onAuthFailure(getString(R.string.fui_email_link_cross_device_linking_text));
              }
            }
          } catch (Exception exception) {
            listener.onAuthFailure(exception.getMessage());
            AppLogger.error(TAG, "Error authenticating user");
          }

        }
        // Sign in failed. If response is null the user canceled the
        // sign-in flow using the back button. Otherwise check
        // response.getError().getErrorCode() and handle the error.
        // ...
      }
    }
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
        new OnBackPressedCallback(true) {
          @Override
          public void handleOnBackPressed() {
            Navigation.findNavController(requireView())
                .navigateUp();
            /*new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.confirm_exit))
                .setMessage(getString(R.string.info_confirm_exit_app))
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                  d.dismiss();
                  requireActivity().finish();

                })
                .setNegativeButton(android.R.string.cancel, (d, w) -> d.dismiss())
                .create()
                .show();*/

          }
        });
  }

  protected void signOut() {
    AuthUI.getInstance()
        .signOut(requireContext())
        .addOnFailureListener(
            e -> listener
                .onAuthFailure(getString(R.string.signout_failed, e.getCause().getMessage())))
        .addOnCompleteListener(
            task -> listener.onAuthCompleted(getString(R.string.signout_completed)));
  }

  protected void delete() {
    AuthUI.getInstance()
        .delete(requireContext())
        .addOnCompleteListener(task -> {
          listener.onAuthCompleted(getString(R.string.records_deleted));
        });
  }

  protected void themeAndLogo() {
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setLogo(R.mipmap.ic_launcher_round)      // Set logo drawable
            .setTosAndPrivacyPolicyUrls(getString(R.string.app_tos_url),
                getString(R.string.url_privacy_policy))
            .build(),
        RC_SIGN_IN);
  }

  protected void privacyAndTerms() {
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)

            .setTosAndPrivacyPolicyUrls(getString(R.string.app_tos_url),
                getString(R.string.url_privacy_policy))
            .build(),
        RC_SIGN_IN);
  }

  /**
   * Set the User authentication listener
   *
   * @param listener UserAuthenticationListener
   */
  protected void setAuthListener(final UserAuthenticationListener listener) {
    this.listener = listener;
  }

  interface UserAuthenticationListener {

    /***
     * A failure occured
     * @param error What is the error message
     */
    void onAuthFailure(final String error);

    /**
     * An authentication operation succeeded
     *
     * @param firebaseUser The current firebase use
     */
    void onAuthSuccess(final FirebaseUser firebaseUser);

    /**
     * An Operation is completed. Use this to update the UI of the operation
     *
     * @param what What happened
     */
    void onAuthCompleted(final String what);
  }
}
