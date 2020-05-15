package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.blongho.shoppinglist.databinding.LayoutBottomModalInputBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddItemBottomDialog extends BottomSheetDialogFragment implements
    OnEditorActionListener {

  private LayoutBottomModalInputBinding binding;
  private AddItemBottomSheetListener listener;

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    binding = LayoutBottomModalInputBinding.inflate(inflater, container, false);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    binding.addItem.setOnClickListener(
        (v) -> listener.onButtonClick(binding.itemName.getText().toString(),
            binding.itemDescription.getText().toString()));
  }

  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE
        || actionId == EditorInfo.IME_ACTION_GO) {
      listener.onButtonClick(binding.itemName.getText().toString(),
          binding.itemDescription.getText().toString());
      return true;
    }
    return false;
  }

  public interface AddItemBottomSheetListener {

    void onButtonClick(final String itemName, final String itemDescription);
  }



  public void setListener(
      final AddItemBottomSheetListener listener) {
    this.listener = listener;
  }
}
