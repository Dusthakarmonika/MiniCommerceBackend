package com.dusthakarmonika.minicommerce.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity 
public class Users {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
private String userName;
private String password;
private String email;

public Users(String userName, String password, String email) {
    this.userName = userName;
    this.password = password;
    this.email = email;
}

public Users() {

}

  public String getUserName() {
    return userName;
  }
  public void setUsername(String userName) {
    this.userName = userName;
  }
  public String getPassword() {
    return password;
  }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

}
