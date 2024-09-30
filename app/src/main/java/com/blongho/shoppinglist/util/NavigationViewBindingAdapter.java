package com.blongho.shoppinglist.util;

import android.view.LayoutInflater;

import androidx.databinding.BindingAdapter;

import com.blongho.shoppinglist.databinding.NavHeaderMainBinding;
import com.blongho.shoppinglist.model.User;
import com.google.android.material.navigation.NavigationView;

public class NavigationViewBindingAdapter {

    @BindingAdapter({"user"})
    public static void bind(NavigationView view, User user) {
        NavHeaderMainBinding binding =
                NavHeaderMainBinding.inflate(LayoutInflater.from(view.getContext()));
        binding.setUser(user);
        binding.executePendingBindings();
    }

}
