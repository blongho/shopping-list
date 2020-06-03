package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.USER_HAS_MORE_THAN_ONE_LIST;

import android.os.Bundle;
import android.os.CountDownTimer;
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
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter.ShoppingListItemListener;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.LoadingDialog;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.InterstitialAd;
import es.dmoral.toasty.Toasty;
import java.util.List;


public class ShoppingListGalleryFragment extends Fragment implements
    ShoppingListItemListener {

  private static final String TAG = "ShoppingListGalleryFrag";
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListGalleryBinding binding;
  private ShoppingListManager listManager;
  private AdsUtil adsUtil;
  private InterstitialAd interstitialAd;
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
    final RecyclerView recyclerView = binding.galleryRecycler;
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    final ShoppingListGalleryAdapter adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    final long userId =
        EntryPoint.PREFERENCE.getLong(PreferenceUtil.CURRENT_USER_ID, -1L);

    final List<ShoppingList> shoppingLists = listViewModel
        .getShoppingListsByUserId(userId);
    final List<ShoppingList> notDeleted =
        Stream.of(shoppingLists).filterNot(ShoppingList::isDeleted).toList();
    if (notDeleted.isEmpty()) {
      binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
      binding.fabAddList.setVisibility(View.GONE);
      binding.galleryNoShoppingList.setOnClickListener(v -> addList());
    } else {
      binding.galleryNoShoppingList.setVisibility(View.GONE);
      binding.fabAddList.setVisibility(View.VISIBLE);
      EntryPoint.PREFERENCE.updateBoolean(USER_HAS_MORE_THAN_ONE_LIST, true);
    }
    adapter.submitList(notDeleted);

    binding.setFragment(this);
    binding.setLifecycleOwner(requireActivity());
    setHasOptionsMenu(true);
    adsUtil = new AdsUtil(binding.adsContainer, requireContext());
    interstitialAd = adsUtil.initInterstitialAd();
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

    listManager = new ShoppingListManager(listViewModel, binding.getRoot());
    binding.adsContainer.post(() -> adsUtil.loadBanner());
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
      long userid = EntryPoint.PREFERENCE.getLong(PreferenceUtil.CURRENT_USER_ID, 0L);
      final List<ShoppingList> listsByUser =
          userViewModel.getShoppingLists((int) userid);
      if (listsByUser != null && !listsByUser.isEmpty()) {
        Stream.of(listsByUser).forEach(listViewModel::delete);
        Navigation.findNavController(requireView())
            .navigate(R.id.action_global_shoppingListGalleryFragment);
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
        listManager.renameList(shoppingList);
        break;
      case R.id.menu_shopping_list_delete:
        listManager.deleteList(shoppingList);
        Navigation.findNavController(requireView())
            .navigate(R.id.action_global_shoppingListGalleryFragment);
        break;
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()),
            requireContext().getString(R.string.title_share_shopping_list_with_friends,
                shoppingList.getName()));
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
    final LoadingDialog loadingDialog = LoadingDialog.getDefault(requireContext());
    loadingDialog.show();
    final boolean userHasMoreThanOneList =
        EntryPoint.PREFERENCE.getBoolean(USER_HAS_MORE_THAN_ONE_LIST, false);
    if (!userHasMoreThanOneList) {
      redirectToCreateMoreList();
    } else {
      adsUtil.loadInterstitialAd();
      new CountDownTimer(1000, 2000) {
        @Override
        public void onTick(final long millisUntilFinished) {

        }

        @Override
        public void onFinish() {
          if (loadingDialog.isShowing()) {
            loadingDialog.cancel();
          }
          redirectToCreateMoreList();
        }
      }.start();
      interstitialAd.setAdListener(new AdListener() {
        @Override
        public void onAdClosed() {
          redirectToCreateMoreList();
        }

        @Override
        public void onAdFailedToLoad(final int i) {
          super.onAdFailedToLoad(i);
        }

        @Override
        public void onAdLeftApplication() {
          super.onAdLeftApplication();
        }

        @Override
        public void onAdOpened() {
          if (loadingDialog.isShowing()) {
            loadingDialog.cancel();
          }
          super.onAdOpened();
        }

        @Override
        public void onAdLoaded() {
          interstitialAd.show();
          if (loadingDialog.isShowing()) {
            loadingDialog.cancel();
          }
        }

        @Override
        public void onAdClicked() {
          super.onAdClicked();
        }

        @Override
        public void onAdImpression() {
          super.onAdImpression();
        }
      });
    }
  }


  private void detailsMode(final ShoppingList shoppingList) {
    Bundle bundle = new Bundle();
    bundle.putString("label", shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
  }

  private void redirectToCreateMoreList() {
    final Bundle createBundle = new Bundle();
    createBundle.putString("command", "create");
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, createBundle);
    AppLogger.info(TAG, "Adding a new list item");
  }

  @Override
  public void onPause() {
    adsUtil.pause();
    super.onPause();
  }

  @Override
  public void onResume() {
    adsUtil.resume();
    super.onResume();
  }

  @Override
  public void onDestroy() {
    adsUtil.destroy();
    super.onDestroy();
  }
}