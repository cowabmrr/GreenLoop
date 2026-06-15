package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.UserDao;
import com.ouchi.packaging.exception.ValidationException;
import com.ouchi.packaging.model.AppUser;
import com.ouchi.packaging.util.HashUtil;
import com.ouchi.packaging.util.ValidationUtil;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public Optional<AppUser> login(String username, String password) {
        ValidationUtil.requireNotBlank(username, "Username");
        ValidationUtil.requireNotBlank(password, "Password");
        return userDao.authenticate(username.trim(), HashUtil.sha256(password));
    }

    public AppUser loginRequired(String username, String password) {
        return login(username, password)
                .orElseThrow(() -> new ValidationException("Invalid username or password."));
    }
}
