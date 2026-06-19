package com.doureview.modules.moderation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("content_report")
public class ContentReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("target_type")
    private String targetType;

    @TableField("target_id")
    private Long targetId;

    @TableField("reporter_id")
    private Long reporterId;

    private String reason;
    private String evidence;
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("is_deleted")
    private Integer isDeleted;
}
