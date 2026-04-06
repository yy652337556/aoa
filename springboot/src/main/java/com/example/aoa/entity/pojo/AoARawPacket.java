package com.example.aoa.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 原始 AoA 请求数据表实体
 */
@Data
public class AoARawPacket {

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
     * 信号频率（Hz）
     */
    private Double channelFreqHz;

    /**
     * 天线数量
     */
    private Integer antennaCount;

    /**
     * 阵列类型：ULA / UCA
     */
    private String arrayType;

    /**
     * ULA 天线间距（米）
     */
    private Double antennaSpacingM;

    /**
     * UCA 半径（米）
     */
    private Double radiusM;

    /**
     * 原始请求 JSON
     */
    private String rawJson;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}