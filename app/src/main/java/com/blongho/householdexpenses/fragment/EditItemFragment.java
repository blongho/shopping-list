package com.blongho.householdexpenses.fragment;

import android.app.Activity;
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
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.Item.ItemCategory;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.google.android.material.textfield.TextInputEditText;
import java.lang.reflect.Field;
import java.util.ArrayList;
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
  Item item;
  // TODO: Rename parameter arguments, choose names that match
  // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
  private static final String ITEM_ID = "item_id";

  // TODO: Rename and change types of parameters
  private int item_Id;
  private ItemViewModel itemViewModel;

  public EditItemFragment() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param itemId Parameter 1.
   * @return A new instance of fragment EditItemFragment.
   */
  public static EditItemFragment newInstance(final int itemId) {
    EditItemFragment fragment = new EditItemFragment();
    Bundle args = new Bundle();
    args.putInt(ITEM_ID, itemId);
    fragment.setArguments(args);
    return fragment;
  }

  public static EditItemFragment newInstance() {
    return new EditItemFragment();
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (getArguments() != null) {
      item_Id = getArguments().getInt(ITEM_ID);
    }
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    View root = inflater.inflate(R.layout.fragment_edit_item, container, false);
    spinner = (Spinner) root.findViewById(R.id.item_edit_select_options);
    addButton = (Button) root.findViewById(R.id.item_edit_add_button);
    exitButton = (Button) root.findViewById(R.id.item_edit_exit_button);
    itemName = (TextInputEditText) root.findViewById(R.id.item_edit_name);
    itemDescription = (TextInputEditText) root.findViewById(R.id.item_edit_description);
    itemCost = (EditText) root.findViewById(R.id.item_edit_cost);
    exitButton.setOnClickListener(this);
    addButton.setOnClickListener(this);
    populateChoices();
    return root;
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    itemViewModel = new ViewModelProvider(getActivity()).get(ItemViewModel.class);
  }

  private void populateChoices() {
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
    spinner.setSelection(choices.size() - 1);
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
      final double cost = Double.parseDouble((itemCost.getText().toString()));
      final Item item = new Item(name, category, cost);
      final String desc = itemDescription.getText().toString();
      if (!TextUtils.isEmpty(desc)) {
        item.setDescription(desc);
      }
      itemViewModel.insert(item);
    }
  }

  public void performGoBack(){

  }
}
