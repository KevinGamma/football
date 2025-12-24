import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import UserLayout from '../layouts/UserLayout.vue'
import AdminHomeView from '../views/admin/AdminHomeView.vue'
import UserHomeView from '../views/user/UserHomeView.vue'
import UserPlayersView from '../views/user/UserPlayersView.vue'
import UserTeamsView from '../views/user/UserTeamsView.vue'
import UserListingsView from '../views/user/UserListingsView.vue'
import UserClubView from '../views/user/UserClubView.vue'
import UserMyListingsView from '../views/user/UserMyListingsView.vue'
import PlayersView from '../views/PlayersView.vue'
import TeamsView from '../views/TeamsView.vue'
import ListingsView from '../views/ListingsView.vue'
import TradeView from '../views/TradeView.vue'
import AdminTradesView from '../views/admin/AdminTradesView.vue'
import AdminAnnouncementsView from '../views/admin/AdminAnnouncementsView.vue'
import AdminOwnershipView from '../views/admin/AdminOwnershipView.vue'
import AdminLoginView from '../views/auth/AdminLoginView.vue'
import UserLoginView from '../views/auth/UserLoginView.vue'
import UserRegisterView from '../views/auth/UserRegisterView.vue'
import { useAuth } from '../composables/useAuth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/admin',
      component: AdminLayout,
      children: [
        {
          path: '',
          name: 'admin-home',
          component: AdminHomeView
        },
        {
          path: 'players',
          name: 'admin-players',
          component: PlayersView
        },
        {
          path: 'teams',
          name: 'admin-teams',
          component: TeamsView
        },
        {
          path: 'listings',
          name: 'admin-listings',
          component: ListingsView
        },
        {
          path: 'trades',
          name: 'admin-trades',
          component: AdminTradesView
        },
        {
          path: 'announcements',
          name: 'admin-announcements',
          component: AdminAnnouncementsView
        },
        {
          path: 'ownerships',
          name: 'admin-ownerships',
          component: AdminOwnershipView
        }
      ]
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      component: AdminLoginView
    },
    {
      path: '/user',
      component: UserLayout,
      children: [
        {
          path: '',
          name: 'user-home',
          component: UserHomeView
        },
        {
          path: 'players',
          name: 'user-players',
          component: UserPlayersView
        },
        {
          path: 'club',
          name: 'user-club',
          component: UserClubView
        },
        {
          path: 'teams',
          name: 'user-teams',
          component: UserTeamsView
        },
        {
          path: 'listings',
          name: 'user-listings',
          component: UserListingsView
        },
        {
          path: 'my-listings',
          name: 'user-my-listings',
          component: UserMyListingsView
        },
        {
          path: 'trade',
          name: 'user-trade',
          component: TradeView
        }
      ]
    },
    {
      path: '/user/login',
      name: 'user-login',
      component: UserLoginView
    },
    {
      path: '/user/register',
      name: 'user-register',
      component: UserRegisterView
    }
  ]
})

router.beforeEach((to) => {
  const { isAuthenticated, isAdmin, isUser } = useAuth()

  if (to.path.startsWith('/admin')) {
    if (to.path === '/admin/login') {
      return true
    }
    if (!isAuthenticated.value) {
      return '/admin/login'
    }
    if (!isAdmin.value) {
      return '/'
    }
  }

  if (to.path.startsWith('/user')) {
    if (to.path === '/user/login' || to.path === '/user/register') {
      return true
    }
    if (!isAuthenticated.value) {
      return '/user/login'
    }
    if (!isUser.value) {
      return '/'
    }
  }
  return true
})

export default router

