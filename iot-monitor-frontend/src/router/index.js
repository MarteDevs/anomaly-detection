import { createRouter, createWebHistory } from 'vue-router'
import HomeView        from '../views/HomeView.vue'
import DashboardView   from '../views/DashboardView.vue'
import PredictionsView from '../views/PredictionsView.vue'
import ReportView      from '../views/ReportView.vue'
import SeismicView     from '../views/SeismicView.vue'
import NotFoundView    from '../views/NotFoundView.vue'

const routes = [
  { path: '/',             component: HomeView,        name: 'home' },
  { path: '/dashboard',    component: DashboardView,   name: 'dashboard' },
  { path: '/predictions',  component: PredictionsView, name: 'predictions' },
  { path: '/sismicidad',   component: SeismicView,     name: 'seismic' },
  { path: '/report',       component: ReportView,      name: 'report' },
  { path: '/:pathMatch(.*)*', component: NotFoundView, name: 'not-found' }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
