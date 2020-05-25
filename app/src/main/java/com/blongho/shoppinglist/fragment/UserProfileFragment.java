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
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.blongho.shoppinglist.App;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.databinding.LayoutFragmentUserProfileBinding;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils.EncodeImage;
import com.blongho.shoppinglist.util.AppUtils.LoadImageFromBitmapAsync;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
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
public class UserProfileFragment extends Fragment implements EasyPermissions.PermissionCallbacks {

  private static final String TAG = "UserProfileFragment";
  private static final int CAMERA_CAPTURE_IMAGE_REQUEST_CODE = 100;
  private static final int RC_CAMERA_AND_LOCATION = 101;
  private LayoutFragmentUserProfileBinding binding;
  private UserViewModel userViewModel;
  private Uri outputFileUri;
  private ImageView imageView;

  public UserProfileFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    AppLogger.info(TAG, "onCreate: ");
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentUserProfileBinding.inflate(inflater, container, false);
    AppLogger.info(TAG, "onCreateView: ");
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    AppLogger.info(TAG, "onActivityCreated: ");
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      App.PREFERENCE.updateString(PreferenceUtil.CURRENT_USER_NAME, user.getUsername());
      App.PREFERENCE.updateLong(PreferenceUtil.CURRENT_USER_ID, user.getId());
      /*
      if (user != null) {
        if (user.getUsername().equalsIgnoreCase("username")) {
          Navigation.findNavController(requireView())
              .navigate(R.id.action_global_navigation_auth);
        }
        AppLogger.info(TAG, "onChanged: Current user " + user);
        binding.setUser(user);
        //userViewModel.setCurrentUser(user);
      }

       */
      AppLogger.info(TAG, "onChanged: Current user " + user);
      binding.setUser(user);
      userViewModel.setCurrentUser(user);
    });
    binding.setLifecycleOwner(requireActivity());

    binding.layoutUserProfile.userProfileButtonSave.setOnClickListener(v -> {
          userViewModel.update(binding.getUser());
          Navigation.findNavController(v).navigateUp();
          userViewModel.setCurrentUser(binding.getUser());
        }
    );
    imageView = binding.layoutUserProfile.userProfileImage;

    new LoadImageFromBitmapAsync().execute(imageView);

    imageView.setOnClickListener(v -> getPicture());
  }

  private void openImageIntent() {

    // Determine Uri of camera image to save.
    final File root =
        new File(
            Environment.getExternalStorageDirectory() + File.separator + "shl" + File.separator);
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
    final Intent chooserIntent = Intent.createChooser(galleryIntent, "Select Source");
    // Add the camera options.
    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, cameraIntents.toArray(new Parcelable[]{}));
    startActivityForResult(chooserIntent, CAMERA_CAPTURE_IMAGE_REQUEST_CODE);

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
          imageView.setImageBitmap(bitmap);
          persistImage(selectedImageUri.getPath());
          //AppUtils.saveBitmap(bitmap);
          //Glide.with(this).load(bitmap).into(binding.layoutUserProfile.userProfileImage);
        } else {
          selectedImageUri = data == null ? null : data.getData();
          Log.d("ImageURI", selectedImageUri.getLastPathSegment());
          // /Bitmap factory
          BitmapFactory.Options options = new BitmapFactory.Options();
          // downsizing image as it throws OutOfMemory Exception for larger
          // images
          options.inSampleSize = 8;
          try {//Using Input Stream to get uri did the trick
            InputStream input =
                requireContext().getContentResolver().openInputStream(selectedImageUri);
            final Bitmap bitmap = BitmapFactory.decodeStream(input);
            imageView.setImageBitmap(bitmap);
            persistImage(selectedImageUri.getPath());
            //Glide.with(this).load(bitmap).into(binding.layoutUserProfile.userProfileImage);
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


  @Override
  public void onPermissionsGranted(final int requestCode, @NonNull final List<String> perms) {
    openImageIntent();
  }

  @Override
  public void onPermissionsDenied(final int requestCode, @NonNull final List<String> perms) {

  }

  private void persistImage(final String image) {

    Data.Builder data = new Data.Builder();
    data.putString(EncodeImage.IMAGE_URL, image);
    OneTimeWorkRequest saveImage = new OneTimeWorkRequest.Builder(EncodeImage.class)
        .setInputData(data.build())
        .addTag("SaveImageToPreference")
        .build();

    WorkManager.getInstance(requireContext()).enqueue(saveImage);
  }

}