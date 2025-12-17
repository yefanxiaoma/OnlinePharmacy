package com.online_pharmacies.service;

import com.online_pharmacies.entity.userDomain.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author Wang
 */
@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 假设UserRepository有findByUserno方法
        User user = userService.getByUserno(username);
        if (user==null){
            log.error("用户不存在: {}", username);
        }
        // 构建权限列表（根据你的业务逻辑）
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRoleId())
        );

        // 返回Spring Security的UserDetails对象
        return new org.springframework.security.core.userdetails.User(
                user.getUserno(),
                user.getPassword(),  // 确保密码是加密的
                true,                // enabled - 账户是否启用
                true,                // accountNonExpired - 账户是否未过期
                true,                // credentialsNonExpired - 凭证是否未过期
                true,                // accountNonLocked - 账户是否未锁定
                authorities
        );
    }
}