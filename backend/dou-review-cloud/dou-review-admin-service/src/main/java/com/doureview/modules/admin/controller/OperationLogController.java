package com.doureview.modules.admin.controller;

import com.doureview.common.api.PageVO;
import com.doureview.common.api.Result;
import com.doureview.modules.admin.dto.OperationLogQueryDTO;
import com.doureview.modules.admin.service.AdminLogService;
import com.doureview.modules.admin.vo.OperationLogVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/logs")
public class OperationLogController {

    private final AdminLogService adminLogService;

    public OperationLogController(AdminLogService adminLogService) {
        this.adminLogService = adminLogService;
    }

    @GetMapping("/operations")
    public Result<PageVO<OperationLogVO>> queryOperationLogs(@ModelAttribute OperationLogQueryDTO dto) {
        return Result.success(adminLogService.queryOperationLogs(dto));
    }
}
