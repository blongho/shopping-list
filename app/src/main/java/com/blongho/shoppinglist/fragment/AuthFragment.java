package com.blongho.shoppinglist.fragment;

import static android.view.View.VISIBLE;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.FragmentAuthBinding;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class AuthFragment extends Fragment {

  private static final int RC_SIGN_IN = 2222;
  private static final String TAG = "AuthFragment";
  private FragmentAuthBinding binding;
  private UserViewModel userViewModel;
  private GoogleSignInClient mGoogleSignInClient;
  private FirebaseAuth auth;
  private ProgressBar progressBar;
  private final MutableLiveData<User> currentUser = new MutableLiveData<>();
  private FirebaseUser user = null;

  private final TextWatcher passwordWatcher = new TextWatcher() {
    @Override
    public void beforeTextChanged(final CharSequence charSequence, final int i, final int i1, final int i2) {

    }

    @Override
    public void onTextChanged(final CharSequence charSequence, final int i, final int i1, final int i2) {

    }

    @Override
    public void afterTextChanged(final Editable editable) {
      final String password = editable.toString();
      if (!AppUtils.isValidEmail(password)) {
        final String error = getString(R.string.invalid_password);
        binding.passwordInput.setError(error);
      }
    }

  };

  private final TextWatcher emailWatcher = new TextWatcher() {

    @Override
    public void beforeTextChanged(final CharSequence charSequence, final int i, final int i1, final int i2) {

    }

    @Override
    public void onTextChanged(final CharSequence charSequence, final int i, final int i1, final int i2) {

    }

    @Override
    public void afterTextChanged(final Editable editable) {
      final String email = editable.toString();
      if (!AppUtils.isValidEmail(email)) {
        final String error = getString(R.string.invalid_email);
        binding.emailInput.setError(error);
      }
    }
  };

  public AuthFragment() {
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    auth = FirebaseAuth.getInstance();

  }

  @Nullable
  @Override
  public View onCreateView(@NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    binding = FragmentAuthBinding.inflate(inflater, container, false);
    FirebaseUser currentUser = auth.getCurrentUser();
    if (currentUser != null) {
      binding.setUser(userFromFirebaseUser(currentUser));
      userViewModel.setCurrentUser(userFromFirebaseUser(currentUser));
    }
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);

    final EditText emailEditText = binding.username;
    final EditText passwordEditText = binding.password;
    final Button loginButton = binding.loginWithEmail;
    progressBar = binding.loading;

    emailEditText.addTextChangedListener(emailWatcher);
    passwordEditText.addTextChangedListener(passwordWatcher);

    binding.loginWithGoogle.setOnClickListener((v) -> googleAuth());

    loginButton.setOnClickListener(v -> {
      progressBar.setVisibility(VISIBLE);
      loginWithEmailAndPassword(emailEditText.getText().toString(), passwordEditText.getText().toString());
    });
  }

  // """""""""""""""""""""""""""""" AUTH """"""""""""""""""""""""""""""
  //"""""""""""""""""""""""""""""""""""""""""""""""""""""""""""""""""

  public void loginWithGoogle() {
    GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(getString(R.string.default_web_client_id))
        .requestEmail()
        .build();
    mGoogleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);
  }

  @Override
  public void onActivityResult(final int requestCode, final int resultCode, @Nullable final Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
    if (requestCode == RC_SIGN_IN) {
      Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
      try {
        // Google Sign In was successful, authenticate with Firebase
        GoogleSignInAccount account = task.getResult(ApiException.class);
        Log.d(TAG, "firebaseAuthWithGoogle:" + account.getId());
        firebaseAuthWithGoogle(account.getIdToken());
      } catch (ApiException e) {
        AppLogger.warn(TAG, "Google sign in failed");
      }
    }
  }

  private void firebaseAuthWithGoogle(String idToken) {
    binding.loading.setVisibility(VISIBLE);
    AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
    auth.signInWithCredential(credential)
        .addOnCompleteListener(requireActivity(), task -> {
          if (task.isSuccessful()) {
            // Sign in success, update UI with the signed-in user's information
            AppLogger.debug(TAG, "signInWithCredential:success");
            FirebaseUser user = auth.getCurrentUser();
            Navigation.findNavController(binding.getRoot()).navigateUp();
            updateUI(user);
          } else {
            // If sign in fails, display a message to the user.
            AppLogger.error(TAG, "signInWithCredential:failure");
            Snackbar.make(binding.getRoot(), "Authentication Failed.", Snackbar.LENGTH_SHORT).show();
            updateUI(null);
          }
          hideProgressBar();
        });
  }

  private void updateUI(final FirebaseUser user) {
    userViewModel.setCurrentUser(userFromFirebaseUser(user));
  }

  private void googleAuth() {
    loginWithGoogle();
    Intent signInIntent = mGoogleSignInClient.getSignInIntent();
    startActivityForResult(signInIntent, RC_SIGN_IN);
  }

  public void hideProgressBar() {
    binding.loading.setVisibility(View.INVISIBLE);
  }


  public void singUpWithEmailAndPassword(final String email, final String password) {
    auth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(task -> {
          progressBar.setVisibility(View.GONE);
          if (task.isSuccessful()) {
            final FirebaseUser user = auth.getCurrentUser();
            // Sign in success, update UI with the signed-in user's information
            currentUser.setValue(userFromFirebaseUser(user));
            AppLogger.info(TAG, "createUserWithEmail:success " + auth.getCurrentUser().getEmail());
            setLoggedInUser(user);
          } else {
            // If sign in fails, display a message to the user.
            AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());
            //Toasty.info(ctx, ctx.getString(R.string.error_sign_in_cancelled)).show();
          }
        });
  }

  public void loginWithEmailAndPassword(final String email, final String password) {
    auth.signInWithEmailAndPassword(email, password)
        .addOnCompleteListener(task -> {
          progressBar.setVisibility(View.GONE);
          if (task.isSuccessful()) {
            // Sign in success, update UI with the signed-in user's information
            final FirebaseUser user = auth.getCurrentUser();
            AppLogger.info(TAG, "createUserWithEmail:success " + user.getEmail());
          } else {
            // If sign in fails, display a message to the user.
            AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());
          }
        });
  }

  public static User userFromFirebaseUser(final FirebaseUser firebaseUser) {
    if (firebaseUser == null) {
      return null;
    }
    final String name = firebaseUser.getDisplayName();
    final String email = firebaseUser.getEmail();
    final Uri photoUrl = firebaseUser.getPhotoUrl();

    // Check if user's email is verified
    //boolean emailVerified = firebaseUser.isEmailVerified();
    User user = new User();
    user.setEmail(email);
    user.setName(name);
    if (photoUrl != null) {
      user.setImageUrl(photoUrl.getPath());
    }
    return user;
  }

  public void resetPassword(final String email) {
    auth.verifyPasswordResetCode(email)
        .addOnCompleteListener(task -> {
          progressBar.setVisibility(View.GONE);
          if (task.isSuccessful()) {
            // todo logic for password reset
          } else {
            // todo logic for failed pwd reset
          }
        });
  }

  private void setLoggedInUser(FirebaseUser user) {
    this.user = user;
    currentUser.setValue(userFromFirebaseUser(user));
  }


  public boolean isLoggedIn() {
    return user != null;
  }

  public void logout() {
    user = null;
    auth.signOut();
  }
}