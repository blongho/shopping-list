package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.USER_HAS_MORE_THAN_ONE_LIST;

import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter.ShoppingListItemListener;
import com.blongho.shoppinglist.databinding.FragmentShoppingListGalleryBinding;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.util.Utils;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.List;

public class CompetedListFragment extends Fragment implements
    ShoppingListItemListener, AuthListener {

  private static final String TAG = CompetedListFragment.class.getSimpleName().toUpperCase();
  private ShoppingListViewModel listViewModel;
  private FragmentShoppingListGalleryBinding binding;
  private AdsUtil adsUtil;
  private ItemViewModel itemViewModel;
  private ShoppingListGalleryAdapter adapter;
  private RemoteUserViewModel userViewModel;
  private ShoppingListManager listManager;
  private final RemoteDatabaseListener<Item> itemRemoteDatabaseListener = new RemoteDatabaseListener<Item>() {
    @Override
    public void onSuccess(@Nullable final String message) {
      Toasty.success(requireContext(), message).show();
    }

    @Override
    public void onFailure(final String error) {
      Toasty.error(requireContext(), error).show();
    }

    @Override
    public void onCompletion(final String actionCompleted) {
      Toasty.info(requireContext(), actionCompleted).show();
    }
  };

  private final RemoteDatabaseListener<ShoppingList> shoppingListRemoteDatabaseListener = new RemoteDatabaseListener<ShoppingList>() {
    @Override
    public void onSuccess(@Nullable final String message) {
      Toasty.success(requireContext(), message).show();
    }

    @Override
    public void onFailure(final String error) {
      Toasty.error(requireContext(), error).show();
    }

    @Override
    public void onCompletion(final String actionCompleted) {
      Toasty.info(requireContext(), actionCompleted).show();
    }
  };

  public CompetedListFragment() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    listViewModel = new ViewModelProvider.AndroidViewModelFactory((Application) requireContext())
        .create(ShoppingListViewModel.class);

    listViewModel = new ViewModelProvider((ViewModelStoreOwner) requireActivity())
        .get(ShoppingListViewModel.class);
    itemViewModel = new ViewModelProvider((ViewModelStoreOwner) requireActivity())
        .get(ItemViewModel.class);
    userViewModel = new ViewModelProvider((ViewModelStoreOwner) requireActivity())
        .get(RemoteUserViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentShoppingListGalleryBinding.inflate(inflater, container, false);
    final RecyclerView recyclerView = binding.galleryRecycler;
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    binding.fabAddList.setVisibility(View.GONE);
    binding.buttonCreateList.setVisibility(View.GONE);
    userViewModel.setAuthListener(this);
    itemViewModel.setDatabaseListener(itemRemoteDatabaseListener);
    listViewModel.setDatabaseListener(shoppingListRemoteDatabaseListener);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    listManager = new ShoppingListManager(listViewModel, binding.getRoot());
    listManager.setItemViewModel(itemViewModel);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_auth);
        AppLogger.error(TAG, "onChanged: Current user is null");
      } else {
        AppLogger.info(TAG, "Current user " + user.getId());
        final List<ShoppingList> shoppingLists = listViewModel
            .getShoppingListsByUserId(user.getId());
        final List<ShoppingList> completed =
            Stream.of(shoppingLists)
                .filterNot(ShoppingList::isDeleted)
                .filter(ShoppingList::isCompleted)
                .toList();
        if (completed.isEmpty()) {
          binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
          binding.galleryNoShoppingListText.setText(getString(R.string.no_completed_list));
        } else {
          binding.galleryNoShoppingList.setVisibility(View.GONE);
          EntryPoint.PREFERENCE.updateBoolean(USER_HAS_MORE_THAN_ONE_LIST, true);
        }
        adapter.submitList(completed);

        binding.setHistory(this);
        binding.setLifecycleOwner(requireActivity());
        adsUtil = new AdsUtil(binding.adsContainer, requireContext());
        binding.adsContainer.post(() -> adsUtil.loadBanner());
      }
    });
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
        new OnBackPressedCallback(true) {
          @Override
          public void handleOnBackPressed() {
            Navigation.findNavController(requireView())
                .navigate(R.id.action_global_shoppingListGalleryFragment);
          }
        });
  }

  @Override
  public void onResume() {
    if (adsUtil != null) {
      adsUtil.resume();
    }
    super.onResume();
  }

  @Override
  public void onPause() {
    if (adsUtil != null) {
      adsUtil.pause();
    }
    super.onPause();
  }

  @Override
  public void onDestroy() {
    if (adsUtil != null) {
      adsUtil.destroy();
    }
    super.onDestroy();
  }

  @Override
  public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
    AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    final int id = item.getItemId();
    /*if (id == R.id.menu_shopping_list_reopen) {
      resuse(shoppingList);
    } else*/
    if (id == R.id.menu_shopping_list_share) {
      Utils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()),
          requireContext().getString(R.string.title_share_shopping_list_with_friends,
              shoppingList.getName()));
    } else if (id == R.id.menu_shop_item_delete) {
      listManager.deleteList(shoppingList);
    } else if (id == R.id.menu_shopping_list_edit_name) {
      listManager.renameList(shoppingList);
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
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_completed_shopping_list_fragment);
  }

  private void resuse(final ShoppingList shoppingList) {
    listManager.reuse(shoppingList);
  }

  private void addItem(final Item item, final ShoppingList list) {

    new Handler(Looper.getMainLooper()).post(() -> {
      AppLogger.info(TAG, "ProcessItem Current list is " + list);
      itemViewModel.insert(item);
      list.setUpdatedAt(new Date());
      listViewModel.update(list);

      listViewModel.setCurrentList(list);
      final Item itemWithId = itemViewModel.getItemByName(item.getName());
      DatabaseUpdateService
          .insert(requireActivity().getApplication(),
              list.getName(),
              itemWithId.getName());
    });
  }

  /***
   * A failure occured
   * @param error What is the error message
   */
  @Override
  public void onAuthFailure(final String error) {
    Utils.makeSnackBar(binding.getRoot(), error);
  }

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  @Override
  public void onAuthSuccess(final FirebaseUser firebaseUser) {
    final User user = Utils.getUserFromFirebaseUser(firebaseUser);
    userViewModel.setCurrentUser(user);
    EntryPoint.AppExecutor.submit(() -> userViewModel.insert(user));
  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {
    Toasty.info(requireContext(), what).show();
  }
}
