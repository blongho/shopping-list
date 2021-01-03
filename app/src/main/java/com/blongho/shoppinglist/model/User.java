package com.blongho.shoppinglist.model;

import androidx.annotation.IntegerRes;
import androidx.databinding.BaseObservable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.google.firebase.database.Exclude;
import com.google.firebase.encoders.annotations.Encodable;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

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
  @IntegerRes
  @Exclude
  private int drawable;

  @Ignore
  private String uid;

  @Ignore
  public User(final String username, final String email, final String phoneNumber,
      final String imageUrl) {
    this(username, email, "", phoneNumber, "", imageUrl);
  }

  /**
   * A User with all its attributes
   *
   * @param username    The user name of the user
   * @param email       The Email
   * @param password    The password
   * @param phoneNumber The phone number
   * @param name        The name
   * @param imageUrl    The Image url - path to the image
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
    uid = "";
  }

  /**
   * Instantiate a user with username, email and password
   *
   * @param username The username
   * @param email    email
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

  public String getUid() {
    return uid;
  }

  public void setUid(final String uid) {
    this.uid = uid;
  }

  @Override
  public int hashCode() {
    int result = username.hashCode();
    result = 31 * result + (email != null ? email.hashCode() : 0);
    result = 31 * result + phoneNumber.hashCode();
    return result;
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

  @NotNull
  @Override
  public String toString() {
    return "User{" +
        "id=" + id +
        ", username='" + username + '\'' +
        ", email='" + email + '\'' +
        ", phoneNumber='" + phoneNumber + '\'' +
        ", name='" + name + '\'' +
        ", imageUrl='" + imageUrl + '\'' +
        ", drawable=" + drawable +
        ", uid='" + uid + '\'' +
        '}';
  }

  @IntegerRes
  public int getDrawable() {
    return drawable;
  }

  public void setDrawable(@IntegerRes final int drawable) {
    this.drawable = drawable;
  }

  @Encodable.Ignore
  @Ignore
  @Exclude
  public Map<String, Object> toHashMap() {
    final Map<String, Object> map = new HashMap<>();
    map.put("username", username);
    map.put("id", id);
    map.put("email", email);
    map.put("image", imageUrl);
    map.put("name", name);
    map.put("phone", phoneNumber);
    return map;
  }

}