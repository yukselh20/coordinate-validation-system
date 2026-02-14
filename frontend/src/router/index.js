import { createRouter, createWebHistory } from 'vue-router'
import StartPage from '../views/StartPage.vue'
import MainPage from '../views/MainPage.vue'

const routes = [
    { path: '/', component: StartPage },
    { path: '/main', component: MainPage, meta: { requiresAuth: true } }
]

const router = createRouter({
    history: createWebHistory('/lab-jsf-app/'),
    routes
})

router.beforeEach((to, from, next) => {
    const isAuthenticated = localStorage.getItem('token')

    if (to.path === '/' && isAuthenticated) {
        next('/main')
    } else if (to.meta.requiresAuth && !isAuthenticated) {
        next({ path: '/', query: { error: 'login_required' } })
    } else {
        next()
    }
})

export default router
