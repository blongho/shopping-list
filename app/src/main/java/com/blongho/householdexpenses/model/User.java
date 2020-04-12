package com.blongho.householdexpenses.model;

import androidx.databinding.BaseObservable;
import androidx.room.ColumnInfo;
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
        @Index(value = "uid", unique = true),
        @Index(value = "username", unique = true),
        @Index(value = "email", unique = true),
        @Index(value = "phoneNumber", unique = true)
    })
public class User extends BaseObservable {

  @PrimaryKey(autoGenerate = true)
  @ColumnInfo(name = "uid")
  private long id;
  private String username;
  private String email;
  private String name;
  private String phoneNumber;
  private String password;
  private String imageUrl;

  @Ignore
  public User(final String username, final String email, final String name,
      final String phoneNumber,
      final String password, final String imageUrl) {
    this.username = username;
    this.email = email;
    this.name = name;
    this.phoneNumber = phoneNumber;
    this.password = password;
    this.imageUrl = imageUrl;
  }

  @Ignore
  public User(final String username, final String email, final String password) {
    this(username, email, "anonymous", "+123456789", password, "");
  }

  @Ignore
  public User(final String username, final String email) {
    this(username, "email@example.com", "password", email, "+123456789", "");
  }

  public User() {
    this("user", "email@example.com", "anonymous", "+123456789", "password", "");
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
    sb.append("username='").append(username).append('\'');
    sb.append(", email='").append(email).append('\'');
    sb.append(", name='").append(name).append('\'');
    sb.append(", phoneNumber='").append(phoneNumber).append('\'');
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
}