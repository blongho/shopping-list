package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.blongho.shoppinglist.R;

public class InputDialogFragment extends DialogFragment {

  public static final String ACTION_CREATE_LIST = "create_list";
  public static final String ACTION_EDIT_LIST = "edit_list";
  public static final String ACTION_EDIT_COST = "edit_cost";
  public static final String ACTION_ADD_ITEM = "add_item";
  private static final String TITLE = "title";
  private static final String ACTION = "action";
  private static final String MESSAGE = "message";
  private InputDialogListener listener;
  private View view;

  public InputDialogFragment() {
  }

  public static InputDialogFragment createInstance(final String action) {
    InputDialogFragment fragment = new InputDialogFragment();
    Bundle args = new Bundle();
    args.putString("action", action);
    fragment.setArguments(args);
    return fragment;
  }

  public static InputDialogFragment getInstance(final String action, final String what,
      final String message) {
    InputDialogFragment fragment = new InputDialogFragment();
    Bundle args = new Bundle();
    args.putString(TITLE, action);
    args.putString(ACTION, what);
    args.putString(MESSAGE, message);
    fragment.setArguments(args);
    return fragment;
  }

  public void setListener(final InputDialogListener listener) {
    this.listener = listener;
  }

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    return inflater.inflate(R.layout.layout_input_fragment, container, false);
  }

  public interface InputDialogListener {

    void onSuccess(final String data);

    void onDenial(final String failureMessage);
  }

}
