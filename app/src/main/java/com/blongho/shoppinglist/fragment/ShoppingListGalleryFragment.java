package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.App;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter.ShoppingListItemListener;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppPreferences;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.List;


public class ShoppingListGalleryFragment extends Fragment implements
    ShoppingListItemListener {

  private static final String TAG = "ShoppingListGalleryFrag";
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListGalleryBinding binding;
  private RecyclerView recyclerView;
  private ShoppingListGalleryAdapter adapter;
  private ShoppingList currentList;

  public ShoppingListGalleryFragment() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);

  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListGalleryBinding.inflate(inflater, container, false);
    recyclerView = binding.galleryRecycler;
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    final long userId =
        App.PREFERENCE.getLong(AppPreferences.CURRENT_USER_ID, -1L);

    final List<ShoppingList> shoppingLists = listViewModel
        .getShoppingListsByUserId(userId);
    final List<ShoppingList> notDeleted =
        Stream.of(shoppingLists).filterNot(ShoppingList::isDeleted).toList();
    if (notDeleted.isEmpty()) {
      binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
      binding.galleryNoShoppingList.setOnClickListener(v -> addList());
    } else {
      binding.galleryNoShoppingList.setVisibility(View.GONE);
    }
    adapter.submitList(notDeleted);

    binding.setFragment(this);
    binding.setLifecycleOwner(requireActivity());
    setHasOptionsMenu(true);

    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
        new OnBackPressedCallback(true) {
          @Override
          public void handleOnBackPressed() {
            requireActivity().finish();
          }
        });
  }

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_gallery, menu);
    super.onCreateOptionsMenu(menu, inflater);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    if (item.getItemId() == R.id.menu_gallery_add_list) {
      addList();
      return true;
    } else if (item.getItemId() == R.id.menu_gallery_delete_all) {
      long userid = App.PREFERENCE.getLong(AppPreferences.CURRENT_USER_ID, 0L);
      final List<ShoppingList> listsByUser =
          userViewModel.getShoppingLists((int) userid);
      if (listsByUser != null && !listsByUser.isEmpty()) {
        Stream.of(listsByUser).forEach(listViewModel::delete);
        Navigation.findNavController(requireView()).navigate(R.id.action_global_shoppingListGalleryFragment);
      } else {
        Toasty.warning(requireContext(), getString(R.string.shopping_list_empty)).show();
      }
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
    AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList);
    listViewModel.setCurrentList(shoppingList);
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_edit_name:
        editShoppingListName(shoppingList);
        break;
      case R.id.menu_shopping_list_delete:
        deleteList(shoppingList);
        break;
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()),
            getString(R.string.title_share_shopping_list_with_friends, shoppingList.getName()));
        break;
      case R.id.menu_shopping_list_details:
        detailsMode(shoppingList);
        break;
    }
  }

  /**
   * A Card has been clicked. Pass on the ShoppingList and do something with it
   *
   * @param shoppingList the ShoppingList card clicked
   */
  @Override
  public void onCardClicked(final ShoppingList shoppingList) {
    showDetails(shoppingList);
  }

  private void showDetails(final ShoppingList shoppingList) {
    listViewModel.setCurrentList(shoppingList);
    detailsMode(shoppingList);
    AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
  }

  public void addList() {
    final Bundle createBundle = new Bundle();
    createBundle.putString("command", "create");
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, createBundle);
    AppLogger.info(TAG, "Adding a new list item");
  }


  private void editShoppingListName(final ShoppingList shoppingList) {
    final Bundle edit_bundle = new Bundle();
    edit_bundle.putString("command", "edit");
    edit_bundle.putString("list", shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
    AppLogger.info(TAG, "Editing " + shoppingList.getName());
  }

  private void deleteList(final ShoppingList shoppingList) {
    new Handler(Looper.getMainLooper()).post(() -> {
      shoppingList.setDeleted(true);
      listViewModel.update(shoppingList);
      Navigation.findNavController(binding.getRoot()).navigate(
          ShoppingListGalleryFragmentDirections.actionGlobalShoppingListGalleryFragment());
      AppLogger.info(TAG, shoppingList.getName() + " deleted ");
    /*
      Snackbar.make(requireView(),
          shoppingList.getName() + " " + getString(R.string.deleted),
          Snackbar.LENGTH_LONG).setAction(
          R.string.undo, v -> {
            shoppingList.setDeleted(false);
            listViewModel.update(shoppingList);
            adapter.notifyDataSetChanged();
          }).show();
*/
    });
  }

  private void detailsMode(final ShoppingList shoppingList) {
    Bundle bundle = new Bundle();
    bundle.putString("label", shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
  }

}