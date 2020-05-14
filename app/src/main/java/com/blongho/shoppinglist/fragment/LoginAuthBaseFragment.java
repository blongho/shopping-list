package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.LayoutFragmentLoginBinding;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.viewmodel.AuthViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;

public class LoginAuthBaseFragment extends AuthBaseFragment {

  private static final String TAG = "LoginFragment";
  private AuthViewModel authViewModel;
  private LayoutFragmentLoginBinding binding;
  private FirebaseAuth firebaseAuth;
  private FirebaseAuth.AuthStateListener authStateListener;

  @Nullable
  @Override
  public View onCreateView(@NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    binding = LayoutFragmentLoginBinding.inflate(inflater, container, false);
    return binding.getRoot();
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    //loginViewModel = new ViewModelProvider(requireActivity()).get(LoginViewModel.class);
    firebaseAuth = FirebaseAuth.getInstance();
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    setUpAuthListener();
    ;
    final EditText usernameEditText = view.findViewById(R.id.auth_email);
    final EditText passwordEditText = view.findViewById(R.id.auth_password);
    final Button loginButton = view.findViewById(R.id.auth_button_login);
    setProgressBar(binding.authLoading);
    Spanned policy = Html.fromHtml(getString(R.string.tos_and_pp));
    MaterialTextView termsOfUse = (MaterialTextView) view.findViewById(R.id.auth_tos_and_pp);
    termsOfUse.setText(policy);
    termsOfUse.setMovementMethod(LinkMovementMethod.getInstance());
/*
    loginViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        Toasty.info(requireContext(), "Current user is " + user).show();
      }
    });

    passwordEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {

      @Override
      public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
        if (actionId == EditorInfo.IME_ACTION_DONE) {
          loginViewModel.login(requireActivity(), usernameEditText.getText().toString(),
              passwordEditText.getText().toString());
        }
        return false;
      }
    });

    loginButton.setOnClickListener(new View.OnClickListener() {
      @Override
      public void onClick(View v) {
        loadingProgressBar.setVisibility(View.VISIBLE);
        loginViewModel.login(requireActivity(), usernameEditText.getText().toString(),
            passwordEditText.getText().toString());
      }
    });
     */

  }


  @Override
  public void onStart() {
    super.onStart();
    firebaseAuth.addAuthStateListener(authStateListener);
    // Check if user is signed in (non-null) and update UI accordingly.
    FirebaseUser currentUser = firebaseAuth.getCurrentUser();
    updateUI(currentUser);
  }


  private void showLoginFailed(@StringRes Integer errorString) {
    if (getContext() != null && getContext().getApplicationContext() != null) {
      Toast.makeText(
          getContext().getApplicationContext(),
          errorString,
          Toast.LENGTH_LONG).show();
    }

  }

  @Override
  public void onViewStateRestored(@Nullable final Bundle savedInstanceState) {
    super.onViewStateRestored(savedInstanceState);

  }


  private void setUpAuthListener() {
    authStateListener = firebaseAuth -> {
      FirebaseUser fbUser = firebaseAuth.getCurrentUser();
      if (fbUser != null) {
        AppLogger.info(TAG, "onAuthStateChanged: user exist " + fbUser.getUid());
      } else {
        // user is logged out
        AppLogger.info(TAG, "onAuthStateChanged: user signed out");
      }
    };
  }


  /**
   * Update the UI based on the inputs gotten
   */
  @Override
  void updateUI(@Nullable final FirebaseUser firebaseUser) {

  }
}
