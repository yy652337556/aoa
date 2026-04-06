<template>
  <div class="container">
    <!-- 输入区域 -->
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>AoA 方向估计测试</span>
        </div>
      </template>

      <div class="input-title">请输入 AoARequestDTO 的 JSON 数据：</div>

      <el-input
          v-model="data.jsonText"
          type="textarea"
          :rows="14"
          resize="none"
          placeholder="请输入 JSON 数据"
      />

      <div class="btn-area">
        <el-button type="primary" @click="estimateAoA">
          发送计算
        </el-button>
        <el-button @click="fillDemoJson">
          填充示例
        </el-button>
        <el-button @click="clearAll">
          清空
        </el-button>
      </div>
    </el-card>

    <!-- 结果展示区域 -->
    <el-row :gutter="20" class="result-row">
      <!-- 左侧雷达图 -->
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>雷达方向图</span>
            </div>
          </template>

          <div ref="chartRef" class="chart"></div>
        </el-card>
      </el-col>

      <!-- 右侧结果 -->
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>结果信息</span>
            </div>
          </template>

          <div v-if="data.resultObj" class="result-info">
            <p><strong>包编号：</strong>{{ data.resultObj.packetId }}</p>
            <p><strong>时间戳：</strong>{{ data.resultObj.timestampMs }}</p>
            <p><strong>方向角：</strong>{{ formatNumber(data.resultObj.angleDeg, 2) }}°</p>
            <p><strong>弧度：</strong>{{ formatNumber(data.resultObj.angleRad, 4) }}</p>
            <p><strong>拟合误差：</strong>{{ formatNumber(data.resultObj.fitRmse, 4) }}</p>
            <p><strong>置信度：</strong>{{ formatNumber(data.resultObj.confidence, 4) }}</p>
          </div>

          <pre class="result-box">{{ data.resultText }}</pre>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onBeforeUnmount, nextTick } from "vue"
import request from "@/utils/request"
import { ElMessage } from "element-plus"
import * as echarts from "echarts"

const chartRef = ref(null)
let chartInstance = null

const data = reactive({
  jsonText: "",
  resultText: "",
  resultObj: null
})

/**
 * 填充示例 JSON
 */
const fillDemoJson = () => {
  data.jsonText = `{
  "packetId": "pkt-003",
  "timestampMs": 1710000000000,
  "channelFreqHz": 2402000000,
  "antennaCount": 4,
  "arrayType": "ULA",
  "antennaSpacingM": 0.05,
  "radiusM": 1.0,
  "antennaIQs": [
    {
      "antennaId": 0,
      "samples": [
        { "i": 0.92, "q": 0.11 }
      ]
    },
    {
      "antennaId": 1,
      "samples": [
        { "i": 0.75, "q": 0.28 }
      ]
    },
    {
      "antennaId": 2,
      "samples": [
        { "i": 0.50, "q": 0.41 }
      ]
    },
    {
      "antennaId": 3,
      "samples": [
        { "i": 0.21, "q": 0.58 }
      ]
    }
  ]
}`
}

/**
 * 清空输入和结果
 */
const clearAll = () => {
  data.jsonText = ""
  data.resultText = ""
  data.resultObj = null
  renderChart(0)
}

/**
 * 格式化数字
 */
const formatNumber = (value, digits = 2) => {
  if (value === null || value === undefined || Number.isNaN(value)) return "--"
  return Number(value).toFixed(digits)
}

/**
 * 初始化图表
 */
const initChart = () => {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  renderChart(0)
}

/**
 * 渲染 AoA 雷达方向图
 * 极坐标中使用 [radius, angle]
 */
const renderChart = (angleDeg) => {
  if (!chartInstance) return

  const radiusValue = 1

  const option = {
    title: {
      text: "AoA 方向图",
      left: "center",
      top: 10
    },
    tooltip: {
      formatter: () => `方向角：${formatNumber(angleDeg, 2)}°`
    },
    polar: {},
    angleAxis: {
      type: "value",
      min: -180,
      max: 180,
      startAngle: 90,
      clockwise: true,
      axisLabel: {
        formatter: "{value}°"
      }
    },
    radiusAxis: {
      min: 0,
      max: 1.2,
      interval: 0.2
    },
    series: [
      // 圆心点
      {
        type: "scatter",
        coordinateSystem: "polar",
        data: [[0, 0]],
        symbolSize: 10
      },
      // 方向线
      {
        type: "line",
        coordinateSystem: "polar",
        data: [
          [0, angleDeg],
          [radiusValue, angleDeg]
        ],
        symbol: "none",
        lineStyle: {
          width: 4
        }
      },
      // 目标点
      {
        type: "scatter",
        coordinateSystem: "polar",
        data: [[radiusValue, angleDeg]],
        symbolSize: 16,
        label: {
          show: true,
          formatter: `目标 ${formatNumber(angleDeg, 2)}°`,
          position: "top"
        }
      }
    ]
  }

  chartInstance.setOption(option, true)
}

/**
 * 调用 AoA 估计接口
 */
const estimateAoA = () => {
  if (!data.jsonText) {
    ElMessage.warning("请输入 JSON 数据")
    return
  }

  let jsonObj

  try {
    jsonObj = JSON.parse(data.jsonText)
  } catch (e) {
    ElMessage.error("JSON 格式错误，请检查后重试")
    return
  }

  request.post("/aoa/estimate", jsonObj).then(async res => {
    if (res.code === "200") {
      data.resultObj = res.data
      data.resultText = JSON.stringify(res.data, null, 2)

      console.log("angleDeg =", res.data.angleDeg)

      await nextTick()
      renderChart(res.data.angleDeg || 0)

      ElMessage.success("AoA 计算成功")
    } else {
      ElMessage.error(res.message || "AoA 计算失败")
      data.resultText = JSON.stringify(res, null, 2)
    }
  }).catch(err => {
    console.error(err)
    ElMessage.error("请求失败，请检查后端服务")
  })
}

/**
 * 自适应窗口大小
 */
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

onMounted(() => {
  initChart()
  fillDemoJson()
  window.addEventListener("resize", handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener("resize", handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 30px auto;
}

.box-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.input-title {
  margin-bottom: 12px;
  font-size: 15px;
}

.btn-area {
  margin-top: 18px;
  display: flex;
  gap: 12px;
}

.result-row {
  margin-top: 0;
}

.chart {
  width: 100%;
  height: 420px;
}

.result-info {
  margin-bottom: 16px;
  line-height: 1.9;
}

.result-box {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 16px;
  min-height: 180px;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 14px;
}
</style>