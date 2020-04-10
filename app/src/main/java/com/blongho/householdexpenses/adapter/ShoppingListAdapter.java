package com.blongho.householdexpenses.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.TextView;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item;
import java.util.HashMap;
import java.util.List;

public class ShoppingListAdapter extends BaseExpandableListAdapter {

  private OnChildSelected onChildSelected;
  private List<String> expandableListTitle;
  private HashMap<String, List<String>> expandableListDetail;

  public ShoppingListAdapter(List<String> expandableListTitle,
      HashMap<String, List<String>> expandableListDetail) {
    this.expandableListTitle = expandableListTitle;
    this.expandableListDetail = expandableListDetail;
  }

  @Override
  public Object getChild(int groupPosition, int childPosition) {
    return this.expandableListDetail.get(this.expandableListTitle.get(groupPosition))
        .get(childPosition);
  }

  @Override
  public long getChildId(int groupPosition, int childPosition) {
    return childPosition;
  }

  @Override
  public View getChildView(int groupPosition, final int childPosition,
      boolean isLastChild, View convertView, ViewGroup parent) {
    final String expandedListText = (String) getChild(groupPosition, childPosition);
    if (convertView == null) {
      LayoutInflater layoutInflater = (LayoutInflater) parent.getContext()
          .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
      convertView = layoutInflater.inflate(R.layout.list_item, parent, false);
    }
    TextView expandedListTextView = (TextView) convertView
        .findViewById(R.id.expandedListItem);
    expandedListTextView.setText(expandedListText);
    ((TextView)convertView.findViewById(R.id.expandedListItemIndex)).setText((childPosition + 1)+ "");
    return convertView;
  }

  @Override
  public int getChildrenCount(int groupPosition) {
    return this.expandableListDetail.get(this.expandableListTitle.get(groupPosition))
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
    String listTitle = (String) getGroup(groupPosition);
    if (convertView == null) {
      LayoutInflater layoutInflater = (LayoutInflater) parent.getContext().
          getSystemService(Context.LAYOUT_INFLATER_SERVICE);
      convertView = layoutInflater.inflate(R.layout.list_group, null);
    }
    TextView listTitleTextView = (TextView) convertView
        .findViewById(R.id.listTitle);
    listTitleTextView.setTypeface(null, Typeface.BOLD);
    listTitleTextView.setText(listTitle);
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

  public interface OnChildSelected {

    void selectedChild(final String item);
  }
}
