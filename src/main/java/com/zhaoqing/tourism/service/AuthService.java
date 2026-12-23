package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.dto.RegisterForm;
import com.zhaoqing.tourism.entity.SysRole;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.repository.SysRoleRepository;
import com.zhaoqing.tourism.repository.SysUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(SysUserRepository userRepository, SysRoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public SysUser register(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("该用户名已被注册，请更换后重试");
        }
        if (form.getEmail() != null && !form.getEmail().isBlank()
                && userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("该邮箱已被注册");
        }
        SysRole touristRole = roleRepository.findByCode("TOURIST")
                .orElseThrow(() -> new IllegalStateException("系统角色初始化失败"));

        SysUser user = new SysUser();
        user.setUsername(form.getUsername().trim());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRealName(form.getRealName().trim());
        user.setEmail(form.getEmail() == null || form.getEmail().isBlank() ? null : form.getEmail().trim());
        user.setPhone(form.getPhone() == null || form.getPhone().isBlank() ? null : form.getPhone().trim());
        user.setAvatar("/images/avatar-tourist.svg");
        user.setBio("新注册的肇庆文旅游客");
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setRoles(List.of(touristRole));
        return userRepository.save(user);
    }
}
