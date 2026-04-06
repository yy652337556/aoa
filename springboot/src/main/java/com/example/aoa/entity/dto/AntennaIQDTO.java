package com.example.aoa.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 某一根天线在一次 CTE 期间采集到的 IQ 数据
 */
@Data
public class AntennaIQDTO {

    /**
     * 天线编号
     * 例如 0 ~ 11
     */
    private int antennaId;

    /**
     * 当前天线对应的一段 IQ 样本
     * 允许一个天线有多个 IQ 点
     */
    private List<IQPointDTO> samples;
}