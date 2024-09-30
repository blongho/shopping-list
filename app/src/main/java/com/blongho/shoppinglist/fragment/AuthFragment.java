package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.FragmentAuthBinding;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.snackbar.Snackbar;

public class AuthFragment extends Fragment {

    private static final String TAG = AuthFragment.class.getSimpleName().toUpperCase();
    private FragmentAuthBinding binding;
    private UserViewModel userViewModel;

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.inflate(inflater, container, false);
        binding.setUser(new User());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final EditText usernameEditText = binding.username;
        final EditText passwordEditText = binding.password;
        final Button loginButton = binding.loginWithEmail;
        final ProgressBar loadingProgressBar = binding.loading;
        loginButton.setOnClickListener(v -> {
            loadingProgressBar.setVisibility(View.VISIBLE);
            createUser(usernameEditText.getText().toString(), passwordEditText.getText().toString());
        });
        //createUser(binding.getUser().getEmail(), binding.getUser().getPassword());
        final User user = binding.getUser();
        userViewModel.insert(user);
        Navigation.findNavController(binding.getRoot()).navigate(R.id.navigation_shopping_list_gallery);
    }

    void createUser(final String email, final String password) {
        boolean valid = false;
        if (!AppUtils.isValidEmail(email)) {
            final String emailError = getString(R.string.invalid_email);
            binding.emailInput.setError(emailError);
        }
        if (!AppUtils.isValidPassword(password)) {
            final String pwdError = getString(R.string.invalid_password);
            binding.passwordInput.setError(pwdError);
        }
        if (AppUtils.isValidPassword(password) && AppUtils.isValidEmail(email)) {
            valid = true;
        }
        if (!valid) {
            Snackbar.make(binding.getRoot(), "Please fix the errors", Snackbar.LENGTH_LONG).show();
        } else {
            User user = new User();
            EntryPoint.PREFERENCE.setPassword(password);
            user.setEmail(email);
            userViewModel.insert(user);
            Navigation.findNavController(binding.getRoot()).navigate(R.id.navigation_shopping_list_gallery);
        }
        binding.loading.setVisibility(View.GONE);
    }


    private void showLoginFailed(@StringRes Integer errorString) {
        if (getContext() != null && getContext().getApplicationContext() != null) {
            Toast.makeText(
                    getContext().getApplicationContext(),
                    errorString,
                    Toast.LENGTH_LONG).show();
        }
    }
}