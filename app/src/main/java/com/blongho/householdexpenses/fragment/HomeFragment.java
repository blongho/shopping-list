package com.blongho.householdexpenses.fragment;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;

import com.annimon.stream.Stream;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.SwipeItemHelper;
import com.blongho.householdexpenses.util.SwipeItemHelper.Direction;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class HomeFragment extends Fragment implements ItemAdapter.OnItemClickListener {

    private ItemViewModel itemViewModel;
    private RecyclerView recyclerView;
    private ItemAdapter itemAdapter;

    private static final String TAG = "HomeFragment";

    @Override
    public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Activity activity = getActivity();
    }

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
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
        itemViewModel.getLiveData().observe(getViewLifecycleOwner(),
                items -> itemAdapter.submitList(items));

        enableLeftSwap();

        itemViewModel.getItemsFromCategory("food").observe(getViewLifecycleOwner(),
            new Observer<List<Item>>() {
                @Override
                public void onChanged(final List<Item> items) {
                    Stream.of(items).forEach(item -> Log.i(TAG, "BCLfood: " + item.getName()));
                }
            });

      return root;
    }

    @Override
    public void onItemClick(final Item item) {
        // FIXME: 3/29/2020  Perform logic here when item is clicked
        itemViewModel.select(item);
        Navigation.findNavController(requireView()).navigate(HomeFragmentDirections.actionNavigationHomeToNavigationEditItem());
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
