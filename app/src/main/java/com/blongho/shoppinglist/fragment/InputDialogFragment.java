package com.blongho.shoppinglist.fragment;

import android.app.Dialog;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.FragmentAddItemDialogBinding;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;

import org.jetbrains.annotations.NotNull;

import java.util.Date;

public class InputDialogFragment extends DialogFragment {
    FragmentAddItemDialogBinding binding;
    private ShoppingListViewModel listViewModel;
    private ItemViewModel itemViewModel;
    private ShoppingListController listController;
    private ItemManager itemManager;
    private ShoppingListManager listManager;
    private UserViewModel userViewModel;
    private static final String TAG = "InputDialogFragment";
    public InputDialogFragment() {
    }

    public static InputDialogFragment newInstance(final String title, final long shoppingListId) {
        InputDialogFragment fragment = new InputDialogFragment();
        Bundle args = new Bundle();
        args.putString("title", title);
        args.putLong("list_id", shoppingListId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        listViewModel = new ViewModelProvider(requireActivity())
                .get(ShoppingListViewModel.class);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        listController = new ShoppingListController(listViewModel);
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        final String title = requireArguments().getString("title", "Add Item");
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        binding = FragmentAddItemDialogBinding.inflate(inflater);
        binding.itemName.requestFocus();
        binding.itemName.addTextChangedListener(nameWatcher);
        binding.setItem(new Item());
        builder.setPositiveButton("Add Item", (dialog, which) -> {
            if (dialog != null) {
                //grabItemDetails();
                //dialog.dismiss();
                addItem();
            }

        }).setNegativeButton(android.R.string.cancel, (dialog, which) -> {
            if (dialog != null) {
                dialog.dismiss();
            }
        }).setCancelable(false)
                .setTitle(title).setView(binding.getRoot());

        return builder.create();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getDialog().getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
    }

    public void onResume() {
        // Store access variables for window and blank point
        Window window = getDialog().getWindow();
        Point size = new Point();
        // Store dimensions of the screen in `size`
        Display display = window.getWindowManager().getDefaultDisplay();
        display.getSize(size);
        window.setLayout((int) (size.x), WindowManager.LayoutParams.WRAP_CONTENT);
        // window.setGravity(Gravity.END);
        // Call super onResume after sizing
        super.onResume();
    }

    private Pair<Integer, Integer> dimensions() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;
        return new Pair<>(width, height);
    }


    private final TextWatcher nameWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            final String input = s.toString();
            if (input.isEmpty()) {
                binding.itemNameParent.setError("Item name cannot be empty");
            } else if (input.length() > 30) {
                binding.itemNameParent.setError("Item name is too long(max=30)");
            }
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    };

    private void grabItemDetails() {

    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        Dialog dialog = getDialog();
        // handles https://code.google.com/p/android/issues/detail?id=17423
        if (dialog != null && getRetainInstance()) {
            dialog.setDismissMessage(null);
        }
        super.onDestroyView();
    }
    private void addItem() {
        final String value = binding.itemName.getText().toString();
        final String itemCost = binding.itemCost.getText().toString();
        final String itemDescription = binding.itemDescription.getText().toString();

        if (value.length() > requireContext().getResources()
                .getInteger(R.integer.max_item_name_length)) {
            binding.itemNameParent.setError(getString(R.string.error_item_name_long));
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            if (value.isEmpty()) {
                binding.itemNameParent.setError(getString(R.string.error_item_name_empty));

                //Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
                return;
            }

            final Item it = new Item(value.trim());
            it.setDescription(itemDescription.trim());
            it.setCost(Double.parseDouble(itemCost));
            long id = requireArguments().getLong("shoppingList", 1);
            final ShoppingList list = listViewModel.selectById(id);
            AppLogger.info(TAG, "ProcessItem Current list is " + list);
            if (!listController.isDuplicateItem(it.getName(), list.getName())) {
                itemViewModel.insert(it);
                list.setUpdatedAt(new Date());
                listViewModel.update(list);

                listViewModel.setCurrentList(list);
                final Item itemWithId = itemViewModel.getItemByName(it.getName());
                DatabaseUpdateService
                        .insert(requireActivity().getApplication(),
                                list.getName(),
                                itemWithId.getName());
                binding.setItem(new Item());
                binding.itemName.requestFocus();
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_fragment_shopping_list_details);

            } else {
                binding.itemNameParent.setError(getString(R.string.error_item_name_duplicate));
                //Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
            }
        });
    }

}
