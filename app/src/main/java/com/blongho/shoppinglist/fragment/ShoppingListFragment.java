package com.blongho.shoppinglist.fragment;

import static com.blongho.shoppinglist.util.PreferenceUtil.USER_HAS_MORE_THAN_ONE_LIST;

import android.os.Bundle;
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
import androidx.navigation.fragment.NavHostFragment;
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
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

import es.dmoral.toasty.Toasty;

public class ShoppingListFragment extends Fragment implements
        ShoppingListItemListener {

    private static final String TAG = ShoppingListFragment.class.getSimpleName().toUpperCase();
    private ShoppingListViewModel listViewModel;
    private UserViewModel userViewModel;
    private LayoutFragmentShoppingListGalleryBinding binding;
    private ShoppingListManager listManager;
    private AdsUtil adsUtil;
    private ItemViewModel itemViewModel;
    private ShoppingListGalleryAdapter adapter;

    public ShoppingListFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = LayoutFragmentShoppingListGalleryBinding.inflate(inflater, container, false);
        final RecyclerView recyclerView = binding.galleryRecycler;
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        adapter = new ShoppingListGalleryAdapter();
        recyclerView.setAdapter(adapter);
        adapter.setListener(this);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                Navigation.findNavController(binding.getRoot()).navigate(R.id.action_global_authFragment);
                AppLogger.error(TAG, "onChanged: Current user is null");
            } else {
                AppLogger.info(TAG, "Current user " + user.getId());
                binding.setUser(user);
                final List<ShoppingList> shoppingLists = listViewModel
                        .getShoppingListsByUserId(user.getId());
                final List<ShoppingList> notDeleted =
                        Stream.of(shoppingLists).filterNot(ShoppingList::isDeleted)
                                .sorted((a, b) -> Boolean.compare(a.isCompleted(), b.isCompleted()))
                                .toList();

                boolean allComplete = Stream.of(notDeleted).allMatch(ShoppingList::isCompleted);
                if (allComplete) {
                    Snackbar.make(binding.getRoot(), "All list complete", Snackbar.LENGTH_INDEFINITE).setAction("close",
                            v -> {
                                v.setVisibility(View.GONE);
                            });
                }

                adapter.submitList(notDeleted);

                binding.setFragment(this);
                binding.setLifecycleOwner(requireActivity());
                setHasOptionsMenu(true);
            }
        });
        adsUtil = new AdsUtil(binding.adsContainer, requireContext());

        listViewModel.count().observe(getViewLifecycleOwner(), count -> {
            if (count < 1) {
                binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
                binding.fabAddList.setVisibility(View.GONE);
                binding.galleryNoShoppingList.setOnClickListener(v -> addList());
            } else {
                binding.galleryNoShoppingList.setVisibility(View.GONE);
                binding.fabAddList.setVisibility(View.VISIBLE);
                EntryPoint.PREFERENCE.updateBoolean(USER_HAS_MORE_THAN_ONE_LIST, true);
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
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle(getString(R.string.confirm_exit))
                                .setMessage(getString(R.string.info_confirm_exit_app))
                                .setPositiveButton(android.R.string.ok, (d, w) -> {
                                    d.dismiss();
                                    requireActivity().finish();

                                })
                                .setNegativeButton(android.R.string.cancel, (d, w) -> d.dismiss())
                                .create()
                                .show();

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
        final int itemId = item.getItemId();
        if (itemId == R.id.menu_gallery_add_list) {
            addList();
            return true;
        } else if (itemId == R.id.menu_gallery_delete_all) {
            listViewModel.count().observe(getViewLifecycleOwner(), count -> {
                if (count > 0) {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(getString(R.string.confirm))
                            .setMessage(getString(R.string.delete_shopping_lists_prompt))
                            .setNegativeButton(android.R.string.no, (d, w) -> d.dismiss())
                            .setPositiveButton(android.R.string.ok, (v, w) -> {
                                listViewModel.deleteAll();
                                Navigation.findNavController(requireView())
                                        .navigate(R.id.action_global_shoppingListGalleryFragment);
                            })
                            .create()
                            .show();
                } else {
                    Toasty.warning(requireContext(), getString(R.string.no_shopping_lists)).show();
                }
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
        AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList);
        listViewModel.setCurrentList(shoppingList);
    /*switch (item.getItemId()) {
      case  R.id.menu_shopping_list_edit_name:
        listManager.renameList(shoppingList);
        break;
      case R.id.menu_shopping_list_delete:
        performDelete(shoppingList);
        break;
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()),
            requireContext().getString(R.string.title_share_shopping_list_with_friends,
                shoppingList.getName()));
        break;
      case R.id.menu_shopping_list_details:
        detailsMode(shoppingList);
        break;
      case R.id.menu_shopping_list_reopen:
        reuse(shoppingList);
        break;
    }*/
    }

    private void performDelete(final ShoppingList shoppingList) {
        listManager.deleteList(shoppingList);
        NavHostFragment.findNavController(requireParentFragment())
                .navigate(R.id.action_global_shoppingListGalleryFragment);
        Snackbar.make(binding.getRoot(), shoppingList.getName() + getString(R.string.delete), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.undo), v -> {
                    shoppingList.setDeleted(false);
                    listViewModel.update(shoppingList);
                    NavHostFragment.findNavController(requireParentFragment())
                            .navigate(R.id.action_global_shoppingListGalleryFragment);
                }).show();
    }

    private void reuse(final ShoppingList shoppingList) {
        listManager.reuse(shoppingList);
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
        userViewModel.setCurrentUser(binding.getUser());
        listViewModel.setCurrentList(shoppingList);
        detailsMode(shoppingList);
        AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
    }

    public void addList() {
        AppLogger.info(TAG, "Current user is from binder " + binding.getUser().getId());
        userViewModel.setCurrentUser(binding.getUser());
        final Bundle createBundle = new Bundle();
        createBundle.putString("command", "create");
        Navigation.findNavController(binding.getRoot())
                .navigate(R.id.action_global_navigation_create_shopping_list, createBundle);
        AppLogger.info(TAG, "Adding a new list item");

    }


    private void detailsMode(final ShoppingList shoppingList) {
        Bundle bundle = new Bundle();
        bundle.putString("label", shoppingList.getName());
        userViewModel.setCurrentUser(binding.getUser());
        listViewModel.setCurrentList(shoppingList);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
    }

    @Override
    public void onPause() {
        if (adsUtil != null) {
            adsUtil.pause();
        }
        super.onPause();
    }

    @Override
    public void onResume() {
        if (adsUtil != null) {
            adsUtil.resume();
        }
        super.onResume();
    }

    @Override
    public void onDestroy() {
        if (adsUtil != null) {
            adsUtil.destroy();
        }
        super.onDestroy();
    }
}