package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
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
  private LayoutFragmentShoppingListBinding listBinding;
  private UserViewModel userViewModel;
  private static final String TAG = "ShoppingListFragment";

  public ShoppingListFragment() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    listBinding = LayoutFragmentShoppingListBinding.inflate(inflater, container, false);
    expandableListView = listBinding.expandableListView;
    listBinding.setShoppingList(listViewModel.getCurrentShoppingList());
    //expandableListDetail = itemViewModel.getData();
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        listBinding.setShoppingList(shoppingList);
      }
    });
    if (listBinding.getShoppingList() == null) {
      Navigation.findNavController(requireView())
          .navigate(R.id.action_global_navigation_create_shopping_list);
    }

    if (listBinding.getShoppingList() != null) {
      Log.i(TAG, "onCreateView: shopping list " + listBinding.getShoppingList());
      expandableListDetail = listViewModel
          .getData(listViewModel.getCurrentShoppingList().getName());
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

      expandableListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
        final Item item = expandableListDetail
            .get(expandableListTitle.get(groupPosition))
            .get(childPosition);
        itemViewModel.setSelectedItem(item);
        Navigation.findNavController(requireView())
            .navigate(R.id.action_navigation_shopping_list_to_navigation_edit_item);
        return false;
      });
    }

    return listBinding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    listBinding.fab.setOnClickListener((View v) -> {
      if (listBinding.getShoppingList() == null) {
        Navigation.findNavController(v)
            .navigate(ShoppingListFragmentDirections.actionGlobalNavigationCreateShoppingList());
      } else {
        Navigation.findNavController(v)
            .navigate(
                ShoppingListFragmentDirections.actionNavigationShoppingListToNavigationAddItem());
      }
    });

  }
}
