package models;

import enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class User {
    public Long id;
    public String username;
    public String password;
    public String email;
    public String fullName;
    public String address;
    public String phone;
    public UserRole role;

    public User() {

    }
}
