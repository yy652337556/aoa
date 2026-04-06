package com.example.aoa.service.impl;

import com.alibaba.fastjson2.JSON;
import com.example.aoa.entity.dto.AntennaIQDTO;
import com.example.aoa.entity.dto.AoARequestDTO;
import com.example.aoa.entity.dto.IQPointDTO;
import com.example.aoa.entity.pojo.AoAAngleResult;
import com.example.aoa.entity.pojo.AoARawPacket;
import com.example.aoa.entity.vo.AoAResponseVO;
import com.example.aoa.enums.ArrayType;
import com.example.aoa.enums.ResultEnum;
import com.example.aoa.exception.ServiceException;
import com.example.aoa.mapper.AoAAngleResultMapper;
import com.example.aoa.mapper.AoARawPacketMapper;
import com.example.aoa.service.AoAService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AoAServiceImpl implements AoAService {

    private static final double C = 299_792_458.0;

    private final AoARawPacketMapper aoARawPacketMapper;
    private final AoAAngleResultMapper aoAAngleResultMapper;

    @Override
    public AoAResponseVO estimate(AoARequestDTO request) {
        validateRequest(request);

        // 1. 保存原始请求
        saveRawPacket(request);

        // 2. 算法计算
        List<AntennaIQDTO> antennaList = new ArrayList<>(request.getAntennaIQs());
        antennaList.sort(Comparator.comparingInt(AntennaIQDTO::getAntennaId));

        List<Double> phases = new ArrayList<>();
        for (AntennaIQDTO antenna : antennaList) {
            phases.add(calcCircularMeanPhase(antenna.getSamples()));
        }

        double phi0 = phases.get(0);
        List<Double> dphases = new ArrayList<>();
        for (Double phase : phases) {
            dphases.add(phase - phi0);
        }

        unwrapInPlace(dphases);

        FitResult fitResult = linearFit(dphases);

        double lambda = C / request.getChannelFreqHz();
        double d = request.getAntennaSpacingM();

        double sinTheta = fitResult.slope * lambda / (2.0 * Math.PI * d);
        sinTheta = Math.max(-1.0, Math.min(1.0, sinTheta));

        double thetaRad = Math.asin(sinTheta);
        double thetaDeg = Math.toDegrees(thetaRad);
        double confidence = rmseToConfidence(fitResult.rmse);

        AoAResponseVO response = new AoAResponseVO();
        response.setPacketId(request.getPacketId());
        response.setTimestampMs(request.getTimestampMs());
        response.setAngleRad(thetaRad);
        response.setAngleDeg(thetaDeg);
        response.setFitRmse(fitResult.rmse);
        response.setConfidence(confidence);
        response.setPhasesRad(phases);
        response.setDphasesRad(dphases);

        // 3. 保存计算结果
        saveAngleResult(response);

        return response;
    }

    private void saveRawPacket(AoARequestDTO request) {
        AoARawPacket rawPacket = new AoARawPacket();
        rawPacket.setPacketId(request.getPacketId());
        rawPacket.setTimestampMs(request.getTimestampMs());
        rawPacket.setChannelFreqHz(request.getChannelFreqHz());
        rawPacket.setAntennaCount(request.getAntennaCount());
        rawPacket.setArrayType(request.getArrayType().name());
        rawPacket.setAntennaSpacingM(request.getAntennaSpacingM());
        rawPacket.setRadiusM(request.getRadiusM());
        rawPacket.setRawJson(JSON.toJSONString(request));

        aoARawPacketMapper.insert(rawPacket);
    }

    private void saveAngleResult(AoAResponseVO response) {
        AoAAngleResult angleResult = new AoAAngleResult();
        angleResult.setPacketId(response.getPacketId());
        angleResult.setTimestampMs(response.getTimestampMs());
        angleResult.setAngleDeg(response.getAngleDeg());
        angleResult.setAngleRad(response.getAngleRad());
        angleResult.setFitRmse(response.getFitRmse());
        angleResult.setConfidence(response.getConfidence());
        angleResult.setAlgorithmType("PHASE_DIFF");

        aoAAngleResultMapper.insert(angleResult);
    }

    private void validateRequest(AoARequestDTO request) {
        if (request == null) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "请求体不能为空");
        }
        if (request.getArrayType() == null) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "阵列类型不能为空");
        }
        if (request.getArrayType() != ArrayType.ULA) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "当前基础版仅支持 ULA 线阵");
        }
        if (request.getChannelFreqHz() == null || request.getChannelFreqHz() <= 0) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "信号频率必须大于0");
        }
        if (request.getAntennaSpacingM() == null || request.getAntennaSpacingM() <= 0) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "天线间距必须大于0");
        }
        if (request.getAntennaIQs() == null || request.getAntennaIQs().isEmpty()) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "天线 IQ 数据不能为空");
        }
        if (request.getAntennaCount() != null
                && request.getAntennaCount() > 0
                && !request.getAntennaCount().equals(request.getAntennaIQs().size())) {
            throw new ServiceException(ResultEnum.PARAM_ERROR, "天线数量与 IQ 数据数量不一致");
        }

        for (AntennaIQDTO antenna : request.getAntennaIQs()) {
            if (antenna.getSamples() == null || antenna.getSamples().isEmpty()) {
                throw new ServiceException(ResultEnum.PARAM_ERROR,
                        "天线 " + antenna.getAntennaId() + " 的 IQ 数据不能为空");
            }
        }
    }

    private double calcCircularMeanPhase(List<IQPointDTO> samples) {
        double sumSin = 0.0;
        double sumCos = 0.0;
        for (IQPointDTO point : samples) {
            double phase = Math.atan2(point.getQ(), point.getI());
            sumSin += Math.sin(phase);
            sumCos += Math.cos(phase);
        }
        return Math.atan2(sumSin, sumCos);
    }

    private void unwrapInPlace(List<Double> phases) {
        if (phases == null || phases.size() <= 1) {
            return;
        }
        double offset = 0.0;
        double prev = phases.get(0);

        for (int i = 1; i < phases.size(); i++) {
            double cur = phases.get(i) + offset;
            double diff = cur - prev;

            if (diff > Math.PI) {
                offset -= 2.0 * Math.PI;
                cur = phases.get(i) + offset;
            } else if (diff < -Math.PI) {
                offset += 2.0 * Math.PI;
                cur = phases.get(i) + offset;
            }

            phases.set(i, cur);
            prev = cur;
        }
    }

    private FitResult linearFit(List<Double> y) {
        int n = y.size();
        double sumX = 0.0, sumY = 0.0, sumXX = 0.0, sumXY = 0.0;

        for (int k = 0; k < n; k++) {
            double x = k;
            double yy = y.get(k);
            sumX += x;
            sumY += yy;
            sumXX += x * x;
            sumXY += x * yy;
        }

        double denominator = n * sumXX - sumX * sumX;
        if (Math.abs(denominator) < 1e-12) {
            throw new ServiceException(ResultEnum.FAIL, "线性拟合失败");
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        double mse = 0.0;
        for (int k = 0; k < n; k++) {
            double predict = intercept + slope * k;
            double error = y.get(k) - predict;
            mse += error * error;
        }

        mse /= n;
        double rmse = Math.sqrt(mse);

        return new FitResult(slope, intercept, rmse);
    }

    private double rmseToConfidence(double rmse) {
        return 1.0 / (1.0 + rmse);
    }

    private static class FitResult {
        private final double slope;
        private final double intercept;
        private final double rmse;

        public FitResult(double slope, double intercept, double rmse) {
            this.slope = slope;
            this.intercept = intercept;
            this.rmse = rmse;
        }
    }
}