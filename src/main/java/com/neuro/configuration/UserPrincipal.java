package com.neuro.configuration;

import java.security.Principal;

public class UserPrincipal implements Principal {

    private final  String userName;

    public UserPrincipal(String name) {
        this.userName = name;
    }

    @Override
    public String getName() {
        return userName;
    }

}
