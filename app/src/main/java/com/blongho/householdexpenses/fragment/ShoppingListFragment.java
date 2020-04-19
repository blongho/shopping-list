package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnFocusChangeListener;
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
import com.blongho.householdexpenses.service.ShoppingListItemJointTable;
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
  private LayoutFragmentShoppingListBinding listBinding;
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

      expandableListView.setOnGroupClickListener(new OnGroupClickListener() {
        @Override
        public boolean onGroupClick(final ExpandableListView parent, final View v,
            final int groupPosition, final long id) {
          return false;
        }
      });
    }
    return listBinding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    if (listBinding.getShoppingList() == null) {
      Navigation.findNavController(requireView())
          .navigate(R.id.action_global_navigation_create_shopping_list);
    }
    listBinding.setFragment(this);
    listBinding.setLifecycleOwner(getActivity());

    listBinding.addItemInput.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        hideNavBar();
      }

      @Override
      public void afterTextChanged(final Editable s) {

      }
    });
  }

  public void addItemAction(View v) {
    if (listBinding.getShoppingList() == null) {
      Navigation.findNavController(v)
          .navigate(ShoppingListFragmentDirections.actionGlobalNavigationCreateShoppingList());
    } else {
      Navigation.findNavController(v)
          .navigate(
              ShoppingListFragmentDirections.actionNavigationShoppingListToNavigationAddItem());
    }
  }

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
        ShoppingListItemJointTable
            .insert(requireActivity().getApplication(),
                list.getName(),
                it.getName());
        Navigation.findNavController(requireView())
            .navigate(ShoppingListFragmentDirections.actionNavigationShoppingListSelf());
      }
    });
  }

  public void hideNavBar() {
    View decorView = requireActivity().getWindow().getDecorView();
// Hide both the navigation bar and the status bar.
// SYSTEM_UI_FLAG_FULLSCREEN is only available on Android 4.1 and higher, but as
// a general rule, you should design your app to hide the status bar whenever you
// hide the navigation bar.
    int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        | View.SYSTEM_UI_FLAG_FULLSCREEN;
    decorView.setSystemUiVisibility(uiOptions);
  }
}
