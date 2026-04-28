import axios from 'axios'
import { Message } from 'element-ui'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.response.use(response => {
  const body = response.data
  if (body && body.code !== 200) {
    Message.error(body.msg || '请求失败')
    return Promise.reject(new Error(body.msg || '请求失败'))
  }
  return body ? body.data : response.data
}, error => {
  Message.error(error.message || '网络异常')
  return Promise.reject(error)
})

export default request
