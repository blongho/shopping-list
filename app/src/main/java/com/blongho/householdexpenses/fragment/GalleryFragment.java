package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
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
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class GalleryFragment extends Fragment {

  private Spinner spinner;

  public GalleryFragment() {
  }

  private GalleryViewModel galleryViewModel;

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    galleryViewModel =
        ViewModelProviders.of(this).get(GalleryViewModel.class);
    View root = inflater.inflate(R.layout.fragment_gallery, container, false);
    spinner = (Spinner) root.findViewById(R.id.item_edit_select_options);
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
    ArrayAdapter<String> adapter = new ArrayAdapter<String>(
        requireActivity().getApplicationContext(),
        android.R.layout.simple_spinner_dropdown_item, choices);
    spinner.setAdapter(adapter);
    spinner.setSelection(choices.size() - 1);
  }
}
