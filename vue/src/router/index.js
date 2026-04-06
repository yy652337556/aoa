import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        name: 'AoaView',
        component: () => import('@/views/AoaView.vue'),
        meta: { title: 'AoA测向展示' }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router