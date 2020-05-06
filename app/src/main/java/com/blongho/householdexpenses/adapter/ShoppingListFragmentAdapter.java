package com.blongho.householdexpenses.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ShoppingListFragmentAdapter extends FragmentStateAdapter {

  private static final int TABS = 3; // 1)Shopping list, 2)StoreMode 3) Bought/completed items
  private final int tabs;

  /*
   * @param fragment if the {@link ViewPager2} lives directly in a {@link Fragment} subclass.
   * @see FragmentStateAdapter#FragmentStateAdapter(FragmentActivity)
   * @see FragmentStateAdapter#FragmentStateAdapter(FragmentManager, Lifecycle)
   */
  public ShoppingListFragmentAdapter(@NonNull final Fragment fragment, final int tabs) {
    super(fragment);
    this.tabs = tabs;
  }

  /*
   * Provide a new Fragment associated with the specified position.
   * <p>
   * The adapter will be responsible for the Fragment lifecycle:
   * <ul>
   *     <li>The Fragment will be used to display an item.</li>
   *     <li>The Fragment will be destroyed when it gets too far from the viewport, and its state
   *     will be saved. When the item is close to the viewport again, a new Fragment will be
   *     requested, and a previously saved state will be used to initialize it.
   * </ul>
   *
   * @see ViewPager2#setOffscreenPageLimit
   */
  @NonNull
  @Override
  public Fragment createFragment(final int position) {
    return null;
  }

  /*
   * Returns the total number of items in the data set held by the adapter.
   *
   * @return The total number of items in this adapter.
   */
  @Override
  public int getItemCount() {
    return tabs;
  }
}
