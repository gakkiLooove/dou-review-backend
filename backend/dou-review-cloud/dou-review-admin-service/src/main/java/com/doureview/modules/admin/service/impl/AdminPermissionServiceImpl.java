package com.doureview.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.modules.admin.dto.CreateRoleDTO;
import com.doureview.modules.admin.dto.UpdateDataScopeDTO;
import com.doureview.modules.admin.dto.UpdateRolePermissionsDTO;
import com.doureview.modules.admin.entity.SysDataScope;
import com.doureview.modules.admin.entity.SysPermission;
import com.doureview.modules.admin.entity.SysRole;
import com.doureview.modules.admin.entity.SysRolePermission;
import com.doureview.modules.admin.mapper.SysDataScopeMapper;
import com.doureview.modules.admin.mapper.SysPermissionMapper;
import com.doureview.modules.admin.mapper.SysRoleMapper;
import com.doureview.modules.admin.mapper.SysRolePermissionMapper;
import com.doureview.modules.admin.service.AdminPermissionService;
import com.doureview.modules.admin.vo.PermissionVO;
import com.doureview.modules.admin.vo.RolePermissionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminPermissionServiceImpl implements AdminPermissionService {

    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysDataScopeMapper sysDataScopeMapper;

    public AdminPermissionServiceImpl(SysRoleMapper sysRoleMapper,
                                      SysPermissionMapper sysPermissionMapper,
                                      SysRolePermissionMapper sysRolePermissionMapper,
                                      SysDataScopeMapper sysDataScopeMapper) {
        this.sysRoleMapper = sysRoleMapper;
        this.sysPermissionMapper = sysPermissionMapper;
        this.sysRolePermissionMapper = sysRolePermissionMapper;
        this.sysDataScopeMapper = sysDataScopeMapper;
    }

    @Override
    public List<RolePermissionVO> queryRoles() {
        List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
        if (roles.isEmpty()) {
            return List.of();
        }

        List<Long> roleIds = roles.stream().map(SysRole::getId).toList();
        List<SysRolePermission> allRolePermissions = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds)
        );
        List<SysDataScope> allDataScopes = sysDataScopeMapper.selectList(
                new LambdaQueryWrapper<SysDataScope>().in(SysDataScope::getRoleId, roleIds)
        );

        Set<Long> permissionIds = allRolePermissions.stream().map(SysRolePermission::getPermissionId).collect(Collectors.toSet());
        Map<Long, SysPermission> permissionMap;
        if (permissionIds.isEmpty()) {
            permissionMap = Map.of();
        } else {
            permissionMap = sysPermissionMapper.selectBatchIds(permissionIds).stream()
                    .collect(Collectors.toMap(SysPermission::getId, Function.identity()));
        }

        Map<Long, List<SysRolePermission>> rolePermissionMap = allRolePermissions.stream()
                .collect(Collectors.groupingBy(SysRolePermission::getRoleId));
        Map<Long, SysDataScope> roleScopeMap = allDataScopes.stream()
                .collect(Collectors.toMap(SysDataScope::getRoleId, Function.identity(), (a, b) -> a));

        List<RolePermissionVO> result = new ArrayList<>();
        for (SysRole role : roles) {
            RolePermissionVO vo = new RolePermissionVO();
            vo.setRoleId(role.getId());
            vo.setRoleCode(role.getRoleCode());
            vo.setRoleName(role.getRoleName());

            SysDataScope scope = roleScopeMap.get(role.getId());
            vo.setScopeType(scope == null ? "SELF" : scope.getScopeType());
            vo.setScopeValue(scope == null ? null : scope.getScopeValue());

            List<String> permissionCodes = rolePermissionMap.getOrDefault(role.getId(), List.of()).stream()
                    .map(rel -> permissionMap.get(rel.getPermissionId()))
                    .filter(p -> p != null)
                    .map(SysPermission::getPermissionCode)
                    .toList();
            vo.setPermissionCodes(permissionCodes);
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<PermissionVO> queryPermissions() {
        List<SysPermission> permissions = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>().orderByAsc(SysPermission::getId));
        return permissions.stream().map(item -> {
            PermissionVO vo = new PermissionVO();
            vo.setId(item.getId());
            vo.setPermissionCode(item.getPermissionCode());
            vo.setPermissionName(item.getPermissionName());
            vo.setPermissionType(item.getPermissionType());
            return vo;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RolePermissionVO createRole(CreateRoleDTO dto) {
        Long duplicated = sysRoleMapper.selectCount(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, dto.getRoleCode()));
        if (duplicated != null && duplicated > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Role code already exists");
        }

        SysRole role = new SysRole();
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        sysRoleMapper.insert(role);

        SysDataScope scope = new SysDataScope();
        scope.setRoleId(role.getId());
        scope.setScopeType("SELF");
        scope.setScopeValue(null);
        sysDataScopeMapper.insert(scope);

        RolePermissionVO vo = new RolePermissionVO();
        vo.setRoleId(role.getId());
        vo.setRoleCode(role.getRoleCode());
        vo.setRoleName(role.getRoleName());
        vo.setScopeType("SELF");
        vo.setScopeValue(null);
        vo.setPermissionCodes(List.of());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRolePermissions(Long roleId, UpdateRolePermissionsDTO dto) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Role not found");
        }

        List<SysPermission> permissions = sysPermissionMapper.selectList(
                new LambdaQueryWrapper<SysPermission>().in(SysPermission::getPermissionCode, dto.getPermissionCodes())
        );
        if (permissions.size() != dto.getPermissionCodes().size()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Some permission codes are invalid");
        }

        sysRolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, roleId));
        for (SysPermission permission : permissions) {
            SysRolePermission rel = new SysRolePermission();
            rel.setRoleId(roleId);
            rel.setPermissionId(permission.getId());
            sysRolePermissionMapper.insert(rel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDataScope(Long roleId, UpdateDataScopeDTO dto) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Role not found");
        }

        SysDataScope scope = sysDataScopeMapper.selectOne(new LambdaQueryWrapper<SysDataScope>().eq(SysDataScope::getRoleId, roleId));
        if (scope == null) {
            scope = new SysDataScope();
            scope.setRoleId(roleId);
            scope.setScopeType(dto.getScopeType());
            scope.setScopeValue(dto.getScopeValue());
            sysDataScopeMapper.insert(scope);
            return;
        }

        scope.setScopeType(dto.getScopeType());
        scope.setScopeValue(dto.getScopeValue());
        sysDataScopeMapper.updateById(scope);
    }
}
