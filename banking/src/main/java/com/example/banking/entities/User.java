package com.example.banking.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private Role role;

    public enum Role {
        ADMIN,
        USER
    }


}
