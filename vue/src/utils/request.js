import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router/index.js'

const request = axios.create({
    baseURL: import.meta.env.VITE_BASE_URL || '/api',
    timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(
    config => {
        if (config.method !== 'get') {
            config.headers['Content-Type'] = 'application/json;charset=utf-8'
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
    response => {
        let res = response.data

        if (response.config.responseType === 'blob') {
            return res
        }

        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }

        if (res.code === '401') {
            ElMessage.error(res.message || '未授权，请重新登录')
            router.push('/')
            return Promise.reject(new Error(res.message || '未授权'))
        }

        return res
    },
    error => {
        if (error.response) {
            if (error.response.status === 404) {
                ElMessage.error('未找到请求接口')
            } else if (error.response.status === 500) {
                ElMessage.error('系统异常，请查看后端控制台报错')
            } else {
                ElMessage.error(error.response.data?.message || '请求失败')
            }
        } else {
            ElMessage.error('网络异常，请检查前后端服务是否启动')
        }

        return Promise.reject(error)
    }
)

export default request