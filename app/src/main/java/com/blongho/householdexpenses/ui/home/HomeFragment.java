package com.blongho.householdexpenses.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.ItemTouchUIUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter;
import com.blongho.householdexpenses.model.Item;
import java.util.List;

public class HomeFragment extends Fragment implements ItemAdapter.OnItemClickListener {

  private HomeViewModel homeViewModel;


  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_home, container, false);

    final RecyclerView recyclerView = (RecyclerView)root.findViewById(R.id.recycler_view);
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
        Toast.makeText(getActivity(), "Deleting item", Toast.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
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
        Toast.makeText(getActivity(), "Setting item to done", Toast.LENGTH_SHORT).show();
        Item item = adapter.getItemAt(viewHolder.getAdapterPosition());
        Log.i("BCL", "onSwiped: " + item.toString());
        item.setBought(true);
        homeViewModel.delete(item);
        adapter.notifyDataSetChanged();
        Log.i("BCL", "onSwiped: " + item.toString());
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
