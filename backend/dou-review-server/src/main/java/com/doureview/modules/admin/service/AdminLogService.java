package com.doureview.modules.admin.service;

import com.doureview.common.api.PageVO;
import com.doureview.modules.admin.dto.OperationLogQueryDTO;
import com.doureview.modules.admin.vo.OperationLogVO;

public interface AdminLogService {

    PageVO<OperationLogVO> queryOperationLogs(OperationLogQueryDTO dto);
}
