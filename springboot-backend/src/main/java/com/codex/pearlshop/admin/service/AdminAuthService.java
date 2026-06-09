package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.auth.AdminAuthTokenService;
import com.codex.pearlshop.admin.auth.AdminPasswordService;
import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.AdminEntity;
import com.codex.pearlshop.persistence.mapper.AdminMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminAuthService {

    private final AdminMapper adminMapper;
    private final AdminAuthTokenService adminAuthTokenService;
    private final AdminPasswordService adminPasswordService;

    public AdminAuthService(AdminMapper adminMapper,
                            AdminAuthTokenService adminAuthTokenService,
                            AdminPasswordService adminPasswordService) {
        this.adminMapper = adminMapper;
        this.adminAuthTokenService = adminAuthTokenService;
        this.adminPasswordService = adminPasswordService;
    }

    public AdminModels.LoginVO login(AdminModels.LoginRequest request) {
        AdminEntity admin = adminMapper.findByUsername(request.username());
        if (admin == null) {
            throw new BusinessException("账号不存在");
        }
        if (!adminPasswordService.matches(request.password(), admin.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (!Integer.valueOf(1).equals(admin.getStatus())) {
            throw new BusinessException("账号已停用");
        }
        if (adminPasswordService.needsUpgrade(admin.getPassword())) {
            adminMapper.updatePassword(admin.getId(), adminPasswordService.encode(request.password()));
        }
        String token = adminAuthTokenService.generateToken(admin.getId(), admin.getUsername(), admin.getRoleCode());
        return new AdminModels.LoginVO(token, admin.getUsername(), List.of(admin.getRoleCode()));
    }
}
