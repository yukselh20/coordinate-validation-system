import { createRouter, createWebHistory } from 'vue-router'
import StartPage from '../views/StartPage.vue'
import MainPage from '../views/MainPage.vue'

const routes = [
    { path: '/', component: StartPage },
    { path: '/main', component: MainPage, meta: { requiresAuth: true } }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const isAuthenticated = localStorage.getItem('token')
    if (to.meta.requiresAuth && !isAuthenticated) {
        next('/')
    } else {
        next()
    }
})

export default router
