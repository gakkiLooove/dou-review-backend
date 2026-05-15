package com.doureview.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.doureview.common.api.PageVO;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.modules.admin.dto.UpdateUserStatusDTO;
import com.doureview.modules.admin.dto.UserQueryDTO;
import com.doureview.modules.admin.service.AdminUserService;
import com.doureview.modules.admin.vo.UserAdminVO;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private final SysUserMapper sysUserMapper;

    public AdminUserServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public PageVO<UserAdminVO> queryUsers(UserQueryDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getId);
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(query -> query
                    .like(SysUser::getMobile, dto.getKeyword().trim())
                    .or()
                    .like(SysUser::getNickname, dto.getKeyword().trim()));
        }
        if (StringUtils.hasText(dto.getRoleCode())) {
            wrapper.eq(SysUser::getRoleCode, dto.getRoleCode().trim());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, dto.getStatus());
        }
        Page<SysUser> page = sysUserMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        List<UserAdminVO> records = page.getRecords().stream()
                .map(user -> new UserAdminVO(user.getId(), user.getMobile(), user.getNickname(), user.getRoleCode(), user.getStatus()))
                .toList();
        return new PageVO<>(page.getTotal(), records);
    }

    @Override
    public void updateUserStatus(Long userId, UpdateUserStatusDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "User not found");
        }
        user.setStatus(dto.getStatus());
        sysUserMapper.updateById(user);
    }

    private long safePageNo(Integer pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
