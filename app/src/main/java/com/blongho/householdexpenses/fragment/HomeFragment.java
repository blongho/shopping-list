package com.blongho.householdexpenses.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.AdapterItem;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.SwipeItemHelper;
import com.blongho.householdexpenses.util.SwipeItemHelper.Direction;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment implements AdapterItem.OnItemClickListener {

  private static final String TAG = "FragmentHome";
  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItem adapterItem;
  private ShoppingListViewModel listViewModel;

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);


  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_home, container, false);

    recyclerView = (RecyclerView) root.findViewById(R.id.recycler_view);
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    recyclerView.setHasFixedSize(true);
    adapterItem = new AdapterItem();
    adapterItem.setListener(this);
    recyclerView.setAdapter(adapterItem);
    listViewModel.setCurrentList(listViewModel.getCurrentShoppingList());
    itemViewModel.getLiveData().observe(getViewLifecycleOwner(),
        items -> {
          adapterItem.submitList(items);
          adapterItem.notifyDataSetChanged();
        });

    enableLeftSwap();
    enableSwipeRight();
    ((FloatingActionButton) root.findViewById(R.id.fab_home)).setOnClickListener((View v) -> {
      if (listViewModel.count() == 0) {
        Navigation.findNavController(v).navigate(HomeFragmentDirections.actionNavigationHomeToCreateShoppingListFragment());
      } else {
        Navigation.findNavController(v)
            .navigate(HomeFragmentDirections.actionNavigationHomeToNavigationAddItem());
      }
    });
    return root;
  }

  @Override
  public void onItemClick(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_navigation_home_to_navigation_edit_item);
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
    /*final SwipeItemHelper swipeItemHelper = new SwipeItemHelper(
        requireActivity().getApplicationContext()) {
      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        final int position = viewHolder.getAdapterPosition();
        final Item item = adapterItem.getItemAt(position);
        //itemViewModel.delete(item);
  *//*
        Snackbar snackbar = Snackbar
            .make(requireView(), item.getName() + " added to shopping list", Snackbar.LENGTH_LONG);
        snackbar.setAction("UNDO", v -> itemViewModel.insert(item));
        snackbar.setActionTextColor(Color.WHITE);
        snackbar.setBackgroundTint(getResources().getColor(R.color.colorGood));
        snackbar.show();

   *//*
      }

      @Override
      public boolean onMove(@NonNull final RecyclerView recyclerView,
          @NonNull final ViewHolder viewHolder, @NonNull final ViewHolder target) {
        int from = viewHolder.getAdapterPosition();
        int to = target.getAdapterPosition();
        Collections.swap(adapterItem.getCurrentList(), from, to);
        adapterItem.notifyItemMoved(from, to);
        return super.onMove(recyclerView, viewHolder, target);
      }
    };

    ItemTouchHelper touchHelper = new ItemTouchHelper(swipeItemHelper);
    touchHelper.attachToRecyclerView(recyclerView);
  }*/

    ItemTouchHelper touchHelper = new ItemTouchHelper(new SimpleCallback(ItemTouchHelper.UP, ItemTouchHelper.DOWN) {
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
