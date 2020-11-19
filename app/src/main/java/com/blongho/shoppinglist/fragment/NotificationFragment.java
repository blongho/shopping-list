package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.blongho.shoppinglist.adapter.NotificationRecyclerViewAdapter;
import com.blongho.shoppinglist.databinding.FragmentNotificationListBinding;
import com.blongho.shoppinglist.model.AppNotification;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * A fragment representing a list of Items.
 */
public class NotificationFragment extends Fragment {

    // TODO: Customize parameter argument names
    private static final String ARG_COLUMN_COUNT = "column-count";
    // TODO: Customize parameters
    private int mColumnCount = 1;
    private FragmentNotificationListBinding binding;
    private final BottomSheetBehavior.BottomSheetCallback BOTTOM_SHEET_CALLBACK = new BottomSheetBehavior.BottomSheetCallback() {
        @Override
        public void onStateChanged(@NonNull final View bottomSheet, final int newState) {
            switch (newState) {
                case BottomSheetBehavior.STATE_DRAGGING:
                case BottomSheetBehavior.STATE_HALF_EXPANDED:
                case BottomSheetBehavior.STATE_EXPANDED:
                    binding.notificationBody.setVisibility(View.GONE);
                    // binding.itemGoButton.setVisibility(View.VISIBLE);
                    break;
                case BottomSheetBehavior.STATE_SETTLING:
                case BottomSheetBehavior.STATE_COLLAPSED:
                    // binding.itemGoButton.setVisibility(View.GONE);
                    // binding.itemAddButton.setVisibility(View.VISIBLE);
                    break;
                case BottomSheetBehavior.STATE_HIDDEN:
                    // Do nothing
                    break;
            }
        }

        /**
         * Called when the bottom sheet is being dragged.
         *
         * @param bottomSheet The bottom sheet view.
         * @param slideOffset The new offset of this bottom sheet within [-1,1] range. Offset increases
         *                    as this bottom sheet is moving upward. From 0 to 1 the sheet is between collapsed and
         */
        @Override
        public void onSlide(@NonNull View bottomSheet, float slideOffset) {

        }
    };
        /**
     * Mandatory empty constructor for the fragment manager to instantiate the
     * fragment (e.g. upon screen orientation changes).
     */
    public NotificationFragment() {
    }

    // TODO: Customize parameter initialization
    @SuppressWarnings("unused")
    public static NotificationFragment newInstance(int columnCount) {
        NotificationFragment fragment = new NotificationFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_COLUMN_COUNT, columnCount);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mColumnCount = getArguments().getInt(ARG_COLUMN_COUNT);
        }
    }

    @Override
    public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding =FragmentNotificationListBinding.inflate(inflater, container, false);
        RecyclerView view = binding.recyclerView;
        // Set the adapter
        if (view instanceof RecyclerView) {
            Context context = view.getContext();
            if (mColumnCount <= 1) {
                view.setLayoutManager(new LinearLayoutManager(context));
            } else {
                view.setLayoutManager(new GridLayoutManager(context, mColumnCount));
            }
            ArrayList<AppNotification> appNotifications = new ArrayList<AppNotification>();
            appNotifications.add(new AppNotification("best", "Best is all we know", false));
            appNotifications.add(new AppNotification("another", "Yet another topic here"));
            view.setAdapter(new NotificationRecyclerViewAdapter(appNotifications));
        }
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final BottomSheetBehavior<NestedScrollView> bottomSheetBehavior =
                BottomSheetBehavior.from(binding.bottomSheet);
        bottomSheetBehavior.addBottomSheetCallback(BOTTOM_SHEET_CALLBACK);
    }
}