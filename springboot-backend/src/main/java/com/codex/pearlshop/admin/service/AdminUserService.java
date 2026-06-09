package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import com.codex.pearlshop.shop.support.PageWindow;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService {

    private final UserMapper userMapper;

    public AdminUserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        PageWindow window = PageWindow.of(pageNum, pageSize);
        String normalizedKeyword = ShopFormatSupport.emptyToNull(keyword);
        long total = userMapper.countAll(normalizedKeyword);
        return new PageResponse<>(
                total,
                window.pageNum(),
                window.pageSize(),
                userMapper.findPage(normalizedKeyword, window.offset(), window.pageSize()).stream()
                        .map(item -> new AdminModels.UserPageItemVO(
                                item.getId(),
                                item.getNickname(),
                                item.getPhone(),
                                item.getOrderCount(),
                                item.getLevel(),
                                item.getCity()
                        ))
                        .toList()
        );
    }
}
