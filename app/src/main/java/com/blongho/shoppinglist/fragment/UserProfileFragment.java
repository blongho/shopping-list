package com.blongho.shoppinglist.fragment;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;

import android.Manifest;
import android.Manifest.permission;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.FragmentUserProfileBinding;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.LoadingDialog;
import com.blongho.shoppinglist.util.Utils;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;


/**
 * A simple {@link Fragment} subclass.
 */
public class UserProfileFragment extends Fragment implements EasyPermissions.PermissionCallbacks,
    AuthListener {

  private static final String TAG = UserProfileFragment.class.getSimpleName().toUpperCase();
  private static final int CAMERA_CAPTURE_IMAGE_REQUEST_CODE = 100;
  private static final int RC_CAMERA_AND_LOCATION = 101;
  private final OnBackPressedCallback callback = new OnBackPressedCallback(true) {
    @Override
    public void handleOnBackPressed() {
      NavHostFragment.findNavController(requireParentFragment())
          .navigate(R.id.action_global_shoppingListGalleryFragment);
    }
  };
  private FragmentUserProfileBinding binding;
  private RemoteUserViewModel userViewModel;
  private Uri outputFileUri;
  private ImageView imageView;
  private AdsUtil adsUtil;

  public UserProfileFragment() {
    // Required empty public constructor
  }

  @Override
  public void onActivityResult(int requestCode, int resultCode, Intent data) {
    //super.onActivityResult(requestCode, resultCode, data);
    if (resultCode == RESULT_OK) {
      if (requestCode == CAMERA_CAPTURE_IMAGE_REQUEST_CODE) {
        final boolean isCamera;
        if (data == null) {
          isCamera = true;
        } else {
          final String action = data.getAction();
          if (action == null) {
            isCamera = false;
          } else {
            isCamera = action.equals(MediaStore.ACTION_IMAGE_CAPTURE);
          }
        }

        Uri selectedImageUri;
        if (isCamera) {
          selectedImageUri = outputFileUri;
          //Bitmap factory
          BitmapFactory.Options options = new BitmapFactory.Options();
          // downsizing image as it throws OutOfMemory Exception for larger
          // images
          options.inSampleSize = 8;
          final Bitmap bitmap = BitmapFactory.decodeFile(selectedImageUri.getPath(), options);
          //imageView.setImageBitmap(bitmap);
          Glide.with(requireContext()).load(bitmap).into(imageView);
          Utils.saveBitmap(bitmap);
        } else {
          selectedImageUri = data == null ? null : data.getData();
          AppLogger.debug(TAG, selectedImageUri.getLastPathSegment());
          // /Bitmap factory
          BitmapFactory.Options options = new BitmapFactory.Options();
          // downsizing image as it throws OutOfMemory Exception for larger
          // images
          options.inSampleSize = 8;
          try {//Using Input Stream to get uri did the trick
            InputStream input =
                requireContext().getContentResolver().openInputStream(selectedImageUri);
            final Bitmap bitmap = BitmapFactory.decodeStream(input);
            Glide.with(requireContext()).load(bitmap).into(imageView);
            Utils.saveBitmap(bitmap);
          } catch (FileNotFoundException e) {
            e.printStackTrace();
          }
        }
      }
    } else if (resultCode == RESULT_CANCELED) {
      // user cancelled Image capture
      Toasty.error(requireContext(),
          getString(R.string.error_user_cancelled_image))
          .show();
    } else {
      // failed to capture image
      Toasty.error(requireContext(),
          "Sorry! Failed to capture image")
          .show();
    }


  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(RemoteUserViewModel.class);
    AppLogger.info(TAG, "onCreate: ");
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentUserProfileBinding.inflate(inflater, container, false);
    adsUtil = new AdsUtil(binding.adsContainer, requireContext());
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    LoadingDialog dialog = LoadingDialog.getDefault(requireContext());
    AppLogger.info(TAG, "onActivityCreated: ");
    userViewModel.setAuthListener(this);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user != null) {
        dialog.close();
        AppLogger.info(TAG, "onChanged: Current user " + user.getId());
        binding.setUser(user);
        userViewModel.setCurrentUser(user);
      } else {
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_auth);
      }
    });

    binding.setLifecycleOwner(requireActivity());

    binding.layoutUserProfile.userProfileButtonSave.setOnClickListener(v -> {
          userViewModel.setCurrentUser(binding.getUser());
          userViewModel.update(binding.getUser());
          Navigation.findNavController(v).navigateUp();

        }
    );
    imageView = binding.layoutUserProfile.userProfileImage;

    Utils.LoadImageFromBitmapAsync(imageView);

    imageView.setOnClickListener(v -> getPicture());

    binding.adsContainer.post(() -> adsUtil.loadBanner());

    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
  }

  @AfterPermissionGranted(RC_CAMERA_AND_LOCATION)
  private void getPicture() {
    String[] perms = {Manifest.permission.CAMERA, permission.WRITE_EXTERNAL_STORAGE};
    if (EasyPermissions.hasPermissions(requireContext(), perms)) {
      openImageIntent();
    } else {
      // Do not have permissions, request them now
      EasyPermissions.requestPermissions(this,
          getString(R.string.rationale_camera_and_file_storage),
          RC_CAMERA_AND_LOCATION, perms);
    }
  }

  private void openImageIntent() {
    // Determine Uri of camera image to save.
    final File root =
        new File(
            Environment.getExternalStorageDirectory() + File.separator + getString(
                R.string.app_name) + File.separator);
    root.mkdir();
    final String fname = "img_" + System.currentTimeMillis() + ".jpg";
    final File sdImageMainDirectory = new File(root, fname);
    outputFileUri = Uri.fromFile(sdImageMainDirectory);

    // Camera.
    final List<Intent> cameraIntents = new ArrayList<Intent>();
    final Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
    final PackageManager packageManager = requireContext().getPackageManager();
    final List<ResolveInfo> listCam = packageManager.queryIntentActivities(captureIntent, 0);
    for (ResolveInfo res : listCam) {
      final String packageName = res.activityInfo.packageName;
      final Intent intent = new Intent(captureIntent);
      intent.setComponent(new ComponentName(res.activityInfo.packageName, res.activityInfo.name));
      intent.setPackage(packageName);
      intent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
      cameraIntents.add(intent);
    }

    //FileSystem
    final Intent galleryIntent = new Intent();
    galleryIntent.setType("image/");
    galleryIntent.setAction(Intent.ACTION_PICK);

    // Chooser of filesystem options.
    final Intent chooserIntent = Intent.createChooser(galleryIntent,
        getString(R.string.prompt_select_image_source));
    // Add the camera options.
    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, cameraIntents.toArray(new Parcelable[]{}));
    startActivityForResult(chooserIntent, CAMERA_CAPTURE_IMAGE_REQUEST_CODE);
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
  public void onDestroyView() {
    super.onDestroyView();
  }

  @Override
  public void onDestroy() {
    if (adsUtil != null) {
      adsUtil.destroy();
    }
    super.onDestroy();
  }

  @Override
  public void onPermissionsGranted(final int requestCode, @NonNull final List<String> perms) {
    openImageIntent();
  }

  @Override
  public void onPermissionsDenied(final int requestCode, @NonNull final List<String> perms) {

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
    binding.setUser(user);
    userViewModel.update(user);
  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {
    Utils.makeSnackBar(binding.getRoot(), what);
  }
}