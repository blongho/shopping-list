package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.SearchView.OnQueryTextListener;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.RecyclerView;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListItemsBinding;
import com.blongho.shoppinglist.interfaces.ItemClickListener;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.Date;
import java.util.List;

import es.dmoral.toasty.Toasty;

import static com.blongho.shoppinglist.util.PreferenceUtil.SORT_TYPE;

public class ListItemsFragment extends Fragment implements
        OnItemMenuClickListener,
        OnEditorActionListener, ItemClickListener {

    private static final String TAG = ListItemsFragment.class.getSimpleName().toUpperCase();
    private ItemViewModel itemViewModel;
    private AdapterListItems adapterItem;
    private ShoppingListViewModel listViewModel;
    private UserViewModel userViewModel;
    private LayoutFragmentShoppingListItemsBinding binding;
    private final BottomSheetCallback BOTTOM_SHEET_CALLBACK = new BottomSheetCallback() {
        @Override
        public void onStateChanged(@NonNull final View bottomSheet, final int newState) {
            switch (newState) {
                case BottomSheetBehavior.STATE_DRAGGING:
                case BottomSheetBehavior.STATE_HALF_EXPANDED:
                case BottomSheetBehavior.STATE_EXPANDED:
                    binding.itemAddButton.setVisibility(View.GONE);
                    binding.itemGoButton.setVisibility(View.VISIBLE);
                    break;
                case BottomSheetBehavior.STATE_SETTLING:
                case BottomSheetBehavior.STATE_COLLAPSED:
                    binding.itemGoButton.setVisibility(View.GONE);
                    binding.itemAddButton.setVisibility(View.VISIBLE);
                    break;
                case BottomSheetBehavior.STATE_HIDDEN:
                    // Do nothing
                    break;
            }
        }

        @Override
        public void onSlide(@NonNull final View bottomSheet, final float slideOffset) {
        }
    };
    private AdsUtil adsUtil;
    private ShoppingListController listController;
    private ItemManager itemManager;
    private ShoppingListManager listManager;
    private TextWatcher inputWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(final CharSequence s, final int start, final int count,
                                      final int after) {

        }

        @Override
        public void onTextChanged(final CharSequence s, final int start, final int before,
                                  final int count) {

        }

        @Override
        public void afterTextChanged(final Editable s) {
            if (s.length() > 0 && s.length() <= getResources()
                    .getInteger(R.integer.max_item_name_length)) {
                binding.itemNameTextInput.setError(null);
            }
        }
    };

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        listViewModel = new ViewModelProvider(requireActivity())
                .get(ShoppingListViewModel.class);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        listController = new ShoppingListController(listViewModel);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = LayoutFragmentShoppingListItemsBinding.inflate(inflater, container, false);
        final RecyclerView recyclerView = binding.recyclerInclude.recyclerView;
        adapterItem = new AdapterListItems();
        adapterItem.setListener(this);
        adapterItem.setItemClickListener(this);
        recyclerView.setAdapter(adapterItem);
        //recyclerView.setPreserveFocusAfterLayout(true);
        final ShoppingList list = listViewModel.getCurrentList().getValue();
        final int sortType = EntryPoint.PREFERENCE.getInteger(SORT_TYPE, 0);
        if (list != null) {
            listViewModel.getItemsWithShoppingListId(list.getId())
                    .observe(getViewLifecycleOwner(), items -> {
                        if (items.isEmpty()) {
                            binding.recyclerEmptyNote.setVisibility(View.VISIBLE);
                        } else {
                            binding.recyclerEmptyNote.setVisibility(View.GONE);
                        }
                        updateList(Stream.of(items)
                                .filterNot(Item::isDeleted)
                                .filterNot(Item::isBought)
                                .toList(), sortType);
            /*if (items.size() > 0) {
              promptForCurrency();
            }*/

                    });
        }

        binding.setItem(new Item());
        binding.setLifecycleOwner(requireActivity());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
        final BottomSheetBehavior<NestedScrollView> bottomSheetBehavior =
                BottomSheetBehavior.from(binding.bottomSheet);
        bottomSheetBehavior.addBottomSheetCallback(BOTTOM_SHEET_CALLBACK);

        binding.itemName.requestFocus();
        userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                Navigation.findNavController(binding.getRoot()).navigate(R.id.action_global_authFragment);
                AppLogger.error(TAG, "onChanged: Current user is null");
                //Toasty.info(requireContext(), "Exiting because of authentication").show();
            } else {
                binding.setUser(user);
                AppLogger.info(TAG, "onChanged: Current user is " + user.getId());
                listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
                        shoppingList -> binding.setShoppingList(shoppingList));
                binding.itemName.setOnEditorActionListener(this);
                binding.itemDescription.setOnEditorActionListener(this);
                binding.itemName.addTextChangedListener(inputWatcher);

                binding.itemAddButton.setOnClickListener(v -> {
                    final Item item = binding.getItem();
                    addItem(item.getName(), item.getDescription());
                });

                binding.itemGoButton.setOnClickListener(v -> {
                    final Item item = binding.getItem();
                    addItem(item.getName(), item.getDescription());
                });
                itemManager = new ItemManager(itemViewModel, binding.getRoot());
                listManager = new ShoppingListManager(listViewModel, binding.getRoot());
                listManager.setItemViewModel(itemViewModel);

                binding.fabAddItem.setOnClickListener(v-> openInput());
                setHasOptionsMenu(true);
                adsUtil = new AdsUtil(binding.adsContainer, requireContext());
                binding.adsContainer.post(() -> adsUtil.loadBanner());
            }
        });

    }

    @Override
    public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // Sometimes pressing the back button does not take the user out of this fragment.
        // Explicitly tell the application what to do here
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        Navigation.findNavController(binding.getRoot()).navigate(
                                R.id.action_global_shoppingListGalleryFragment);
                    }
                });
    }


    private void addItem(final String value, final String itemDescription) {
        if (value.length() > requireContext().getResources()
                .getInteger(R.integer.max_item_name_length)) {
            binding.itemNameTextInput.setError(getString(R.string.error_item_name_long));
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            if (value.isEmpty()) {
                binding.itemNameTextInput.setError(getString(R.string.error_item_name_empty));

                //Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
                return;
            }

            final Item it = new Item(value.trim());
            it.setDescription(itemDescription.trim());
            it.setCost(binding.getItem().getCost());
            final ShoppingList list = binding.getShoppingList();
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
       /* Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_fragment_shopping_list_details);*/

            } else {
                binding.itemNameTextInput.setError(getString(R.string.error_item_name_duplicate));
                //Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
            }
        });
    }

    @Override
    public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
        if (actionId == EditorInfo.IME_ACTION_DONE
                || actionId == EditorInfo.IME_ACTION_GO) {
            final Item item = binding.getItem();
            addItem(item.getName(), item.getDescription());
            return true;
        }
        return false;
    }

    @Override
    public void OnItemMenuClicked(final Item item, final MenuItem menuItem) {
        int id = menuItem.getItemId();
        if (id == R.id.menu_shop_item_edit) {
            itemManager.editItem(item);
        } else if (id == R.id.menu_shop_item_done) {
            itemManager.markItemComplete(item);
        } else if (id == R.id.menu_shop_item_delete) {
            deleteItem(item);
        }

    }

    private void deleteItem(final Item item) {
        itemManager.deleteItem(item);
        Snackbar.make(binding.getRoot(), item.getName() + " " + getString(R.string.deleted), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.undo), v -> {
                    item.setDeleted(false);
                    itemViewModel.update(item);
                }).show();
    }


    @Override
    public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
        inflater.inflate(R.menu.menu_shopping_list, menu);
        MenuItem search = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) search.getActionView();
        searchView.setOnQueryTextListener(new OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(final String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(final String newText) {
                adapterItem.getFilter().filter(newText);
                return false;
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
        final int id = item.getItemId();
        if (id == R.id.menu_shopping_list_share) {
            AppUtils.shareTextToOtherApps(requireContext(),
                    binding.getShoppingList().printable(requireContext()),
                    requireContext().getString(R.string.title_share_shopping_list_with_friends,
                            binding.getShoppingList().getName()));
            return true;
        } else if (id == R.id.menu_shopping_list_edit_name) {
            listManager.renameList(binding.getShoppingList());
            return true;
        } else if (id == R.id.menu_shopping_delete_all) {
            listManager.deleteAllItemsInList(binding.getShoppingList());
            return true;
        } else if (id == R.id.menu_shopping_list_sort) {
            performSort();
            return true;

        } /*else if (id == R.id.show_cost_currency) {
      EntryPoint.PREFERENCE.updateBoolean(SHOW_CURRENCY, true);
      return true;
    }*/
        return super.onOptionsItemSelected(item);
    }

    private void performSort() {
        final List<Item> items = adapterItem.getCurrentList();

        if (items.isEmpty()) {
            Toasty.info(requireContext(), getString(R.string.info_cannot_sort_empty_list)).show();
            return;
        }
        final int sortType = EntryPoint.PREFERENCE.getInteger(SORT_TYPE, 0);

        final String[] choices = requireContext().getResources()
                .getStringArray(R.array.sort_list_choices);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.sort_list))

                .setSingleChoiceItems(choices, sortType, (dialog, which) -> {
                    AppLogger.info(TAG, "performSort: item index is " + which + "->" + choices[which] + " "
                            + "items in list " + items.size());
                    EntryPoint.PREFERENCE.updateInteger(SORT_TYPE, which);
                    updateList(items, which);

                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> {
                    dialog.dismiss();

                })
                .setCancelable(false)
                .create()
                .show();
    }

    @Override
    public void onPause() {
        if (adsUtil != null) {
            adsUtil.pause();
        }
        super.onPause();
    }

    @Override
    public void onResume() {
        if (adsUtil != null) {
            adsUtil.resume();
        }
        super.onResume();
    }

    @Override
    public void onDestroy() {
        if (adsUtil != null) {
            adsUtil.destroy();
        }
        super.onDestroy();
    }

    private void updateList(final List<Item> items, final int sortType) {
        if (items.size() == 0) {
            binding.recyclerEmptyNote.setVisibility(View.VISIBLE);
        }
        switch (sortType) {
            case 0: // a-z name
                adapterItem.setItems(
                        Stream.of(items).sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                                .toList());
                break;
            case 1: // name z-a
                adapterItem.setItems(
                        Stream.of(items).sorted((b, a) -> a.getName().compareToIgnoreCase(b.getName()))
                                .toList());
                break;
            case 2: //cost 0-10
                adapterItem.setItems(Stream.of(items).sorted(
                        (a, b) -> Double.compare(a.getCost(), b.getCost())).toList());
                break;
            case 3: // cost 10 - 0
                adapterItem.setItems(Stream.of(items).sorted(
                        (b, a) -> Double.compare(a.getCost(), b.getCost())).toList());
                break;
            case 4: // updated now - epoch
                adapterItem.setItems(Stream.of(items).sorted(
                        (a, b) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
                break;
            case 5: // updated epoch - now
                adapterItem.setItems(Stream.of(items).sorted(
                        (b, a) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
                break;

        }
    }

    @Override
    public void onItemClicked(final Item item) {
        itemManager.editItem(item);
    }

    private void promptForCurrency() {
        boolean showCurrency =
                PreferenceManager.getDefaultSharedPreferences(requireContext()).getBoolean(getString(R.string.pref_key_show_currency), false);
        if (!showCurrency) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.pref_title_show_currency))
                    .setMessage(getString(R.string.prompt_enable_currency))
                    .setPositiveButton(android.R.string.ok, (dialog, v) -> {
                        Navigation.findNavController(binding.getRoot()).navigate(R.id.action_global_navigation_settings);
                        dialog.dismiss();
                    })
                    .setNegativeButton(R.string.cancel, (dialog, v) -> {
                        dialog.dismiss();
                    })
                    .create()
                    .show();
        }
    }

    private void openInput() {
        InputDialogFragment dialogFragment = InputDialogFragment.newInstance("Add Item into " + binding.getShoppingList().getName(), binding.getShoppingList().getId());
        dialogFragment.setCancelable(false);
        dialogFragment.show(requireActivity().getSupportFragmentManager(), "add_item_dialog");
    }
}
