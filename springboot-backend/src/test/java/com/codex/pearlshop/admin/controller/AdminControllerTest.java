package com.codex.pearlshop.admin.controller;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.admin.service.AdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private AdminService adminService;

    @InjectMocks
    private AdminController adminController;

    @Test
    void listCategoriesDelegatesToAdminService() {
        List<AdminModels.CategoryVO> categories = List.of(
                new AdminModels.CategoryVO("must", "必选商品", "适合先补库存的分类"),
                new AdminModels.CategoryVO("gift", "赠品", "搭配订单一起发货")
        );
        when(adminService.listCategories()).thenReturn(categories);

        assertEquals(categories, adminController.listCategories().data());
    }
}
