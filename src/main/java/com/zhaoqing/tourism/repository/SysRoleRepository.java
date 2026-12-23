package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysRoleRepository extends JpaRepository<SysRole, Long> {
    Optional<SysRole> findByCode(String code);
    List<SysRole> findByCodeIn(List<String> codes);
}
