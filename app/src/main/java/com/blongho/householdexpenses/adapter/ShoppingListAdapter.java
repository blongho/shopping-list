package com.blongho.householdexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.blongho.householdexpenses.BR;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter.CategoryViewHolder;
import com.blongho.householdexpenses.adapter.ShoppingListAdapter.ItemViewHolder;
import com.blongho.householdexpenses.databinding.ItemViewBinding;
import com.blongho.householdexpenses.model.Item;
import com.thoughtbot.expandablerecyclerview.ExpandableRecyclerViewAdapter;
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup;
import com.thoughtbot.expandablerecyclerview.viewholders.ChildViewHolder;
import com.thoughtbot.expandablerecyclerview.viewholders.GroupViewHolder;
import java.util.ArrayList;
import java.util.List;

public class ShoppingListAdapter extends
    ExpandableRecyclerViewAdapter<CategoryViewHolder, ItemViewHolder> {

  public ShoppingListAdapter() {
    super(new ArrayList<>());

  }

  public ShoppingListAdapter(final List<? extends ExpandableGroup> groups) {
    super(groups);
  }

  /**
   * Called from {@link #onCreateViewHolder(ViewGroup, int)} when  the list item created is a group
   *
   * @param parent the {@link ViewGroup} in the list for which a {@link GVH}  is being created
   * @param viewType an int returned by {@link ExpandableRecyclerViewAdapter#getItemViewType(int)}
   * @return A {@link GVH} corresponding to the group list item with the  {@code ViewGroup} parent
   */
  @Override
  public CategoryViewHolder onCreateGroupViewHolder(final ViewGroup parent, final int viewType) {
    View view = LayoutInflater.from(parent.getContext())
        .inflate(R.layout.expandable_list_item_group, parent, false);
    return new CategoryViewHolder(view);
  }

  /**
   * Called from {@link #onCreateViewHolder(ViewGroup, int)} when the list item created is a child
   *
   * @param parent the {@link ViewGroup} in the list for which a {@link CVH}  is being created
   * @param viewType an int returned by {@link ExpandableRecyclerViewAdapter#getItemViewType(int)}
   * @return A {@link CVH} corresponding to child list item with the  {@code ViewGroup} parent
   */
  @Override
  public ItemViewHolder onCreateChildViewHolder(final ViewGroup parent, final int viewType) {
    ItemViewBinding binding = ItemViewBinding
        .inflate(LayoutInflater.from(parent.getContext()), parent, false);
    return new ItemViewHolder(binding);
  }

  /**
   * Called from onBindViewHolder(RecyclerView.ViewHolder, int) when the list item bound to is a
   * child.
   * <p>
   * Bind data to the {@link CVH} here.
   *
   * @param holder The {@code CVH} to bind data to
   * @param flatPosition the flat position (raw index) in the list at which to bind the child
   * @param group The {@link ExpandableGroup} that the the child list item belongs to
   * @param childIndex the index of this child within it's {@link ExpandableGroup}
   */
  @Override
  public void onBindChildViewHolder(final ItemViewHolder holder, final int flatPosition,
      final ExpandableGroup group,
      final int childIndex) {
    final Item item = (Item) group.getItems().get(childIndex);
    holder.onBind(item);
  }

  /**
   * Called from onBindViewHolder(RecyclerView.ViewHolder, int) when the list item bound to is a
   * group
   * <p>
   * Bind data to the {@link GVH} here.
   *
   * @param holder The {@code GVH} to bind data to
   * @param flatPosition the flat position (raw index) in the list at which to bind the group
   * @param group The {@link ExpandableGroup} to be used to bind data to this {@link GVH}
   */
  @Override
  public void onBindGroupViewHolder(final CategoryViewHolder holder, final int flatPosition,
      final ExpandableGroup group) {
    holder.setGenreTitle(group);
  }

  public static class ItemViewHolder extends ChildViewHolder {

    private final ItemViewBinding itemViewBinding;

    ItemViewHolder(final ItemViewBinding binding) {
      super(binding.getRoot());
      itemViewBinding = binding;
    }

    public void onBind(Object item) {
      itemViewBinding.setVariable(BR.item, item);
      itemViewBinding.executePendingBindings();
    }
  }

  public static class Category extends ExpandableGroup<Item> {

    public Category(final String title, final List<Item> items) {
      super(title, items);
    }
  }

  public static class CategoryViewHolder extends GroupViewHolder {

    TextView title;
    TextView cost;

    public CategoryViewHolder(final View itemView) {
      super(itemView);
      title = (TextView) itemView.findViewById(R.id.tv_item_category_name);
      cost = (TextView) itemView.findViewById(R.id.tv_item_category_total);
    }

    public void setGenreTitle(ExpandableGroup group) {
      title.setText(group.getTitle());
    }
  }


}
