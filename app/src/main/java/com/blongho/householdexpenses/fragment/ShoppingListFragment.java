package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter.Category;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter.CategoryViewHolder;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList.ShoppingListCategory;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup;
import com.thoughtbot.expandablerecyclerview.models.ExpandableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


/**
 * A simple {@link Fragment} subclass. Use the {@link ShoppingListFragment#newInstance} factory
 * method to create an instance of this fragment.
 */
public class ShoppingListFragment extends Fragment {

  // TODO: Rename parameter arguments, choose names that match
  // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
  private static final String ARG_PARAM1 = "param1";
  private static final String ARG_PARAM2 = "param2";
  ShoppingListAdapter listAdapter;
  ExpandableListView expListView;
  private ItemViewModel itemViewModel;
  // TODO: Rename and change types of parameters
  private String mParam1;
  private String mParam2;

  public ShoppingListFragment() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param param1 Parameter 1.
   * @param param2 Parameter 2.
   * @return A new instance of fragment ShoppingListFragment.
   */
  // TODO: Rename and change types and number of parameters
  public static ShoppingListFragment newInstance(String param1, String param2) {
    ShoppingListFragment fragment = new ShoppingListFragment();
    Bundle args = new Bundle();
    args.putString(ARG_PARAM1, param1);
    args.putString(ARG_PARAM2, param2);
    fragment.setArguments(args);
    return fragment;
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (getArguments() != null) {
      mParam1 = getArguments().getString(ARG_PARAM1);
      mParam2 = getArguments().getString(ARG_PARAM2);
    }
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    View root = inflater.inflate(R.layout.fragment_shopping_list, container, false);
    itemViewModel = new ViewModelProvider(this).get(ItemViewModel.class);
    RecyclerView recyclerView = (RecyclerView) root.findViewById(R.id.tv_expandable_list);
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
    CategoryViewHolder categoryViewHolder = new CategoryViewHolder(root.getRootView());
    itemViewModel.getLiveData().observe(getViewLifecycleOwner(), new Observer<List<Item>>() {
      @Override
      public void onChanged(final List<Item> items){
        Category category = new Category("food", itemViewModel.getItemsFromCategory("food").getValue());
        Category pets = new Category("pets", itemViewModel.getItemsFromCategory("pets").getValue());
        List<Category> categories = new ArrayList<>();
        categories.add(category);
        categories.add(pets);
        ShoppingListAdapter adapter = new ShoppingListAdapter(categories);
        recyclerView.setAdapter(adapter);
      }
    });
    return root;
  }
}
