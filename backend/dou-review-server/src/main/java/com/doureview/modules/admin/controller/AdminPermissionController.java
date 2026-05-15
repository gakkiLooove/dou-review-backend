package com.doureview.modules.admin.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.admin.dto.CreateRoleDTO;
import com.doureview.modules.admin.dto.UpdateDataScopeDTO;
import com.doureview.modules.admin.dto.UpdateRolePermissionsDTO;
import com.doureview.modules.admin.service.AdminPermissionService;
import com.doureview.modules.admin.vo.PermissionVO;
import com.doureview.modules.admin.vo.RolePermissionVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/permissions")
public class AdminPermissionController {

    private final AdminPermissionService adminPermissionService;

    public AdminPermissionController(AdminPermissionService adminPermissionService) {
        this.adminPermissionService = adminPermissionService;
    }

    @GetMapping("/roles")
    public Result<List<RolePermissionVO>> queryRoles() {
        return Result.success(adminPermissionService.queryRoles());
    }

    @GetMapping
    public Result<List<PermissionVO>> queryPermissions() {
        return Result.success(adminPermissionService.queryPermissions());
    }

    @PostMapping("/roles")
    public Result<RolePermissionVO> createRole(@Valid @RequestBody CreateRoleDTO dto) {
        return Result.success(adminPermissionService.createRole(dto));
    }

    @PutMapping("/roles/{roleId}/permissions")
    public Result<Void> updateRolePermissions(@PathVariable("roleId") Long roleId, @Valid @RequestBody UpdateRolePermissionsDTO dto) {
        adminPermissionService.updateRolePermissions(roleId, dto);
        return Result.success(null);
    }

    @PutMapping("/roles/{roleId}/data-scope")
    public Result<Void> updateDataScope(@PathVariable("roleId") Long roleId, @Valid @RequestBody UpdateDataScopeDTO dto) {
        adminPermissionService.updateDataScope(roleId, dto);
        return Result.success(null);
    }
}
