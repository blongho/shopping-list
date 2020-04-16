package com.blongho.householdexpenses.fragment;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.FragmentCreateShoppingListBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;

import es.dmoral.toasty.Toasty;

public class CreateShoppingListFragment extends Fragment {

    private ShoppingListViewModel shoppingListViewModel;
    private ShoppingList current;
    FragmentCreateShoppingListBinding binding;
    private UserViewModel userViewModel;
    private User user;
    private static final String TAG = "CreateShoppingListFragm";
    private ShoppingListController listController;

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        shoppingListViewModel = new ViewModelProvider(requireActivity())
                .get(ShoppingListViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        listController = new ShoppingListController(shoppingListViewModel);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater,
                             @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        binding = FragmentCreateShoppingListBinding
                .inflate(inflater, container, false);
        binding.setFragment(this);
        final String uid =
                new AppPreferences(requireContext()).getString(AppPreferences.CURRENT_USER_NAME,
                        "username");
        Log.i(TAG, "onCreate: PACKAGE NAME " + requireContext().getPackageName());
        user = userViewModel.selectUserByUserNameOrEmail(uid);
        // There is always a user
        Log.i(TAG, "onCreate: Current user " + user);

        return binding.getRoot();
    }

    public void cancelAction() {
        Navigation.findNavController(requireView()).navigateUp();
    }

    public void proceedFurther() {
        final String value =
                binding.navigationCreateShoppingList.editTextDialogInputValue.getText().toString();
        if (value.trim().isEmpty()) {
            binding.navigationCreateShoppingList.editTextDialogInputValue.setError("Shopping list" +
                    " must have a name");
            return;
        }
        if (!listController.isValid(value)) {
            binding.navigationCreateShoppingList.editTextDialogInputValue.setError("A shopping " +
                    "list with that name exists");
            // todo show popup to accept the current name
            new AlertDialog.Builder(requireContext())
                    .setTitle("Confirm new Shopping list")
                    .setMessage("What do you want to do (CANCEL to enter a new one  OR OK to go " +
                            "to this list)?")
                    .setPositiveButton("OK", (dialog, which) -> {
                        Toasty.success(requireContext(), "Going to shopping list").show();
                        // todo provide logic to go to shopping list
                        dialog.dismiss();
                    }).setNegativeButton("CANCEL", (dialog, which) -> {
                        Toasty.info(requireContext(), "Create a new list..").show();
                        dialog.dismiss();
                    })
                    .setCancelable(false)
                    .create()
                    .show();

        }
        final ShoppingList list = new ShoppingList(value, user.getId());
        list.setCurrent(true);


        new AppPreferences(requireContext()).updateString(AppPreferences.CURRENT_SHOPPING_LIST,
                list.getName());
        shoppingListViewModel.insert(list);
        shoppingListViewModel.setCurrentList(list);
        Navigation.findNavController(requireView())
                .navigate(CreateShoppingListFragmentDirections
                        .actionCreateShoppingListFragmentToNavigationAddItem());


    }
}
