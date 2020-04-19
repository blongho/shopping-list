package com.blongho.householdexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.AppUtils;
import com.google.android.material.textview.MaterialTextView;
import java.util.HashMap;
import java.util.List;

public class ShoppingListAdapter extends BaseExpandableListAdapter {

  private List<String> expandableListTitle;
  private HashMap<String, List<Item>> titleItemMap;

  public ShoppingListAdapter(List<String> expandableListTitle,
      HashMap<String, List<Item>> titleItemMap) {
    this.expandableListTitle = expandableListTitle;
    this.titleItemMap = titleItemMap;
  }

  public void submitMap(HashMap<String, List<Item>> titleItemMap) {
    this.titleItemMap = titleItemMap;
    notifyDataSetChanged();
  }

  @Override
  public Object getChild(int groupPosition, int childPosition) {
    return this.titleItemMap.get(this.expandableListTitle.get(groupPosition))
        .get(childPosition);
  }

  @Override
  public long getChildId(int groupPosition, int childPosition) {
    return childPosition;
  }

  @Override
  public View getChildView(int groupPosition, final int childPosition,
      boolean isLastChild, View convertView, ViewGroup parent) {
    if (convertView == null) {
      convertView = LayoutInflater.from(parent.getContext())
          .inflate(R.layout.layout_expandable_list_item, parent, false);
    }
    final Item item = (Item) getChild(groupPosition, childPosition);
    ((MaterialTextView) convertView.findViewById(R.id.expandable_item_name))
        .setText(item.getName());
    ((MaterialTextView) convertView.findViewById(R.id.expandable_item_cost))
        .setText(AppUtils.formattedDouble(item.getCost()));

    return convertView;
  }

  @Override
  public int getChildrenCount(int groupPosition) {
    return this.titleItemMap.get(this.expandableListTitle.get(groupPosition))
        .size();
  }

  @Override
  public Object getGroup(int groupPosition) {
    return this.expandableListTitle.get(groupPosition);
  }

  @Override
  public int getGroupCount() {
    return this.expandableListTitle.size();
  }

  @Override
  public long getGroupId(int listPosition) {
    return listPosition;
  }

  @Override
  public View getGroupView(int groupPosition, boolean isExpanded,
      View convertView, ViewGroup parent) {
    if (convertView == null) {
      convertView = LayoutInflater.from(parent.getContext())
          .inflate(R.layout.layout_expandable_list_group_header, null);
    }
    final String listTitle = (String) getGroup(groupPosition);
    ((MaterialTextView) convertView.findViewById(R.id.listTitle)).setText(listTitle);

    return convertView;
  }

  @Override
  public boolean hasStableIds() {
    return false;
  }

  @Override
  public boolean isChildSelectable(int groupPosition, int childPosition) {
    return true;
  }

}
