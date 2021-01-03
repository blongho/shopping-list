package com.blongho.shoppinglist.fragment;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.FragmentSigninBinding;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.Utils;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.AuthUI.IdpConfig;
import com.firebase.ui.auth.ErrorCodes;
import com.firebase.ui.auth.IdpResponse;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.util.Arrays;
import java.util.List;

/**
 * A placeholder fragment containing a simple view.
 */
public class AuthFragment extends Fragment implements
    AuthListener {

  private static final int RC_SIGN_IN = 123;
  private FragmentSigninBinding binding;
  private RemoteUserViewModel userViewModel;

  private static final List<IdpConfig> providers = Arrays.asList(
      new AuthUI.IdpConfig.PhoneBuilder().build(),
      new AuthUI.IdpConfig.EmailBuilder().build(),
      new AuthUI.IdpConfig.GoogleBuilder().build(),
      new AuthUI.IdpConfig.FacebookBuilder().build());

  private AuthListener listener;
  private static final String TAG = "AuthBaseFragment";

  public AuthFragment(){

  }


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
        new Handler(requireActivity().getMainLooper()).post(() -> listener.onAuthSuccess(user));
      } else {
        if (response != null) {
          try {
            if (response.getError() != null) {
              final int errorCode = response.getError().getErrorCode();

              if (errorCode == ErrorCodes.INVALID_EMAIL_LINK_ERROR) {
                new Handler(requireActivity().getMainLooper()).post(() -> listener
                    .onAuthFailure(getString(R.string.fui_email_link_wrong_device_message)));
              } else if (errorCode == ErrorCodes.EMAIL_LINK_DIFFERENT_ANONYMOUS_USER_ERROR) {
                new Handler(requireActivity().getMainLooper()).post(() -> listener.onAuthFailure(
                    getString(R.string.fui_email_link_different_anonymous_user_message)));
              } else if (errorCode == ErrorCodes.EMAIL_LINK_CROSS_DEVICE_LINKING_ERROR) {
                new Handler(requireActivity().getMainLooper()).post(() -> listener
                    .onAuthFailure(getString(R.string.fui_email_link_cross_device_linking_text)));
              }
            }
          } catch (Exception exception) {
            new Handler(requireActivity().getMainLooper())
                .post(() -> listener.onAuthFailure(exception.getMessage()));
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

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(RemoteUserViewModel.class);
  }

  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    binding = FragmentSigninBinding.inflate(inflater, container, false);
    binding.progressBar.setVisibility(View.VISIBLE);
    createSignInIntent();
    binding.progressBar.setVisibility(View.INVISIBLE);
    userViewModel.setAuthListener(this);
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    Navigation.findNavController(requireView()).navigateUp();
  }

  @Override
  public void onStart() {
    super.onStart();

  }

  final private TextWatcher emailTextWatcher = new TextWatcher() {
    @Override
    public void beforeTextChanged(final CharSequence s, final int start, final int count,
        final int after) {

    }

    @Override
    public void onTextChanged(final CharSequence s, final int start, final int before,
        final int count) {
     /* if(!Patterns.EMAIL_ADDRESS.matcher(s).matches()){
        binding.emailParent.setError(getString(R.string.error_empty_email));
      }*/
    }

    @Override
    public void afterTextChanged(final Editable s) {

    }
  };


  /***
   * A failure occured
   * @param error What is the error message
   */
  @Override
  public void onAuthFailure(final String error) {
    Toasty.error(requireContext(), error).show();
  }

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  @Override
  public void onAuthSuccess(final FirebaseUser firebaseUser) {
    final User user = Utils.getUserFromFirebaseUser(firebaseUser);
    userViewModel.setCurrentUser(user);
    userViewModel.insert(user);
    Toasty.success(requireContext(), user.getUsername()).show();
  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {
    Toasty.info(requireContext(), what).show();
  }
}