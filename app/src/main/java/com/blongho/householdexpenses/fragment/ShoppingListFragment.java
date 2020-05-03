package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListAdapter;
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
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ShoppingListFragment extends Fragment {

  private ItemViewModel itemViewModel;
  private ExpandableListView expandableListView;
  private ExpandableListAdapter expandableListAdapter;
  private List<String> expandableListTitle;
  private HashMap<String, List<Item>> expandableListDetail;
  private ShoppingListViewModel listViewModel;
  private LayoutFragmentShoppingListBinding binding;
  private UserViewModel userViewModel;
  private static final String TAG = "ShoppingListFragment";
  private ShoppingListController listController;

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
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListBinding.inflate(inflater, container, false);
    expandableListView = binding.expandableListView;
    setHasOptionsMenu(true);

    // listBinding.setShoppingList(listViewModel.getCurrentShoppingList());
    //expandableListDetail = itemViewModel.getData();
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        AppLogger.info(TAG, "Current list is " + shoppingList);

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
        Navigation.findNavController(requireView())
            .getCurrentDestination().setLabel(shoppingList.getName());

        AppLogger.info(TAG, "onCreateView: shopping list " + binding.getShoppingList());
      }

    });
    if (listViewModel.getCurrentList() != null) {
      expandableListDetail = listViewModel
          .getData();
      expandableListTitle = new ArrayList<String>(expandableListDetail.keySet());
      expandableListAdapter = new ShoppingListAdapter(expandableListTitle,
          expandableListDetail);
      expandableListView.setAdapter(expandableListAdapter);
      expandableListView.setOnGroupExpandListener(groupPosition -> {
      /*Toast.makeText(requireContext(),
          expandableListTitle.get(groupPosition) + " List Expanded.",
          Toast.LENGTH_SHORT).show();*/
      });

      expandableListView.setOnGroupCollapseListener(groupPosition -> {
      /*Toast.makeText(requireContext(),
          expandableListTitle.get(groupPosition) + " List Collapsed.",
          Toast.LENGTH_SHORT).show();*/

      });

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
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);

    binding.setFragment(this);
    binding.setLifecycleOwner(getActivity());
    /*
    listBinding.addItemInput.setOnEditorActionListener(this);
    listBinding.addItemInput.setOnClickListener(this);
    */

  }

  public void addItemAction(View v) {
    if (binding.getShoppingList() == null) {
      Navigation.findNavController(v)
          .navigate(ShoppingListFragmentDirections.actionGlobalNavigationCreateShoppingList());
    } else {
      Navigation.findNavController(v)
          .navigate(
              ShoppingListFragmentDirections.actionNavigationShoppingListToNavigationAddItem());
    }
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);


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
    menu.removeItem(R.id.menu_shopping_list_delete);
    menu.removeItem(R.id.menu_shopping_list_detail);
    super.onCreateOptionsMenu(menu, inflater);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    if (item.getItemId() == R.id.menu_shopping_list_edit_name) {
      final Bundle edit_bundle = new Bundle();
      edit_bundle.putString("command", "edit");
      edit_bundle.putString("list", binding.getShoppingList().getName());
      Navigation.findNavController(binding.getRoot())
          .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
      Toasty.info(binding.getRoot().getContext(),
          getString(R.string.editing) + " " + binding.getShoppingList().getName())
          .show();
      AppLogger.info(TAG, "Editing " + binding.getShoppingList().getName());
      Toasty.info(requireContext(), TAG + " edit name").show();
      return true;
    }
    return super.onOptionsItemSelected(item);
  }
}
