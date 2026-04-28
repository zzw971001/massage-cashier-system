import Vue from 'vue'
import Router from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Cashier from '../views/Cashier.vue'
import Orders from '../views/Orders.vue'
import Members from '../views/Members.vue'
import Services from '../views/Services.vue'
import Rooms from '../views/Rooms.vue'
import Technicians from '../views/Technicians.vue'

Vue.use(Router)

export default new Router({
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/dashboard', component: Dashboard, meta: { title: '营业概览' } },
    { path: '/cashier', component: Cashier, meta: { title: '收银开单' } },
    { path: '/orders', component: Orders, meta: { title: '订单流水' } },
    { path: '/members', component: Members, meta: { title: '会员管理' } },
    { path: '/services', component: Services, meta: { title: '项目管理' } },
    { path: '/rooms', component: Rooms, meta: { title: '房间管理' } },
    { path: '/technicians', component: Technicians, meta: { title: '技师管理' } }
  ]
})
