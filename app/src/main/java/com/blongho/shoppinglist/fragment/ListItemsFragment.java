package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.SORT_TYPE;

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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.BuildConfig;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.FragmentShoppingListItemsBinding;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.interfaces.ItemClickListener;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.util.Utils;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.NativeExpressAdView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.List;

public class ListItemsFragment extends Fragment implements
    OnItemMenuClickListener,
    OnEditorActionListener, ItemClickListener, RemoteDatabaseListener<Item>,
    AuthListener {


  private NativeExpressAdView adView;
  private static final String TAG = ListItemsFragment.class.getSimpleName().toUpperCase();
  private ItemViewModel itemViewModel;
  private AdapterListItems adapterItem;
  private ShoppingListViewModel listViewModel;
  private RemoteUserViewModel userViewModel;
  //private UserViewModel userViewModel;
  private FragmentShoppingListItemsBinding binding;
  private AdsUtil adsUtil;
  private ShoppingListController listController;
  private ItemManager itemManager;
  private ShoppingListManager listManager;
  private final RemoteDatabaseListener<ShoppingList> remoteDatabaseListenerDbListener = new RemoteDatabaseListener<ShoppingList>() {
    @Override
    public void onSuccess(@Nullable final String message) {
      Toasty.success(requireContext(), message).show();
    }

    @Override
    public void onFailure(final String error) {
      Toasty.error(requireContext(), error).show();
    }

    @Override
    public void onCompletion(final String actionCompleted) {
      Toasty.success(requireContext(), actionCompleted).show();
    }
  };
  private final BottomSheetCallback BOTTOM_SHEET_CALLBACK = new BottomSheetCallback() {
    @Override
    public void onStateChanged(@NonNull final View bottomSheet, final int newState) {
      switch (newState) {
        case BottomSheetBehavior.STATE_DRAGGING:
        case BottomSheetBehavior.STATE_HALF_EXPANDED:
        case BottomSheetBehavior.STATE_EXPANDED:
          binding.itemAddButton.setVisibility(View.GONE);
          break;
        case BottomSheetBehavior.STATE_SETTLING:
        case BottomSheetBehavior.STATE_COLLAPSED:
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


  private final TextWatcher ItemCostWatcher = new TextWatcher() {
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
      if (binding.itemQuantity.getText().toString() == null) {
        binding.itemQuantity.setText("1");
      }
      final String quantity = binding.itemQuantity.getText().toString();
      if (quantity.isEmpty() || quantity == null) {
        binding.itemQuantity.setText("1");
      }
      final String unit_cost = binding.itemUnitCost.getText().toString();
      if (unit_cost.isEmpty() || unit_cost == null) {
        binding.itemUnitCost.setText("0");
      }
      double items = 1;
      double unitCost = 0;
      try {
        items = Double.parseDouble(quantity);
        unitCost = Double.parseDouble(unit_cost);
      } catch (NumberFormatException e) {
        AppLogger.error(TAG, "Bad character for number entered");
        /*binding.navigationEditItem.itemEditQuantityHint
            .setError(getString(R.string.error_bad_number_format));*/
      }
      binding.getItem().setUnitCost(unitCost);
      binding.getItem().setQuantity(items);
      binding.getItem().setCost(unitCost * items);
    }
  };

  private final TextWatcher inputWatcher = new TextWatcher() {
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

    userViewModel = new ViewModelProvider(requireActivity()).get(RemoteUserViewModel.class);
    listController = new ShoppingListController(listViewModel);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    binding = FragmentShoppingListItemsBinding.inflate(inflater, container, false);
    final RecyclerView recyclerView = binding.recyclerInclude.recyclerView;
    adapterItem = new AdapterListItems();
    adapterItem.setListener(this);
    adapterItem.setItemClickListener(this);
    binding.itemUnitCost.setOnEditorActionListener(this);
    binding.itemQuantity.setOnEditorActionListener(this);
    binding.itemDescription.setOnEditorActionListener(this);
    binding.itemName.setOnEditorActionListener(this);
    binding.itemQuantity.addTextChangedListener(ItemCostWatcher);
    binding.itemUnitCost.addTextChangedListener(ItemCostWatcher);
    binding.buttonDone.setOnClickListener(v -> addItem());
    binding.itemName.requestFocus();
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
    itemViewModel.setDatabaseListener(this);
    userViewModel.setAuthListener(this);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {

    final BottomSheetBehavior<NestedScrollView> bottomSheetBehavior =
        BottomSheetBehavior.from(binding.bottomSheet);
    bottomSheetBehavior.addBottomSheetCallback(BOTTOM_SHEET_CALLBACK);

    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_auth);
        AppLogger.error(TAG, "onChanged: Current user is null");
        //Toasty.info(requireContext(), "Exiting because of authentication").show();
      } else {
        binding.setUser(user);
        AppLogger.info(TAG, "onChanged: Current user is " + user.getId());
        listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
            shoppingList -> binding.setShoppingList(shoppingList));
        itemViewModel.getItemsInShoppingList(binding.getShoppingList().getName()).observe(
            getViewLifecycleOwner(), items -> {
              if (!items.isEmpty() || items != null) {
                binding.getShoppingList().setItems(items);
                for (final Item item : items) {
                  AppLogger.info("Item from database", item.toString());
                }
              }
            });
        binding.itemName.setOnEditorActionListener(this);
        binding.itemDescription.setOnEditorActionListener(this);
        binding.itemName.addTextChangedListener(inputWatcher);

        binding.itemAddButton.setOnClickListener(v -> addItem());

        itemManager = new ItemManager(itemViewModel, binding.getRoot());
        listManager = new ShoppingListManager(listViewModel, binding.getRoot());
        listManager.setItemViewModel(itemViewModel);

        setHasOptionsMenu(true);
        adsUtil = new AdsUtil(binding.adsContainer, requireContext());
        binding.adsContainer.post(() -> adsUtil.loadBanner());
        listViewModel.setDatabaseListener(remoteDatabaseListenerDbListener);
        /*innerAdsContainer = binding.getRoot().findViewById(R.id.inner_ads_container);
        unifiedAdsUtil = new UnifiedAdsUtil(innerAdsContainer, binding.getRoot().findViewById(R.id.native_ad_view));
        unifiedAdsUtil.requestAd();*/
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

  @Override
  public void onResume() {
    if (adsUtil != null) {
      adsUtil.resume();
    }
    if (listViewModel != null) {
      itemViewModel.setDatabaseListener(this);
      super.onResume();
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
  public void onDestroy() {
    if (adsUtil != null) {
      adsUtil.destroy();
    }
   /* if (unifiedAdsUtil != null) {
      unifiedAdsUtil.destroy();
    }*/
    super.onDestroy();
  }

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
    MenuItem search = menu.findItem(R.id.action_search);
    SearchView searchView = (SearchView) search.getActionView();
    searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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
      Utils.shareTextToOtherApps(requireContext(),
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

      final ShoppingList list = binding.getShoppingList();
      it.setShoppingList(list.getName());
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

  private void addItem() {
    final Item it = binding.getItem();
    final String value = it.getName();
    final String itemDescription = it.getDescription();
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

      it.setDescription(itemDescription.trim());
      final ShoppingList list = binding.getShoppingList();
      list.setOwner(binding.getUser().getUsername());

      it.setShoppingList(list.getName());
      if (!BuildConfig.isFreemium) {
        it.setOwner(list.getName());
      }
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

  private NativeExpressAdView getAddView() {
    if (adView != null) {
      return adView;
    }
    adView = new NativeExpressAdView(requireContext());

    adView.setAdUnitId(getString(R.string.admob_native_id));
    adView.setAdSize(new AdSize(AdSize.FULL_WIDTH, 80));

    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    adView.setLayoutParams(layoutParams);
    AdRequest request = new AdRequest.Builder()
        .build();
    adView.loadAd(request);

    return adView;
  }

  private void updateList(final List<Item> items, final int sortType) {
    /*if (items.size() == 2) {
      innerAdsContainer.removeAllViews();
      innerAdsContainer.addView(getAddView());
      innerAdsContainer.setVisibility(View.VISIBLE);
    } else {
      innerAdsContainer.removeAllViews();
      innerAdsContainer.setVisibility(View.GONE);
    }*/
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
            (b, a) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
        break;
      case 5: // updated epoch - now
        adapterItem.setItems(Stream.of(items).sorted(
            (a, b) -> a.getUpdatedAt().compareTo(b.getCreatedAt())).toList());
        break;

    }
  }

  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE
        || actionId == EditorInfo.IME_ACTION_GO) {
      addItem();
      return true;
    }
    return false;
  }

  @Override
  public void OnItemMenuClicked(final Item item, final MenuItem menuItem) {
    int id = menuItem.getItemId();
    if (id == R.id.menu_shop_item_edit) {
      itemManager.editItem(item);
    /*} else if (id == R.id.menu_shop_item_done) {
      itemManager.markItemComplete(item);*/
    } else if (id == R.id.menu_shop_item_delete) {
      deleteItem(item);
    }

  }

  private void deleteItem(final Item item) {
    itemManager.deleteItem(item);
    Snackbar.make(binding.getRoot(), item.getName() + " " + getString(R.string.deleted),
        Snackbar.LENGTH_LONG)
        .setAction(getString(R.string.undo), v -> {
          item.setDeleted(false);
          itemViewModel.update(item);
        }).show();
  }

  @Override
  public void onItemClicked(final Item item) {
    itemManager.editItem(item);
  }

  @Override
  public void onCheckBoxClicked(final Item item) {
    itemManager.markItemComplete(item);
  }


  /**
   * On success.
   *
   * @param message the success message
   */
  @Override
  public void onSuccess(@Nullable final String message) {
    Toasty.success(requireContext(), message).show();
  }

  /**
   * On failure.
   *
   * @param error the error
   */
  @Override
  public void onFailure(final String error) {
    Toasty.error(requireContext(), error).show();
  }

  /**
   * On completion.
   *
   * @param actionCompleted the action completed
   */
  @Override
  public void onCompletion(final String actionCompleted) {
    Toasty.info(requireContext(), actionCompleted).show();
  }

  /***
   * A failure occured
   * @param error What is the error message
   */
  @Override
  public void onAuthFailure(final String error) {
    Toasty.error(requireContext(), error).show();
  }

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  @Override
  public void onAuthSuccess(final FirebaseUser firebaseUser) {
    userViewModel.setCurrentUser(Utils.getUserFromFirebaseUser(firebaseUser));
  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {
    Toasty.info(requireContext(), what).show();
    Utils.makeSnackBar(binding.getRoot(), what);
  }

}
