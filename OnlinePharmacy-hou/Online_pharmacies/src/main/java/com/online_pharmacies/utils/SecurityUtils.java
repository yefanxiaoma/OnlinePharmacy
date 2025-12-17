package com.online_pharmacies.utils;

import com.online_pharmacies.entity.userDomain.User;
import com.online_pharmacies.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * @author Wang
 */
@Component
public class SecurityUtils {

    @Autowired
    private UserService userService;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {

            return (User) principal;
        } else {
            return userService.getByUserno(principal.toString());
        }
    }
}