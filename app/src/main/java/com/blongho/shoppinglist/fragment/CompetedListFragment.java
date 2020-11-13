package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.USER_HAS_MORE_THAN_ONE_LIST;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter.ShoppingListItemListener;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import java.util.List;

public class CompetedListFragment extends Fragment implements
    ShoppingListItemListener {

  private static final String TAG = "ShoppingListGalleryFrag";
  private ShoppingListViewModel listViewModel;
  private LayoutFragmentShoppingListGalleryBinding binding;
  private AdsUtil adsUtil;
  private ItemViewModel itemViewModel;
  private ShoppingListGalleryAdapter adapter;
  private UserViewModel userViewModel;

  public CompetedListFragment() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListGalleryBinding.inflate(inflater, container, false);
    final RecyclerView recyclerView = binding.galleryRecycler;
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    binding.fabAddList.setVisibility(View.GONE);
    binding.buttonCreateList.setVisibility(View.GONE);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(binding.getRoot()).navigate(R.id.action_global_authFragment);
        AppLogger.error(TAG, "onChanged: Current user is null");
      } else {
        AppLogger.info(TAG, "Current user " + user);
        final List<ShoppingList> shoppingLists = listViewModel.getShoppingListsByUserId(user.getId());
        final List<ShoppingList> completed =
            Stream.of(shoppingLists)
                .filterNot(ShoppingList::isDeleted)
                .filter(ShoppingList::isCompleted)
                .toList();
        if (completed.isEmpty()) {
          binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
          binding.galleryNoShoppingListText.setText(getString(R.string.no_completed_list));
        } else {
          binding.galleryNoShoppingList.setVisibility(View.GONE);
          EntryPoint.PREFERENCE.updateBoolean(USER_HAS_MORE_THAN_ONE_LIST, true);
        }
        adapter.submitList(completed);

        binding.setHistory(this);
        binding.setLifecycleOwner(requireActivity());
        adsUtil = new AdsUtil(binding.adsContainer, requireContext());
      }
    });
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
        new OnBackPressedCallback(true) {
          @Override
          public void handleOnBackPressed() {
            Navigation.findNavController(requireView())
                .navigate(R.id.action_global_shoppingListGalleryFragment);
          }
        });

    binding.adsContainer.post(() -> adsUtil.loadBanner());
  }


  @Override
  public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
    AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_reopen:
        detailsMode(shoppingList);
        break;
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()),
            requireContext().getString(R.string.title_share_shopping_list_with_friends,
                shoppingList.getName()));
        break;
    }
  }

  /**
   * A Card has been clicked. Pass on the ShoppingList and do something with it
   *
   * @param shoppingList the ShoppingList card clicked
   */
  @Override
  public void onCardClicked(final ShoppingList shoppingList) {
    showDetails(shoppingList);
  }

  private void showDetails(final ShoppingList shoppingList) {
    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_shoppingListCompletedItemsFragment);
  }

  private void detailsMode(final ShoppingList shoppingList) {
    /*
    MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
    builder.setTitle(getString(R.string.create_shopping_list));

// Set up the input
    final EditText input = new EditText(requireContext());
// Specify the type of input expected; this, for example, sets the input as a password, and will mask the text
    input.setInputType(InputType.TYPE_CLASS_TEXT);
    builder.setView(input);
    input.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count, final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before, final int count) {

      }

      @Override
      public void afterTextChanged(final Editable s) {
        if (s.toString().isEmpty()) {
          input.setError(getString(R.string.error_empty_shopping_list));
        }
        if (s.length() > getResources().getInteger(R.integer.max_item_name_length)) {
          input.setError(getString(R.string.error_shopping_list_name_too_long));
        }
        if (s.length() > 0 && s.length() <= getResources().getInteger(R.integer.max_item_name_length)) {
          input.setError(null);
        }
      }
    });

    // Set up the buttons
    builder.setPositiveButton(android.R.string.ok, (dialog, which) -> {
      final String listName = input.getText().toString();
      if (listName.isEmpty()) {
        input.setError(getString(R.string.error_empty_shopping_list));
      } else {
        if (listController.isValid(listName)) {
          AppLogger.info(TAG, "Creating a shopping list");
          final long userId =
              EntryPoint.PREFERENCE.getLong(PreferenceUtil.CURRENT_USER_ID, -1L);
          final ShoppingList list = new ShoppingList(listName, userId);
          listViewModel.insert(list);
          EntryPoint.PREFERENCE
              .updateString(PreferenceUtil.CURRENT_SHOPPING_LIST,
                  list.getName());

          ShoppingList created = listViewModel.selectByName(listName);
          listViewModel.setCurrentList(created);
          final List<Item> itemList = shoppingList.getItems();
          List<Item> listItems = new ArrayList<>(itemList);


          LoadingDialog loadingDialog = new LoadingDialog(requireContext());
          loadingDialog.show();
          loadingDialog.setCancelable(false);
          Stream.of(listItems).forEach(item -> {
            item.setId(0);
            itemViewModel.insert(item);
            final Item itemWithId = itemViewModel.getItemByName(item.getName());
            DatabaseUpdateService
                .insert(requireActivity().getApplication(),
                    list.getName(),
                    itemWithId.getName());
          });

          Bundle bundle = new Bundle();
          bundle.putString("label", created.getName());
          listViewModel.setCurrentList(created);
          Navigation.findNavController(requireView())
              .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
          AppLogger.info(TAG, "Going for details of " + created.getName());
          loadingDialog.dismiss();

        } else {
          Toasty.info(requireContext(), getString(R.string.error_duplicate_shopping_list)).show();
          input.setError(getString(R.string.error_duplicate_shopping_list));
        }

      }
    });
    builder.setNegativeButton(android.R.string.no, (dialog, which) -> dialog.cancel());

    builder.setCancelable(false);
    builder.create();
    builder.show();

     */

    Bundle bundle = new Bundle();
    bundle.putString("label", shoppingList.getName());
    final List<Item> itemList = shoppingList.getItems();
    final Item[] items = itemList.toArray(new Item[0]);
    Stream.of(items).forEach(item -> item.setBought(false));
    itemViewModel.update(items);

    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
    AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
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
}
