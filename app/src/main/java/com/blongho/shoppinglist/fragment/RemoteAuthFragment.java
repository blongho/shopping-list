package com.blongho.shoppinglist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.database.remote.RemoteAuthRepository;
import com.blongho.shoppinglist.databinding.FragmentRemoteAuthBinding;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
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
import es.dmoral.toasty.Toasty;
import org.jetbrains.annotations.NotNull;

/**
 * A simple {@link Fragment} subclass. Use the {@link RemoteAuthFragment#newInstance} factory method
 * to create an instance of this fragment.
 */
public class RemoteAuthFragment extends AuthBaseFragment implements AuthBaseFragment.UserAuthenticationListener {

  private static final String TAG = "RemoteAuthFragment";
  private FragmentRemoteAuthBinding binding;
  private GoogleSignInClient googleSignInClient;
  private ProgressBar progressBar;
  private FirebaseAuth mAuth;
  // TODO: Rename parameter arguments, choose names that match
  // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
  private static final String ARG_PARAM1 = "param1";
  private static final String ARG_PARAM2 = "param2";
  private static final int RC_SIGN_IN = 2020;

  // TODO: Rename and change types of parameters
  private String mParam1;
  private String mParam2;

  RemoteAuthRepository remoteAuthRepository;
  public RemoteAuthFragment() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param param1 Parameter 1.
   * @param param2 Parameter 2.
   * @return A new instance of fragment RemoteAuthFragment.
   */
  // TODO: Rename and change types and number of parameters
  public static RemoteAuthFragment newInstance(String param1, String param2) {
    RemoteAuthFragment fragment = new RemoteAuthFragment();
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
    remoteAuthRepository = new RemoteAuthRepository();
    AppLogger.info(TAG, "onCreate called");
  }

  @Override
  public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentRemoteAuthBinding.inflate(inflater, container, false);
    progressBar = binding.progressbar;
    // OnClick listeners to buttons
    binding.buttonSignIn.setOnClickListener(v -> login());
    binding.buttonSignUp.setOnClickListener(v -> signUp());
    binding.googleButton.setOnClickListener(v -> googleSignIn());
    mAuth = FirebaseAuth.getInstance();
    remoteAuthRepository.init(requireContext(), progressBar);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(getString(R.string.default_web_client_id))
        .requestEmail()
        .build();
    googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);
  }

  @Override
  public void onStart() {
    super.onStart();
    // Check if user is signed in (non-null) and update UI accordingly.
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    if (currentUser != null) {
      Toasty.info(requireContext(),
          "OnStart: Current user " + RemoteAuthRepository.userFromFirebaseUser(currentUser)
              .getEmail()).show();
    }

  }

  private void login() {
    boolean valid = true;
    try {
      final String email = binding.fieldEmail.getText().toString();
      final String password = binding.fieldPassword.getText().toString();
      if (email.isEmpty()) {
        binding.layoutEmail.setError(getString(R.string.error_empty_email));
        valid = false;
      }
      if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        binding.layoutEmail.setError(getString(R.string.invalid_email));
        valid = false;
      }
      if (password.isEmpty()) {
        binding.layoutPassword.setError(getString(R.string.error_empty_password));
        valid = false;
      }
      if (password.length() < requireContext().getResources()
          .getInteger(R.integer.min_password_lenght)) {
        binding.layoutPassword.setError(getString(R.string.error_password_short));
        valid = false;
      }
      if (valid) {
        User user = remoteAuthRepository
            .loginWithEmailAndPassword(email, password);
      }

    } catch (NullPointerException e) {
      AppLogger.error(TAG, "Error logging in " + e.getMessage());
    }

  }

  private void signUp() {
    boolean valid = true;
    try {
      final String email = binding.fieldEmail.getText().toString();
      final String password = binding.fieldPassword.getText().toString();
      if (email.isEmpty()) {
        binding.layoutEmail.setError(getString(R.string.error_empty_email));
        valid = false;
      }
      if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        binding.layoutEmail.setError(getString(R.string.invalid_email));
        valid = false;
      }
      if (password.isEmpty()) {
        binding.layoutPassword.setError(getString(R.string.error_empty_password));
        valid = false;
      }
      if (password.length() < requireContext().getResources()
          .getInteger(R.integer.min_password_lenght)) {
        binding.layoutPassword.setError(getString(R.string.error_password_short));
        valid = false;
      }
      if (valid) {
        User user = remoteAuthRepository
            .singUpWithEmailAndPassword(email, password);
      }

    } catch (NullPointerException e) {
      AppLogger.error(TAG, "Error logging in " + e.getMessage());
    }

  }

  private void logout() {
    remoteAuthRepository.logout();
    googleSignInClient.signOut().addOnCompleteListener(requireActivity(),
        task -> updateUI(null));
  }

  @Override
  void updateUser(@Nullable final FirebaseUser firebaseUser) {

  }

  // [START onactivityresult]
  @Override
  public void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
    if (requestCode == RC_SIGN_IN) {
      Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
      try {
        // Google Sign In was successful, authenticate with Firebase
        GoogleSignInAccount account = task.getResult(ApiException.class);
        AppLogger.debug(TAG, "firebaseAuthWithGoogle:" + account.getId());
        firebaseAuthWithGoogle(account.getIdToken());
      } catch (ApiException e) {
        // Google Sign In failed, update UI appropriately
        AppLogger.warn(TAG, "Google sign in failed " + e.getMessage());
        // [START_EXCLUDE]
        updateUI(null);
        // [END_EXCLUDE]
      }
    }
  }

  // [END onactivityresult]
  // [START auth_with_google]
  private void firebaseAuthWithGoogle(String idToken) {
    // [START_EXCLUDE silent]
    progressBar.setVisibility(View.VISIBLE);
    // [END_EXCLUDE]
    AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
    mAuth.signInWithCredential(credential)
        .addOnCompleteListener(requireActivity(), task -> {
          if (task.isSuccessful()) {
            // Sign in success, update UI with the signed-in user's information
            Log.d(TAG, "signInWithCredential:success");
            FirebaseUser user = mAuth.getCurrentUser();
            updateUI(user);
          } else {
            // If sign in fails, display a message to the user.
            Log.w(TAG, "signInWithCredential:failure", task.getException());
            Snackbar.make(binding.getRoot(), "Authentication Failed.", Snackbar.LENGTH_SHORT)
                .show();
            updateUI(null);
          }

          // [START_EXCLUDE]
          progressBar.setVisibility(View.GONE);
          // [END_EXCLUDE]
        });
  }

  private void updateUI(final Object o) {
    if (o == null) {
      Toasty.error(requireContext(), "Firebase user is null").show();
    } else {
      FirebaseUser firebaseUser = (FirebaseUser) o;
      final User user = RemoteAuthRepository.userFromFirebaseUser(firebaseUser);
      Toasty.info(requireContext(), "Current user is " + user.getEmail()).show();
    }
  }
  // [END auth_with_google]

  private void googleSignIn() {
    Intent signInIntent = googleSignInClient.getSignInIntent();
    startActivityForResult(signInIntent, RC_SIGN_IN);
  }

  /***
   * A failure occured
   * @param error What is the error message
   */
  @Override
  public void onAuthFailure(final String error) {

  }

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  @Override
  public void onAuthSuccess(final FirebaseUser firebaseUser) {

  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {

  }
}