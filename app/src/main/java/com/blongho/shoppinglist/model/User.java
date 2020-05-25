package com.blongho.shoppinglist.model;

import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import androidx.annotation.DrawableRes;
import androidx.databinding.BaseObservable;
import androidx.databinding.BindingAdapter;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.bumptech.glide.Glide;
import java.io.Serializable;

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
public class User extends BaseObservable implements Serializable {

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
    this(username, email, password, "", "anonymous", "");
  }

  @Ignore
  public User(final String username, final String email) {
    this(username, email, "", "", "anonymous", "");
  }

  public User() {
    this("username", "email@example.com", "", "", "anonymous", "");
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
  public void setImageFromDrawable(ImageView view, final Drawable drawable) {
    Glide.with(view.getContext()).load(drawable).into(view);
  }

  @BindingAdapter("android:src")
  public void setImageFromUri(ImageView view, final String imageUrl) {
    Glide.with(view.getContext()).load(imageUrl).into(view);
  }

  @BindingAdapter("android:src")
  public void setImageFromRes(ImageView view, @DrawableRes int res) {
    Glide.with(view.getContext()).load(res).into(view);
  }
}