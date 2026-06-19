package com.doureview.modules.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("movie")
public class Movie {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    @TableField("original_title")
    private String originalTitle;

    @TableField("original_language")
    private String originalLanguage;

    private String summary;

    @TableField("poster_path")
    private String posterPath;

    @TableField("backdrop_path")
    private String backdropPath;

    @TableField("release_date")
    private LocalDate releaseDate;

    @TableField("duration_minutes")
    private Integer durationMinutes;

    private Double score;

    @TableField("vote_count")
    private Long voteCount;

    private Double popularity;

    @TableField("source_rank")
    private Integer sourceRank;

    private Integer status;

    @TableField("source_provider")
    private String sourceProvider;

    @TableField("source_id")
    private String sourceId;

    @TableField("source_url")
    private String sourceUrl;

    @TableField("imported_at")
    private LocalDateTime importedAt;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("is_deleted")
    private Integer isDeleted;
}
