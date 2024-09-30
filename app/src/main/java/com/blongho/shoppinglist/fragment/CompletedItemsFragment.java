package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.SORT_TYPE;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.SearchView.OnQueryTextListener;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListCompletedItemsBinding;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import es.dmoral.toasty.Toasty;

public class CompletedItemsFragment extends Fragment implements
        OnItemMenuClickListener {

    private static final String TAG = CompletedItemsFragment.class.getSimpleName().toUpperCase();
    private AdapterListItems adapterItems;
    private ShoppingListViewModel listViewModel;
    private UserViewModel userViewModel;
    private LayoutFragmentShoppingListCompletedItemsBinding binding;
    private ItemViewModel itemViewModel;
    private ItemManager itemManager;
    private ShoppingListManager listManager;
    private AdsUtil adsUtil;

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        listViewModel = new ViewModelProvider(requireActivity())
                .get(ShoppingListViewModel.class);
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = LayoutFragmentShoppingListCompletedItemsBinding.inflate(inflater, container, false);
        final RecyclerView recyclerView = binding.recyclerInclude.recyclerView;

        recyclerView
                .setLayoutManager(new LinearLayoutManager(requireContext().getApplicationContext()));
        adapterItems = new AdapterListItems();
        adapterItems.setListener(this);
        recyclerView.setAdapter(adapterItems);
        recyclerView.setPreserveFocusAfterLayout(true);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
                .observe(getViewLifecycleOwner(), items -> {
                    final int sortType = EntryPoint.PREFERENCE.getInteger(SORT_TYPE, 0);

                    final List<Item> inCompletedItems = Stream.of(items)
                            .filter(Item::isBought)
                            .filterNot(Item::isDeleted)
                            .toList();
                    if (inCompletedItems.isEmpty()) {
                        if (binding.getShoppingList() != null) {
                            binding.recyclerEmptyNote.setText(getString(R.string.no_completed_items,
                                    binding.getShoppingList().getName()));
                        }
                        binding.recyclerEmptyNote.setVisibility(View.VISIBLE);
                        binding.metaContainer.setVisibility(View.GONE);

                    } else {
                        binding.recyclerEmptyNote.setVisibility(View.GONE);
                        binding.metaContainer.setVisibility(View.VISIBLE);

                        final double completedItemsCost =
                                Stream.of(inCompletedItems).mapToDouble(Item::getCost).sum();
                        if (completedItemsCost == 0) {
                            binding.completedItemCost.setText("0");
                            binding.metaContainer.setVisibility(View.GONE);
                        } else {
                            binding.completedItemCost
                                    .setText(AppUtils.formatCurrency(requireContext(), completedItemsCost));
                            binding.metaContainer.setVisibility(View.VISIBLE);
                        }
                    }
                    updateList(inCompletedItems, sortType);
                });
        setHasOptionsMenu(true);
        adsUtil = new AdsUtil(binding.adsContainer, requireContext());
    }

    @Override
    public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                Navigation.findNavController(binding.getRoot()).navigate(R.id.action_global_authFragment);
                AppLogger.error(TAG, "onChanged: Current user is null");
            } else {
                AppLogger.info(TAG, "Current user " + user.getId());
                binding.setUser(user);
                listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
                        shoppingList -> binding.setShoppingList(shoppingList));
                itemManager = new ItemManager(itemViewModel, binding.getRoot());
                listManager = new ShoppingListManager(listViewModel, binding.getRoot());
                binding.setLifecycleOwner(requireActivity());
                binding.adsContainer.post(() -> adsUtil.loadBanner());
            }
        });
    }


    @Override
    public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
        inflater.inflate(R.menu.menu_shopping_list, menu);
        menu.removeItem(R.id.menu_shopping_delete_all);
        MenuItem search = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) search.getActionView();
        searchView.setOnQueryTextListener(new OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(final String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(final String newText) {
                adapterItems.getFilter().filter(newText);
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
        } else if (id == R.id.menu_shopping_list_sort) {
            performSort();
            return true;
        }
        return onOptionsItemSelected(item);
    }

    /**
     * Sort the list based on user preference
     */
    private void performSort() {
        final List<Item> items = adapterItems.getCurrentList();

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
                .create()
                .show();
    }


    @Override
    public void OnItemMenuClicked(final Item item, final MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.menu_shop_item_edit) {
            itemManager.editItem(item);
        } else if (menuItem.getItemId() == R.id.menu_shop_item_not_bought) {
            itemManager.markItemUnComplete(item);
        }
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
        switch (sortType) {
            case 0: // a-z name
                adapterItems.setItems(
                        Stream.of(items).sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                                .toList());
                break;
            case 1: // name z-a
                adapterItems.setItems(
                        Stream.of(items).sorted((b, a) -> a.getName().compareToIgnoreCase(b.getName()))
                                .toList());
                break;
            case 2: //cost 0-10
                adapterItems.setItems(Stream.of(items).sorted(
                        (a, b) -> Double.compare(a.getCost(), b.getCost())).toList());
                break;
            case 3: // cost 10 - 0
                adapterItems.setItems(Stream.of(items).sorted(
                        (b, a) -> Double.compare(a.getCost(), b.getCost())).toList());
                break;
            case 4: // updated now - epoch
                adapterItems.setItems(Stream.of(items).sorted(
                        (a, b) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
                break;
            case 5: // updated epoch - now
                adapterItems.setItems(Stream.of(items).sorted(
                        (b, a) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
                break;

        }
    }
}
