package com.example.aoa.entity.vo;

import lombok.Data;

import java.util.List;

/**
 * AoA 方向估计返回对象
 */
@Data
public class AoAResponseVO {

    /**
     * 对应输入的数据包编号
     */
    private String packetId;

    /**
     * 时间戳
     */
    private Long timestampMs;

    /**
     * 估计得到的方向角（单位：度）
     */
    private Double angleDeg;

    /**
     * 估计得到的方向角（单位：弧度）
     */
    private Double angleRad;

    /**
     * 线性拟合误差（RMSE）
     * 越小表示相位差越接近理想线性关系
     */
    private Double fitRmse;

    /**
     * 置信度（0~1）
     * 当前基础版简单由 RMSE 映射得到
     */
    private Double confidence;

    /**
     * 每根天线的代表相位（弧度）
     * 用于调试和分析
     */
    private List<Double> phasesRad;

    /**
     * 相对于参考天线的相位差（弧度）
     * 已做 unwrap
     */
    private List<Double> dphasesRad;
}