package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.Item.ItemCategory;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.viewmodel.GalleryViewModel;
import com.google.android.material.textfield.TextInputEditText;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class GalleryFragment extends Fragment implements View.OnClickListener {

  private Spinner spinner;
  private Button submit, exit;
  private TextView cost;
  private TextInputEditText name, description;

  public GalleryFragment() {
  }

  private GalleryViewModel galleryViewModel;

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    galleryViewModel =
        ViewModelProviders.of(this).get(GalleryViewModel.class);
    View root = inflater.inflate(R.layout.fragment_gallery, container, false);
    spinner = (Spinner) root.findViewById(R.id.item_edit_select_options);
    submit = (Button) root.findViewById(R.id.item_edit_add_button);
    exit = (Button) root.findViewById(R.id.item_edit_exit_button);
    name = (TextInputEditText) root.findViewById(R.id.item_edit_name);
    description = (TextInputEditText) root.findViewById(R.id.item_edit_description);
    exit.setOnClickListener(this);
    submit.setOnClickListener(this);
    populateChoices();
    final TextView textView = root.findViewById(R.id.text_gallery);
    galleryViewModel.getText().observe(getViewLifecycleOwner(), new Observer<String>() {
      @Override
      public void onChanged(@Nullable String s) {
        textView.setText(s);
      }
    });
    return root;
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
        performExitFragment();
        break;
    }
  }

  private void performExitFragment() {
  }

  private void performSaveItem() {
    if (TextUtils.isEmpty(name.getText().toString())) {
      name.setError("Name cannot be empty");
    }
  }


}
