package com.zhaoqing.tourism.security;

import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.repository.SysUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentUser {

    private final SysUserRepository userRepository;

    public CurrentUser(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<SysUser> get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        return userRepository.findByUsername(auth.getName());
    }

    public SysUser require() {
        return get().orElseThrow(() -> new IllegalStateException("请先登录"));
    }
}
