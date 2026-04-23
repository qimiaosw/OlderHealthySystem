import axios from 'axios'
    const api=axios.create({
        baseURL:'http://localhost:8080/api/',
        timeout:10000
    })
    api.interceptors.request.use(config => {
        return config
    })
export default api
export * from './user'
export * from './health'
export * from './medication'
export * from './appointment'
export * from './notification'