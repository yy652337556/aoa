package com.example.aoa.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AoA 角度计算结果表实体
 */
@Data
public class AoAAngleResult {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 数据包编号
     */
    private String packetId;

    /**
     * 时间戳（毫秒）
     */
    private Long timestampMs;

    /**
     * 角度（度）
     */
    private Double angleDeg;

    /**
     * 角度（弧度）
     */
    private Double angleRad;

    /**
     * 拟合误差
     */
    private Double fitRmse;

    /**
     * 置信度
     */
    private Double confidence;

    /**
     * 算法类型
     */
    private String algorithmType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}