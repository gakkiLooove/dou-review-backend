package com.doureview.modules.admin.controller;

import com.doureview.common.api.PageVO;
import com.doureview.common.api.Result;
import com.doureview.modules.admin.dto.UpdateUserStatusDTO;
import com.doureview.modules.admin.dto.UserQueryDTO;
import com.doureview.modules.admin.service.AdminUserService;
import com.doureview.modules.admin.vo.UserAdminVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
public class UserManageController {

    private final AdminUserService adminUserService;

    public UserManageController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public Result<PageVO<UserAdminVO>> queryUsers(@ModelAttribute UserQueryDTO dto) {
        return Result.success(adminUserService.queryUsers(dto));
    }

    @PutMapping("/{userId}/status")
    public Result<Void> updateUserStatus(@PathVariable("userId") Long userId, @Valid @RequestBody UpdateUserStatusDTO dto) {
        adminUserService.updateUserStatus(userId, dto);
        return Result.success(null);
    }
}
