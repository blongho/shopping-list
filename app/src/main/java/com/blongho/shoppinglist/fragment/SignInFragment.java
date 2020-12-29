package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.database.remote.RemoteAuthRepository;
import com.blongho.shoppinglist.databinding.FragmentSigninBinding;
import com.blongho.shoppinglist.model.User;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import es.dmoral.toasty.Toasty;

/**
 * A placeholder fragment containing a simple view.
 */
public class SignInFragment extends AuthBaseFragment implements
    AuthBaseFragment.UserAuthenticationListener {

  private static final int RC_SIGN_IN = 123;
  private FragmentSigninBinding binding;

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

  }

  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    binding = FragmentSigninBinding.inflate(inflater, container, false);
    binding.progressBar.setVisibility(View.VISIBLE);
    createSignInIntent();
    binding.progressBar.setVisibility(View.INVISIBLE);
    setAuthListener(this);
   /* final TextView textView = root.findViewById(R.id.section_label);
    pageViewModel.getText().observe(requireActivity(), new Observer<String>() {
      @Override
      public void onChanged(@Nullable String s) {
        textView.setText(s);
      }
    });*/
   /* binding.buttonSignIn.setOnClickListener(v -> emailPassWordSignIn());
    binding.facebookButton.setOnClickListener(v -> signInWithFacebook());
    binding.googleButton.setOnClickListener(v -> signInWithGoogle());

    binding.email.addTextChangedListener(emailTextWatcher);*/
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

  /*private void signInWithGoogle() {
    // todo implement
    Snackbar.make(binding.getRoot(), "Processing signInWithGoogle()", Snackbar.LENGTH_SHORT)
        .setAction("ok", null).show();
  }


  private void signInWithFacebook() {
    // todo impelment
    Snackbar.make(binding.getRoot(), "Processing signInWithFacebook()", Snackbar.LENGTH_SHORT)
        .setAction("ok", null).show();
  }

  private void emailPassWordSignIn() {
    // todo implement
    Snackbar.make(binding.getRoot(), "Processing emailPassWordSignIn", Snackbar.LENGTH_SHORT)
        .setAction("ok", null).show();
  }*/

  @Override
  void updateUser(@Nullable final FirebaseUser firebaseUser) {

  }

/*
  public void createSignInIntent() {
    // [START auth_fui_create_intent]
    // Choose authentication providers
    List<IdpConfig> providers = Arrays.asList(
        new AuthUI.IdpConfig.EmailBuilder().build(),
        new AuthUI.IdpConfig.PhoneBuilder().build(),
        new AuthUI.IdpConfig.GoogleBuilder().build(),
        new AuthUI.IdpConfig.FacebookBuilder().build());
//        new AuthUI.IdpConfig.TwitterBuilder().build());

    // Create and launch sign-in intent
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .build(),
        RC_SIGN_IN);
    // [END auth_fui_create_intent]
  }


  public void themeAndLogo() {
    List<IdpConfig> providers = Arrays.asList(
        new AuthUI.IdpConfig.EmailBuilder().build(),
        new AuthUI.IdpConfig.GoogleBuilder().build(),
        new AuthUI.IdpConfig.FacebookBuilder().build(),
        new AuthUI.IdpConfig.TwitterBuilder().build());

    // [START auth_fui_theme_logo]
    startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setLogo(R.mipmap.ic_launcher_round)      // Set logo drawable
            .setTosAndPrivacyPolicyUrls(getString(R.string.app_tos_url),
                getString(R.string.url_privacy_policy))
            .setIsSmartLockEnabled(true, true)
            .build(),
        RC_SIGN_IN);
    // [END auth_fui_theme_logo]
  }
*/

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
    Toasty.success(requireContext(), firebaseUser.getDisplayName()).show();

    final User user = RemoteAuthRepository.userFromFirebaseUser(firebaseUser);
    FirebaseDatabase.getInstance().getReference("users").push().setValue(user);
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