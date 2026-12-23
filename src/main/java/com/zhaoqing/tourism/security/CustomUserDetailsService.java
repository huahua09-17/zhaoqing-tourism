package com.zhaoqing.tourism.security;

import com.zhaoqing.tourism.entity.SysPermission;
import com.zhaoqing.tourism.entity.SysRole;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.repository.SysUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于数据库 RBAC 模型的用户详情服务：
 * 将用户的角色（ROLE_前缀）与细粒度权限点一并装载为 Spring Security 权限。
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserRepository userRepository;

    public CustomUserDetailsService(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在：" + username));

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (user.getRoles() != null) {
            for (SysRole role : user.getRoles()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
                if (role.getPermissions() != null) {
                    for (SysPermission permission : role.getPermissions()) {
                        authorities.add(new SimpleGrantedAuthority(permission.getCode()));
                    }
                }
            }
        }
        return new User(user.getUsername(), user.getPassword(),
                "ACTIVE".equals(user.getStatus()), true, true, true, authorities);
    }
}
