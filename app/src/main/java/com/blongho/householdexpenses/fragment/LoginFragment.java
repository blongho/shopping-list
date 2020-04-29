package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.data.AuthRepository.AuthRepositoryListener;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.viewmodel.LoginViewModel;
import es.dmoral.toasty.Toasty;

public class LoginFragment extends Fragment implements AuthRepositoryListener {

  private static final String TAG = "LoginFragment";
  private LoginViewModel loginViewModel;

  @Nullable
  @Override
  public View onCreateView(@NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    return inflater.inflate(R.layout.layout_fragment_login, container, false);
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    loginViewModel = new ViewModelProvider(requireActivity()).get(LoginViewModel.class);

  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);

    final EditText usernameEditText = view.findViewById(R.id.username);
    final EditText passwordEditText = view.findViewById(R.id.password);
    final Button loginButton = view.findViewById(R.id.login);
    final ProgressBar loadingProgressBar = view.findViewById(R.id.loading);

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
  public void onSuccess(final User user) {
    Toasty.info(requireContext(), "onSuccess says current user is " + user).show();
    Log.i(TAG, "onSuccess: current user is " + user);
  }

  @Override
  public void onFailure(final String failure) {
    Log.e(TAG, "onFailure: Error " + failure);
    Toasty.error(requireContext(), "error " + failure).show();
  }
}
