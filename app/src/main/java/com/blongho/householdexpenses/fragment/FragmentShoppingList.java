package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import java.util.List;

public class FragmentShoppingList extends Fragment {
private  ItemViewModel viewModel;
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
    List<Item> food = viewModel.getItemsFromCategory("food");
    // Inflate the layout for this fragment
    View root = inflater.inflate(R.layout.fragment_shopping_list, container, false);
    ((TextView)root.findViewById(R.id.dummyItems)).setText(food.get(0).toString());
    return root;
  }
}
