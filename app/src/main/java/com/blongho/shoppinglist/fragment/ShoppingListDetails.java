package com.blongho.shoppinglist.fragment;

import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.viewpager.widget.ViewPager;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.google.android.material.tabs.TabLayout;
import es.dmoral.toasty.Toasty;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;


/**
 * A simple {@link Fragment} subclass.
 */
public class ShoppingListDetails extends Fragment implements RemoteDatabaseListener<ShoppingList> {

  private static final String TAG = ShoppingListDetails.class.getSimpleName().toUpperCase();
  private RemoteUserViewModel userViewModel;

  public ShoppingListDetails() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(RemoteUserViewModel.class);
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    return inflater
        .inflate(R.layout.fragment_shopping_list_details, container, false);
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(view).navigate(R.id.action_global_navigation_auth);
      }
    });
    // find views by id
    ViewPager viewPager = view.findViewById(R.id.viewpager);
    TabLayout tabLayout = view.findViewById(R.id.tablayout);

    // attach tablayout with viewpager
    tabLayout.setupWithViewPager(viewPager);

    ViewPagerAdapter adapter = new ViewPagerAdapter(getChildFragmentManager());

    // add your fragments
    adapter.addFrag(new ListItemsFragment(), getString(R.string.title_item_list));
    //adapter.addFrag(new ShoppingListShopMode(), getString(R.string.title_shop_mode));
    adapter.addFrag(new CompletedItemsFragment(),
        getString(R.string.title_completed_items_in_list));

    // set adapter on viewpager
    viewPager.setAdapter(adapter);
    if (VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP) {
      viewPager.setPageTransformer(true, new DepthPageTransformer());
    } else {
      viewPager.setPageTransformer(true, new ZoomOutPageTransformer());
    }

    /*String title = ShoppingListDetailsArgs.fromBundle(getArguments()).getLabel();
    Navigation.findNavController(requireView())
        .getCurrentDestination()
        .setLabel(getString(R.string.title_shopping_list_details, title));*/
  }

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
    Toasty.success(requireContext(), actionCompleted).show();
  }


  public static class ViewPagerAdapter extends FragmentPagerAdapter {

    private final List<Fragment> mFragmentList = new ArrayList<>();
    private final List<String> mFragmentTitleList = new ArrayList<>();

    ViewPagerAdapter(FragmentManager manager) {
      super(manager);
    }

    @NotNull
    @Override
    public Fragment getItem(int position) {
      return mFragmentList.get(position);
    }

    @Override
    public int getCount() {
      return mFragmentList.size();
    }

    @Override
    public CharSequence getPageTitle(int position) {
      return mFragmentTitleList.get(position);
    }

    public void addFrag(Fragment fragment) {
      mFragmentList.add(fragment);
      mFragmentTitleList.add("");
      notifyDataSetChanged();
    }

    void addFrag(Fragment fragment, String title) {

      mFragmentList.add(fragment);
      mFragmentTitleList.add(title);
      notifyDataSetChanged();
    }
  }

  public static class ZoomOutPageTransformer implements ViewPager.PageTransformer {

    private static final float MIN_SCALE = 0.85f;
    private static final float MIN_ALPHA = 0.5f;

    /**
     * Apply a property transformation to the given page.
     *
     * @param view     Apply the transformation to this page
     * @param position Position of page relative to the current front-and-center position of the
     *                 pager. 0 is front and center. 1 is one full page position to the right, and
     *                 -2 is two pages to the left. Minimum / maximum observed values depend on how
     *                 many pages we keep attached, which depends on offscreenPageLimit.
     */
    @Override
    public void transformPage(@NonNull final View view, final float position) {
      int pageWidth = view.getWidth();
      int pageHeight = view.getHeight();

      if (position < -1) { // [-Infinity,-1)
        // This page is way off-screen to the left.
        view.setAlpha(0f);

      } else if (position <= 1) { // [-1,1]
        // Modify the default slide transition to shrink the page as well
        float scaleFactor = Math.max(MIN_SCALE, 1 - Math.abs(position));
        float vertMargin = pageHeight * (1 - scaleFactor) / 2;
        float horzMargin = pageWidth * (1 - scaleFactor) / 2;
        if (position < 0) {
          view.setTranslationX(horzMargin - vertMargin / 2);
        } else {
          view.setTranslationX(-horzMargin + vertMargin / 2);
        }

        // Scale the page down (between MIN_SCALE and 1)
        view.setScaleX(scaleFactor);
        view.setScaleY(scaleFactor);

        // Fade the page relative to its size.
        view.setAlpha(MIN_ALPHA +
            (scaleFactor - MIN_SCALE) /
                (1 - MIN_SCALE) * (1 - MIN_ALPHA));

      } else { // (1,+Infinity]
        // This page is way off-screen to the right.
        view.setAlpha(0f);
      }
    }
  }

  @RequiresApi(21)
  private static class DepthPageTransformer implements ViewPager.PageTransformer {

    private static final float MIN_SCALE = 0.75f;

    public void transformPage(View view, float position) {
      int pageWidth = view.getWidth();

      if (position < -1) { // [-Infinity,-1)
        // This page is way off-screen to the left.
        view.setAlpha(0f);

      } else if (position <= 0) { // [-1,0]
        // Use the default slide transition when moving to the left page
        view.setAlpha(1f);
        view.setTranslationX(0f);
        view.setTranslationZ(0f);
        view.setScaleX(1f);
        view.setScaleY(1f);

      } else if (position <= 1) { // (0,1]
        // Fade the page out.
        view.setAlpha(1 - position);

        // Counteract the default slide transition
        view.setTranslationX(pageWidth * -position);
        // Move it behind the left page
        view.setTranslationZ(-1f);

        // Scale the page down (between MIN_SCALE and 1)
        float scaleFactor = MIN_SCALE
            + (1 - MIN_SCALE) * (1 - Math.abs(position));
        view.setScaleX(scaleFactor);
        view.setScaleY(scaleFactor);

      } else { // (1,+Infinity]
        // This page is way off-screen to the right.
        view.setAlpha(0f);
      }
    }
  }
}
