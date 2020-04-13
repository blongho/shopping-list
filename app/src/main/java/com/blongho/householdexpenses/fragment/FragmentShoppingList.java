package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FragmentShoppingList extends Fragment {

  private ItemViewModel viewModel;
  ExpandableListView expandableListView;
  ExpandableListAdapter expandableListAdapter;
  List<String> expandableListTitle;
  HashMap<String, List<String>> expandableListDetail;
  private ShoppingListViewModel listViewModel;

  public FragmentShoppingList() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (getArguments() != null) {

    }
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    viewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    // Inflate the layout for this fragment
    View root = inflater.inflate(R.layout.fragment_shopping_list, container, false);
    expandableListView = (ExpandableListView) root.findViewById(R.id.expandableListView);
    expandableListDetail = viewModel.getData();
    expandableListTitle = new ArrayList<String>(expandableListDetail.keySet());
    expandableListAdapter = new ShoppingListAdapter(expandableListTitle, expandableListDetail);
    expandableListView.setAdapter(expandableListAdapter);
    ((TextView)root.findViewById(R.id.shopping_list_name)).setText("SHOPPING LIST");
    ((TextView)root.findViewById(R.id.shopping_list_cost)).setText("2000");
    expandableListView.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {

      @Override
      public void onGroupExpand(int groupPosition) {
        /*Toast.makeText(requireContext(),
            expandableListTitle.get(groupPosition) + " List Expanded.",
            Toast.LENGTH_SHORT).show();*/
      }
    });

    expandableListView.setOnGroupCollapseListener(new ExpandableListView.OnGroupCollapseListener() {

      @Override
      public void onGroupCollapse(int groupPosition) {
        /*Toast.makeText(requireContext(),
            expandableListTitle.get(groupPosition) + " List Collapsed.",
            Toast.LENGTH_SHORT).show();*/

      }
    });

    expandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
      @Override
      public boolean onChildClick(ExpandableListView parent, View v,
          int groupPosition, int childPosition, long id) {
        final Item item = viewModel.getItemByName(expandableListDetail.get(
            expandableListTitle.get(groupPosition)).get(
            childPosition));
        viewModel.setSelectedItem(item);
        Navigation.findNavController(requireView()).navigate(FragmentShoppingListDirections.actionNavigationShoppingListToNavigationEditItem());
        /*Toast.makeText(
            requireContext(),
            expandableListTitle.get(groupPosition)
                + " -> "
                + expandableListDetail.get(
                expandableListTitle.get(groupPosition)).get(
                childPosition), Toast.LENGTH_SHORT
        ).show();*/
        return false;
      }
    });
    return root;
  }
}
