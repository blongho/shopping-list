package com.blongho.householdexpenses.controller;

import com.blongho.householdexpenses.databinding.ItemEditDetailsBinding;

public class ItemController {
    private final ItemEditDetailsBinding binding;

    public ItemController(ItemEditDetailsBinding binding) {
        this.binding = binding;
    }


    public boolean isValid() {
        boolean isValid = true;
        if (binding.itemEditName.getText().toString().isEmpty()) {
            binding.itemEditName.setError("Item name cannot be empty");
            isValid = false;
        }
        if (binding.itemEditCategory.getText().toString().isEmpty()) {
            binding.itemEditCategory.setError("Item must have a category");
            isValid = false;
        }
        return isValid;
    }

    public void clearFields(){
        binding.itemEditCategory.setText("");
        binding.itemEditName.setText("");
        binding.itemEditCost.setText("0");
        binding.itemEditDescription.setText("");
    }
}
