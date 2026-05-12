package com.doureview.modules.admin.service;

import com.doureview.modules.admin.dto.CreateRoleDTO;
import com.doureview.modules.admin.dto.UpdateDataScopeDTO;
import com.doureview.modules.admin.dto.UpdateRolePermissionsDTO;
import com.doureview.modules.admin.vo.PermissionVO;
import com.doureview.modules.admin.vo.RolePermissionVO;

import java.util.List;

public interface AdminPermissionService {

    List<RolePermissionVO> queryRoles();

    List<PermissionVO> queryPermissions();

    RolePermissionVO createRole(CreateRoleDTO dto);

    void updateRolePermissions(Long roleId, UpdateRolePermissionsDTO dto);

    void updateDataScope(Long roleId, UpdateDataScopeDTO dto);
}
