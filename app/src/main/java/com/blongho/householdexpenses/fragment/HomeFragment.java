package com.blongho.householdexpenses.fragment;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.SwipeItemHelper;
import com.blongho.householdexpenses.util.SwipeItemHelper.Direction;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.google.android.material.snackbar.Snackbar;

public class HomeFragment extends Fragment implements ItemAdapter.OnItemClickListener {

  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private ItemAdapter itemAdapter;

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    Activity activity = getActivity();
  }

  /**
   * Report that this fragment would like to participate in populating the options menu by receiving
   * a call to {@link #onCreateOptionsMenu} and related methods.
   *
   * @param hasMenu If true, the fragment has menu items to contribute.
   */
  @Override
  public void setHasOptionsMenu(final boolean hasMenu) {
    super.setHasOptionsMenu(hasMenu);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_home, container, false);

    recyclerView = (RecyclerView) root.findViewById(R.id.recycler_view);
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    recyclerView.setHasFixedSize(true);
    itemAdapter = new ItemAdapter();
    itemAdapter.setListener(this);
    recyclerView.setAdapter(itemAdapter);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    itemViewModel.getLiveData().observe(getViewLifecycleOwner(),
        items -> itemAdapter.submitList(items));

    enableLeftSwap();
    enableSwipeRight();
    return root;
  }

  @Override
  public void onItemClick(final Item item) {
    // FIXME: 3/29/2020  Perform logic here when item is clicked
    Toast.makeText(getActivity(), item.toString(), Toast.LENGTH_SHORT).show();
  }

  private void enableLeftSwap() {
    final SwipeItemHelper swipeItemHelper = new SwipeItemHelper(
        requireActivity().getApplicationContext(), Direction.LEFT) {
      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        final int position = viewHolder.getAdapterPosition();
        final Item item = itemAdapter.getItemAt(position);
        itemViewModel.delete(item);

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
    final SwipeItemHelper swipeItemHelper = new SwipeItemHelper(
        requireActivity().getApplicationContext(), Direction.RIGHT) {
      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        final int position = viewHolder.getAdapterPosition();
        final Item item = itemAdapter.getItemAt(position);
        itemViewModel.delete(item);

        Snackbar snackbar = Snackbar
            .make(requireView(), item.getName() + " added to shopping list", Snackbar.LENGTH_LONG);
        snackbar.setAction("UNDO", v -> itemViewModel.insert(item));
        snackbar.setActionTextColor(Color.WHITE);
        snackbar.setBackgroundTint(getResources().getColor(R.color.colorGood));
        snackbar.show();
      }
    };

    ItemTouchHelper touchHelper = new ItemTouchHelper(swipeItemHelper);
    touchHelper.attachToRecyclerView(recyclerView);
  }
}
