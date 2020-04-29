package com.blongho.householdexpenses.model;

import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.ImageView;
import androidx.annotation.DrawableRes;
import androidx.databinding.BaseObservable;
import androidx.databinding.BindingAdapter;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/*
 * A user creates a Shopping List.
 * The following are unique for each user
 * - username
 * - email
 * - phone number
 */
@Entity(
    tableName = "users",
    indices = {
        @Index(value = "id", unique = true),
        @Index(value = "username", unique = true),
        @Index(value = "email", unique = true),
        @Index(value = "phoneNumber", unique = true)
    })
public class User extends BaseObservable {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private String username;
  private String email;
  private String password;
  private String phoneNumber;
  private String name;
  private String imageUrl;
  @DrawableRes
  private int drawable;

  /**
   * A User with all its attributes
   *
   * @param username The user name of the user
   * @param email The Email
   * @param password The password
   * @param phoneNumber The phone number
   * @param name The name
   * @param imageUrl The Image url - path to the image
   */
  @Ignore
  public User(final String username, final String email, final String password,
      final String phoneNumber,
      final String name, final String imageUrl) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.phoneNumber = phoneNumber;
    this.name = name;
    this.imageUrl = imageUrl;
  }

  @Ignore
  public User(final String username, final String email, final String phoneNumber,
      final String imageUrl) {
    this(username, email, "", phoneNumber, "", imageUrl);
  }

  /**
   * Instantiate a user with username, email and password
   *
   * @param username The username
   * @param email email
   * @param password password
   */
  @Ignore
  public User(final String username, final String email, final String password) {
    this(username, email, password, "+123456789", "anonymous", "");
  }

  @Ignore
  public User(final String username, final String email) {
    this(username, email, "password", "+123456789", "anonymous", "");
  }

  public User() {
    this("username", "email@example.com", "anonymous", "+123456789", "password", "");
  }

  public long getId() {
    return id;
  }

  public void setId(final long id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(final String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(final String email) {
    this.email = email;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getPhoneNumber() {
    return phoneNumber;
  }

  public void setPhoneNumber(final String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(final String password) {
    this.password = password;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(final String imageUrl) {
    this.imageUrl = imageUrl;
  }

  @Override
  public String toString() {
    final StringBuffer sb = new StringBuffer("User{");
    sb.append("id=").append(id);
    sb.append(", username='").append(username).append('\'');
    sb.append(", email='").append(email).append('\'');
    sb.append(", password='").append(password).append('\'');
    sb.append(", phoneNumber='").append(phoneNumber).append('\'');
    sb.append(", name='").append(name).append('\'');
    sb.append(", imageUrl='").append(imageUrl).append('\'');
    sb.append('}');
    return sb.toString();
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    final User user = (User) o;

    if (!username.equals(user.username)) {
      return false;
    }
    if (email != null ? !email.equals(user.email) : user.email != null) {
      return false;
    }
    return phoneNumber.equals(user.phoneNumber);
  }

  @Override
  public int hashCode() {
    int result = username.hashCode();
    result = 31 * result + (email != null ? email.hashCode() : 0);
    result = 31 * result + phoneNumber.hashCode();
    return result;
  }

  public int getDrawable() {
    return drawable;
  }

  public void setDrawable(final int drawable) {
    this.drawable = drawable;
  }

  @BindingAdapter("android:src")
  public static void setImageUri(ImageView view, String imageUri) {
    if (imageUri == null) {
      view.setImageURI(null);
    } else {
      view.setImageURI(Uri.parse(imageUri));
    }
  }

  @BindingAdapter("android:src")
  public static void setImageUri(ImageView view, Uri imageUri) {
    view.setImageURI(imageUri);
  }

  @BindingAdapter("android:src")
  public static void setImageDrawable(ImageView view, Drawable drawable) {
    view.setImageDrawable(drawable);
  }

  @BindingAdapter("android:src")
  public static void setImageResource(ImageView imageView, int resource){
    imageView.setImageResource(resource);
  }
}