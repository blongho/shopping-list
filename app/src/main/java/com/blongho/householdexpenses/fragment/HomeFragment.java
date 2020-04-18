package com.blongho.householdexpenses.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.AdapterItem;
import com.blongho.householdexpenses.databinding.FragmentHomeBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.SwipeItemHelper;
import com.blongho.householdexpenses.util.SwipeItemHelper.Direction;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import es.dmoral.toasty.Toasty;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment implements AdapterItem.OnItemClickListener {

  private static final String TAG = "FragmentHome";
  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItem adapterItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private FragmentHomeBinding homeBinding;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    homeBinding = FragmentHomeBinding.inflate(inflater, container, false);
    recyclerView = (RecyclerView) homeBinding.navigationHome.recyclerView;
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    recyclerView.setHasFixedSize(true);
    adapterItem = new AdapterItem();
    adapterItem.setListener(this);
    recyclerView.setAdapter(adapterItem);

    itemViewModel.getAllItems().observe(getViewLifecycleOwner(),
        items -> {
          adapterItem.submitList(items);
          if (!items.isEmpty()) {
            Log.i(TAG, "onCreateView: " + AppUtils.formattedDouble(items.get(0).getCost()));
          }
          adapterItem.notifyDataSetChanged();
        });

    enableLeftSwap();
    ((FloatingActionButton) homeBinding.fabHome).setOnClickListener((View v) -> {
      if (homeBinding.getShoppintList() == null) {
        Navigation.findNavController(v)
            .navigate(R.id.action_navigation_home_to_createShoppingListFragment);
      } else {
        Navigation.findNavController(v)
            .navigate(R.id.action_navigation_home_to_navigation_add_item);
      }
    });
    homeBinding.setLifecycleOwner(requireActivity());
    return homeBinding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Log.e(TAG, "onChanged: Current user is null");
        Toasty.info(requireContext(), "Exiting because of authentication").show();
        getActivity().finish();
      }
      homeBinding.setUser(user);
    });
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> homeBinding.setShoppintList(shoppingList));
  }


  @Override
  public void onItemClick(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(HomeFragmentDirections.actionNavigationHomeToNavigationEditItem());
  }

  private void enableLeftSwap() {
    final SwipeItemHelper swipeItemHelper = new SwipeItemHelper(
        requireActivity().getApplicationContext(), Direction.LEFT) {
      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        final int position = viewHolder.getAdapterPosition();
        final Item item = adapterItem.getItemAt(position);
        itemViewModel.delete(item);
        adapterItem.notifyItemRemoved(position);

        Snackbar snackbar = Snackbar
            .make(requireView(), item.getName() + " deleted", Snackbar.LENGTH_LONG);
        snackbar.setAction("UNDO", v -> itemViewModel.insert(item));
        snackbar.setActionTextColor(Color.YELLOW);
        snackbar.setBackgroundTint(getResources().getColor(R.color.colorError));
        snackbar.show();
      }
    };
    ItemTouchHelper touchHelper = new ItemTouchHelper(swipeItemHelper);
    touchHelper.attachToRecyclerView(recyclerView);
  }

  private void enableSwipeRight() {

    ItemTouchHelper touchHelper = new ItemTouchHelper(
        new SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
          @Override
          public boolean onMove(@NonNull final RecyclerView recyclerView,
              @NonNull final ViewHolder viewHolder,
              @NonNull final ViewHolder target) {
            int from = viewHolder.getAdapterPosition();
            int to = target.getAdapterPosition();
            final List<Item> items = adapterItem.getCurrentList();
            Collections.swap(items, from, to);
            adapterItem.notifyItemMoved(from, to);
            return false;
          }

          @Override
          public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {

          }
        });

    touchHelper.attachToRecyclerView(recyclerView);
  }

}
