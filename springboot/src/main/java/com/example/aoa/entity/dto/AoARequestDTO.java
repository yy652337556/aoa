package com.example.aoa.entity.dto;

import com.example.aoa.enums.ArrayType;
import lombok.Data;

import java.util.List;

/**
 * AoA 计算请求对象
 * 表示一次完整 CTE 数据包及阵列信息
 */
@Data
public class AoARequestDTO {

    /**
     * 数据包编号
     * 用于日志、调试、后续入库
     */
    private String packetId;

    /**
     * 时间戳（毫秒）
     * 用于后续画曲线、滤波、轨迹分析
     */
    private Long timestampMs;

    /**
     * 蓝牙信号频率（Hz）
     * 用于计算波长 lambda = c / f
     */
    private Double channelFreqHz;

    /**
     * 天线总数量
     * 用于校验数据完整性
     */
    private Integer antennaCount;

    /**
     * 阵列类型
     * 当前基础版只支持 ULA
     */
    private ArrayType arrayType;

    /**
     * ULA 相邻天线间距 d（单位：米）
     * 仅在线阵情况下必填
     */
    private Double antennaSpacingM;

    /**
     * UCA 半径 r（单位：米）
     * 当前基础版暂不使用
     */
    private Double radiusM;

    /**
     * 每根天线的 IQ 数据集合
     */
    private List<AntennaIQDTO> antennaIQs;
}