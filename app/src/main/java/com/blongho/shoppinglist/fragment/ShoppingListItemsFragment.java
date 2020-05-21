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
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListItemsBinding;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AdsLoader;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback;
import com.google.android.material.snackbar.Snackbar;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.List;

public class ShoppingListItemsFragment extends Fragment implements
    AdapterListItems.OnItemContextMenuLister,
    OnEditorActionListener {

  private BottomSheetBehavior bottomSheetBehavior;
  private AdsLoader adsLoader;
  private static final String TAG = "ShoppingListItemsFragme";
  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterListItems adapterItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListItemsBinding binding;
  private ShoppingListController listController;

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
    recyclerView = binding.recyclerView;
    adapterItem = new AdapterListItems();
    adapterItem.setListener(this);
    recyclerView.setAdapter(adapterItem);
    recyclerView.setPreserveFocusAfterLayout(true);
    listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
        .observe(getViewLifecycleOwner(), items -> {
          if (items.isEmpty()) {
            binding.recyclerEmptyNote.setVisibility(View.VISIBLE);
          } else {
            binding.recyclerEmptyNote.setVisibility(View.GONE);
          }
          adapterItem.submitList(
              Stream.of(items).filterNot(Item::isDeleted)
                  .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                  .toList());
        });

    adsLoader = new AdsLoader(binding.adView);
    adsLoader.makeRequest();
    binding.setItem(new Item());
    binding.setLifecycleOwner(requireActivity());

    return binding.getRoot();
  }


  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet);
    bottomSheetBehavior.addBottomSheetCallback(BOTTOM_SHEET_CALLBACK);
    binding.itemName.requestFocus();
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        // todo send user to authentication
        AppLogger.error(TAG, "onChanged: Current user is null");
        //Toasty.info(requireContext(), "Exiting because of authentication").show();
      }
      binding.setUser(user);
    });
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> binding.setShoppingList(shoppingList));
    binding.itemName.setOnEditorActionListener(this);
    binding.itemDescription.setOnEditorActionListener(this);
    binding.itemName.addTextChangedListener(inputWatcher);
    //Use RequestConfiguration.Builder().setTestDeviceIds(Arrays.asList(
    //  "05E51DAE4EED6043894226B46C509B31")


    binding.itemAddButton.setOnClickListener(
        v -> {
          final Item item = binding.getItem();
          addItem(item.getName(),
              item.getDescription());
        });

    binding.itemGoButton.setOnClickListener(
        v -> {
          final Item item = binding.getItem();
          addItem(item.getName(),
              item.getDescription());
        });
    setHasOptionsMenu(true);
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
                ShoppingListItemsFragmentDirections
                    .actionGlobalShoppingListGalleryFragment());
          }
        });
  }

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

  private void addItem(final String value, final String itemDescription) {
    if (value.length() > requireContext().getResources()
        .getInteger(R.integer.max_item_name_length)) {
      binding.itemNameTextInput.setError(getString(R.string.error_item_name_long));
      return;
    }
    new Handler(Looper.getMainLooper()).post(() -> {
      if (value.isEmpty()) {
        binding.itemNameTextInput.setError(getString(R.string.error_item_name_empty));

        Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }

      final Item it = new Item(value);
      it.setDescription(itemDescription);
      final ShoppingList list = binding.getShoppingList();
      AppLogger.info(TAG, "ProcessItem Current list is " + list);
      if (!listController.isDuplicateItem(it.getName(), list.getName())) {
        itemViewModel.insert(it);
        list.setUpdatedAt(new Date());
        listViewModel.update(list);
        Toasty.success(requireContext(), it.getName() + " " + getString(R.string.info_inserted))
            .show();
        listViewModel.setCurrentList(list);
        final Item itemWithId = itemViewModel.getItemByName(it.getName());
        DatabaseUpdateService
            .insert(requireActivity().getApplication(),
                list.getName(),
                itemWithId.getName());
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_fragment_shopping_list_details);

      } else {
        binding.itemNameTextInput.setError(getString(R.string.error_item_name_duplicate));
        //Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
      }
    });
  }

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
  public void onItemClick(final Item item, final MenuItem menuItem) {
    switch (menuItem.getItemId()) {
      case R.id.menu_shop_item_edit:
        editItem(item);
        break;
      case R.id.menu_shop_item_delete:
        deleteItem(item);
        break;
      case R.id.menu_shop_item_done:
        completeItem(item);
        break;
    }

  }

  private void completeItem(final Item item) {
    item.setBought(true);
    itemViewModel.update(item);
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details);
  }

  private void deleteItem(final Item item) {
    item.setDeleted(true);
    itemViewModel.update(item);
    Snackbar snackbar = Snackbar.make(binding.getRoot(),
        item.getName() + " " + getString(R.string.item_deleted), Snackbar.LENGTH_LONG)
        .setAction(getString(R.string.undo), v -> {
          item.setDeleted(false);
          itemViewModel.insert(item);
        });
    snackbar.show();
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details);
  }

  private void editItem(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);
  }

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_share:
        shareList();
        return true;
      case R.id.menu_shopping_list_edit_name:
        renameList();
        return true;
      case R.id.menu_shopping_complete_all:
        completeAllItems();
        return true;
      case R.id.menu_shopping_delete_all:
        deleteAllItems();
        return true;
      default:
        return super.onOptionsItemSelected(item);
    }
  }

  private void deleteAllItems() {
    ShoppingList list = binding.getShoppingList();
    List<Item> items = list.getItems();
    Stream.of(items).forEach(
        item -> {
          item.setDeleted(true);
          itemViewModel.update(item);
        }
    );
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details);
  }

  private void completeAllItems() {
    ShoppingList list = binding.getShoppingList();
    List<Item> items = list.getItems();
    Stream.of(items).forEach(
        item -> {
          item.setBought(true);
          itemViewModel.update(item);
        }
    );
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details);
  }

  private void renameList() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final Bundle edit_bundle = new Bundle();
      edit_bundle.putString("command", "edit");
      edit_bundle.putString("list", binding.getShoppingList().getName());
      listViewModel.setCurrentList(binding.getShoppingList());
      Navigation.findNavController(binding.getRoot())
          .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
      AppLogger.info(TAG, "Editing " + binding.getShoppingList().getName());
    });
  }

  private void shareList() {
    new Handler(Looper.getMainLooper()).post(() -> {
      AppUtils.shareTextToOtherApps(requireContext(),
          binding.getShoppingList().printable(requireContext()),
          getString(R.string.title_share_shopping_list_with_friends,
              binding.getShoppingList().getName()));
    });
  }

  @Override
  public void onPause() {
    adsLoader.pause();
    super.onPause();
  }

  @Override
  public void onResume() {
    adsLoader.resume();
    super.onResume();
  }

  @Override
  public void onDestroy() {
    adsLoader.destroy();
    super.onDestroy();
  }
}
