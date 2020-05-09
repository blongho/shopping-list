package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.ExpandableListView.OnGroupClickListener;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.database.local.ShoppingListItemRepository;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ShoppingListFragment extends Fragment {

  private static final String TAG = "ShoppingListFragment";
  private ItemViewModel itemViewModel;
  private ExpandableListView expandableListView;
  private ShoppingListAdapter expandableListAdapter;
  private List<String> expandableListTitle;
  private HashMap<String, List<Item>> expandableListDetail;
  private ShoppingListViewModel listViewModel;
  private LayoutFragmentShoppingListBinding binding;
  private UserViewModel userViewModel;
  private ShoppingListController listController;
  private ShoppingListItemRepository listItemRepository;

  public ShoppingListFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listController = new ShoppingListController(listViewModel);
    listItemRepository = new ShoppingListItemRepository(requireActivity().getApplication());
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListBinding.inflate(inflater, container, false);

    //updateList();
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
  }

  public void addItemAction(View v) {
    if (binding.getShoppingList() == null) {
      Navigation.findNavController(v)
          .navigate(R.id.action_global_navigation_create_shopping_list);
    } else {
      Navigation.findNavController(v)
          .navigate(
              R.id.action_global_navigation_add_item);
    }
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    expandableListView = binding.expandableListView;

    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        AppLogger
            .info(TAG, "showList::onChanged: Current list is  " + shoppingList);

        if (shoppingList == null) {
          Navigation.findNavController(requireView())
              .navigate(R.id.action_global_navigation_create_shopping_list);
          return;
        }

        binding.setShoppingList(shoppingList);
        if (shoppingList.getItemCount() < 1) {
          binding.shoppingListInfo
              .setText(getString(R.string.shopping_list_empty, shoppingList.getName()));
        } else {
          binding.shoppingListInfo.setText(
              getString(R.string.shopping_list_your_items, shoppingList.getName(),
                  shoppingList.getItemCount()));
        }

        //AppLogger.info(TAG, "binding shopping list is " + binding.getShoppingList());
        //showList();
        expandableListDetail = listViewModel
              .getData(binding.getShoppingList());
          expandableListTitle = new ArrayList<String>(expandableListDetail.keySet());
          expandableListAdapter = new ShoppingListAdapter(expandableListTitle,
              expandableListDetail);
        expandableListView.setAdapter(expandableListAdapter);

        expandableListView
            .setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            final Item item = expandableListDetail
                .get(expandableListTitle.get(groupPosition))
                .get(childPosition);
            itemViewModel.setSelectedItem(item);
            Navigation.findNavController(requireView())
                .navigate(R.id.action_navigation_shopping_list_to_navigation_edit_item);
            return false;
          });
        expandableListView.setOnGroupClickListener(new OnGroupClickListener() {
            @Override
            public boolean onGroupClick(final ExpandableListView parent, final View v,
            final int groupPosition, final long id) {
              return false;
            }
        });
      }
    });
    setHasOptionsMenu(true);
    binding.setFragment(this);
    binding.setLifecycleOwner(getActivity());
  }

  private void updateList() {
    listViewModel.getItemsWithShoppingListId(binding.getShoppingList().getId()).observe(
        getViewLifecycleOwner(), new Observer<List<Item>>() {
          @Override
          public void onChanged(final List<Item> items) {
            AppLogger.info(TAG, "Berns->Items have changed " + items.size());

          }
        }
    );
  }

  private void showList() {
    expandableListDetail = listViewModel
        .getData(binding.getShoppingList());
    expandableListTitle = new ArrayList<String>(expandableListDetail.keySet());
    expandableListAdapter = new ShoppingListAdapter(expandableListTitle,
        expandableListDetail);
    expandableListView.setAdapter(expandableListAdapter);

    expandableListView
        .setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
          final Item item = expandableListDetail
              .get(expandableListTitle.get(groupPosition))
              .get(childPosition);
          itemViewModel.setSelectedItem(item);
          Navigation.findNavController(requireView())
              .navigate(R.id.action_navigation_shopping_list_to_navigation_edit_item);
          return false;
        });
    expandableListView.setOnGroupClickListener(new OnGroupClickListener() {
      @Override
      public boolean onGroupClick(final ExpandableListView parent, final View v,
          final int groupPosition, final long id) {
        return false;
      }
    });
  }
  /*
 public void processItem() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final String value = listBinding.addItemInput.getText().toString();
      if (value.isEmpty()) {
        listBinding.addItemInput.setError(getString(R.string.error_item_name_empty));
        Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }
      final Item it = new Item(value);
      final ShoppingList list = listViewModel.getCurrentShoppingList();
      if (!listController.isDuplicateItem(it.getName(), list.getId())) {
        itemViewModel.insert(it);
        Toasty.success(requireContext(), it.getName() + " " + getString(R.string.info_inserted))
            .show();
        DatabaseUpdateService
            .insert(requireActivity().getApplication(),
                list.getName(),
                it.getName());
        Navigation.findNavController(requireView())
            .navigate(ShoppingListFragmentDirections.actionNavigationShoppingListSelf());
        listBinding.addItemInput.setFocusable(true);
      } else {
        Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
      }
    });
    requireActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
  }


  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE) {
     // processItem();
      return true;
    }
    return false;
  }

  @Override
  public void onClick(final View v) {
    if (v.getId() == listBinding.addItemInput.getId()) {
      requireActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
          WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }
  }

 */

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu,
      @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
    super.onCreateOptionsMenu(menu, inflater);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_edit_name:
        editName();
        return true;
      case R.id.menu_shopping_list_share:
        shareList();
        return true;
      default:
        return super.onOptionsItemSelected(item);

    }
  }

  private void shareList() {
    new Handler(Looper.getMainLooper()).post(() -> {
      AppUtils.shareTextToOtherApps(requireContext(),
          binding.getShoppingList().printable(requireContext()));
    });
  }


  private void editName() {
    final Bundle edit_bundle = new Bundle();
    edit_bundle.putString("command", "edit");
    edit_bundle.putString("list", binding.getShoppingList().getName());
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
    Toasty.info(binding.getRoot().getContext(),
        getString(R.string.editing) + " " + binding.getShoppingList().getName())
        .show();
    AppLogger.info(TAG, "Editing " + binding.getShoppingList().getName());
  }
}
