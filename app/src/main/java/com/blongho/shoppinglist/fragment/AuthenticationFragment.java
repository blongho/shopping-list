package com.blongho.shoppinglist.fragment;

import android.content.Context;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class AuthenticationFragment extends Fragment {

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    View view = inflater.inflate(R.layout.fragment_authentication_root, container, false);
    SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(requireContext(),
        requireActivity().getSupportFragmentManager());
    sectionsPagerAdapter.addFragment(new SignInFragment());
    sectionsPagerAdapter.addFragment(new SignUpFragment());
    ViewPager viewPager = view.findViewById(R.id.view_pager);
    ;
    viewPager.setAdapter(sectionsPagerAdapter);
    TabLayout tabs = view.findViewById(R.id.tabs);
    tabs.setupWithViewPager(viewPager);
    if (VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP) {
      viewPager.setPageTransformer(true, new ShoppingListGalleryDetails.DepthPageTransformer());
    } else {
      viewPager.setPageTransformer(true, new ShoppingListGalleryDetails.ZoomOutPageTransformer());
    }
    return view;
  }


  private static final class SectionsPagerAdapter extends FragmentStatePagerAdapter {

    private final String TAG = getClass().getSimpleName();
    @StringRes
    private static final int[] TAB_TITLES = new int[]{R.string.sign_in, R.string.sign_up};
    private final Context mContext;
    private final List<Fragment> fragments = new ArrayList<>();

    public SectionsPagerAdapter(Context context, FragmentManager fm) {
      super(fm);
      mContext = context;
    }

    @NotNull
    @Override
    public Fragment getItem(int position) {
      // getItem is called to instantiate the fragment for the given page.
      // Return a PlaceholderFragment (defined as a static inner class below).
      AppLogger.info(TAG, "Current lolcation is " + position);
      return fragments.get(position);
    }

    @Override
    public int getCount() {
      // Show 2 total pages.
      return 2;
    }


    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
      return mContext.getResources().getString(TAB_TITLES[position]);
    }

    public void addFragment(Fragment fragment) {
      fragments.add(fragment);
    }
  }
}