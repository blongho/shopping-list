package com.blongho.householdexpenses.controller;

import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.databinding.ItemEditDetailsBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import java.util.List;

public class ItemController {

  private final ItemEditDetailsBinding binding;
  private final ItemViewModel itemViewModel;

  public ItemController(ItemEditDetailsBinding binding,
      final ItemViewModel itemViewModel) {
    this.binding = binding;
    this.itemViewModel = itemViewModel;
  }


  public boolean isValid() {
    boolean isValid = true;
    final String itemName = binding.itemEditName.getText().toString();
    final String itemCategory = binding.itemEditCategory.getText().toString();
    if (itemName.isEmpty()) {
      binding.itemEditName.setError("Item name cannot be empty");
      isValid = false;
    }
    if (itemCategory.isEmpty()) {
      binding.itemEditCategory.setError("Item must have a category");
      isValid = false;
    }

    return isValid;
  }

  public void clearFields() {
    binding.itemEditCategory.setText("");
    binding.itemEditName.setText("");
    binding.itemEditCost.setText("0");
    binding.itemEditDescription.setText("");
    binding.itemEditError.setText("");
  }

  public boolean isUniqueItem() {
    final String itemName = binding.itemEditName.getText().toString();
    List<Item> items = itemViewModel.getLiveData().getValue();
    Item tmp = new Item(itemName);
    for (final Item item : items) {
      if (tmp.equals(item)) {
        binding.itemEditError.setText(R.string.error_item_name_duplicate);
        return false;
      }
    }
    return true;
  }

}
