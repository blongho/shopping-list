package com.blongho.householdexpenses.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter;
import com.blongho.householdexpenses.model.Item;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;

public class HomeFragment extends Fragment implements ItemAdapter.OnItemClickListener {

  private HomeViewModel homeViewModel;
  private ImageView itemDelete, itemPurchased;

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_home, container, false);

    final RecyclerView recyclerView = (RecyclerView) root.findViewById(R.id.recycler_view);
    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    recyclerView.setHasFixedSize(true);
    final ItemAdapter adapter = new ItemAdapter();
    adapter.setListener(this);
    recyclerView.setAdapter(adapter);
    homeViewModel = ViewModelProviders.of(this).get(HomeViewModel.class);
    homeViewModel.getLiveData().observe(getViewLifecycleOwner(), new Observer<List<Item>>() {
      @Override
      public void onChanged(final List<Item> items) {
        adapter.submitList(items);
      }
    });
    new ItemTouchHelper(new SimpleCallback(0, ItemTouchHelper.LEFT) {
      @Override
      public boolean onMove(@NonNull final RecyclerView recyclerView,
          @NonNull final ViewHolder viewHolder,
          @NonNull final ViewHolder target) {
        return false;
      }

      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        itemDelete = viewHolder.itemView.findViewById(R.id.item_delete);
        itemDelete.setVisibility(View.VISIBLE);

        final Item item = adapter.getItemAt(viewHolder.getAdapterPosition());
        homeViewModel.delete(item);
        Snackbar.make(getView(), item.getName() + " Deleted!", Snackbar.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
        if (itemDelete.getVisibility() == View.VISIBLE) {
          itemDelete.setVisibility(View.INVISIBLE);
        }
      }
    }).attachToRecyclerView(recyclerView);

    new ItemTouchHelper(new SimpleCallback(0, ItemTouchHelper.RIGHT) {
      @Override
      public boolean onMove(@NonNull final RecyclerView recyclerView,
          @NonNull final ViewHolder viewHolder,
          @NonNull final ViewHolder target) {
        return false;
      }

      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        Item item = adapter.getItemAt(viewHolder.getAdapterPosition());
        Log.i("BCL", "onSwiped: " + item.toString());
        item.setBought(true);
        homeViewModel.delete(item);
        Snackbar.make(getView(), item.getName() + " bought!", Snackbar.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
      }
    }).attachToRecyclerView(recyclerView);
    return root;
  }

  @Override
  public void onItemClick(final Item item) {
    // FIXME: 3/29/2020  Perform logic here when item is clicked
    Toast.makeText(getActivity(), item.toString(), Toast.LENGTH_SHORT).show();
  }
}
