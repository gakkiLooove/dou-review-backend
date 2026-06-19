package com.doureview.modules.admin.service;

import com.doureview.common.api.PageVO;
import com.doureview.modules.admin.dto.UpdateUserStatusDTO;
import com.doureview.modules.admin.dto.UserQueryDTO;
import com.doureview.modules.admin.vo.UserAdminVO;

public interface AdminUserService {

    PageVO<UserAdminVO> queryUsers(UserQueryDTO dto);

    void updateUserStatus(Long userId, UpdateUserStatusDTO dto);
}
