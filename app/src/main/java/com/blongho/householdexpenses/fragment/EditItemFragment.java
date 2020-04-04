package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.Item.ItemCategory;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.google.android.material.textfield.TextInputEditText;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * A simple {@link Fragment} subclass. Use the {@link EditItemFragment#newInstance} factory method
 * to create an instance of this fragment.
 */
public class EditItemFragment extends Fragment implements View.OnClickListener {

  private Button exitButton,
      addButton;
  private Spinner spinner;
  private TextInputEditText itemName,
      itemDescription;
  private EditText itemCost;

  private ItemViewModel itemViewModel;
  private Item currentItem;

  public EditItemFragment() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param item Parameter 1.
   * @return A new instance of fragment EditItemFragment.
   */
  public static EditItemFragment newInstance(final Item item) {
    EditItemFragment fragment = new EditItemFragment();
    Bundle args = new Bundle();
    args.putSerializable("item", item);
    fragment.setArguments(args);
    return fragment;
  }

  public static EditItemFragment newInstance() {
    return new EditItemFragment();
  }


  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    View root = inflater.inflate(R.layout.fragment_edit_item, container, false);
    itemViewModel = new ViewModelProvider(getActivity()).get(ItemViewModel.class);

    spinner = (Spinner) root.findViewById(R.id.item_edit_select_options);
    addButton = (Button) root.findViewById(R.id.item_edit_add_button);
    exitButton = (Button) root.findViewById(R.id.item_edit_exit_button);
    itemName = (TextInputEditText) root.findViewById(R.id.item_edit_name);
    itemDescription = (TextInputEditText) root.findViewById(R.id.item_edit_description);
    itemCost = (EditText) root.findViewById(R.id.item_edit_cost);
    exitButton.setOnClickListener(this);
    addButton.setOnClickListener(this);
    itemViewModel.getSelectedItem().observe(requireActivity(), item -> {
      AppUtils.info("Selected", item.toString());
      currentItem = item;
      itemName.setText(currentItem.getName());
      itemDescription.setText(currentItem.getDescription());
      itemCost.setText(String.valueOf(currentItem.getCost()));
    });
    populateChoices(currentItem);

    return root;
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);

  }

  private void populateChoices(final Item item) {
    final Field[] categories = ItemCategory.class.getDeclaredFields();
    final List<String> choices = new ArrayList<String>();
    for (final Field category : categories) {
      choices.add(AppUtils.toSentenceCase(category.getName()));
    }
    choices.add("");
    ArrayAdapter<String> adapter = new ArrayAdapter<String>(
        requireActivity().getApplicationContext(),
        android.R.layout.simple_spinner_dropdown_item, choices);
    spinner.setAdapter(adapter);
    final int pos = choices.indexOf(item.getCategory());
    spinner.setSelection(pos);
  }

  @Override
  public void onClick(final View v) {
    final int id = v.getId();
    switch (id) {
      case R.id.item_edit_add_button:
        performSaveItem();
        break;
      case R.id.item_edit_exit_button:
        performGoBack();
        break;
    }
  }


  private boolean error = false;

  private void performSaveItem() {
    final String name = itemName.getText().toString();
    final String category = spinner.getSelectedItem().toString();

    if (TextUtils.isEmpty(name)) {
      itemName.setError("Name cannot be empty");
      error = true;
    }
    if (TextUtils.isEmpty(category)) {
      ((TextView) spinner.getSelectedView()).setError("Choose a category");
      error = true;
    }

    if (!error) {
      final String costString = itemCost.getText().toString();
      double cost = 0;
      if (costString.isEmpty()) {
        cost = 0.0;
      } else {
        cost = Double.parseDouble(costString);
      }
      final String desc = itemDescription.getText().toString();
      if (!TextUtils.isEmpty(desc)) {
        currentItem.setDescription(desc);
      }
      currentItem.setCost(cost);
      currentItem.setUpdated(new Date());
      itemViewModel.update(currentItem);

    }
  }

  public void performGoBack() {

  }


}
