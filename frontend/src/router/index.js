import DefaultLayout from '@/layouts/DefaultLayout.vue'
import { useAuthStore } from '@/stores/auth-store'
import { useBoardStore } from '@/stores/board-store'
import AzureLoginView from '@/views/AzureLoginView.vue'
import BoardListView from '@/views/boards/BoardListView.vue'
import CollabInvitationsView from '@/views/boards/collabs/CollabInvitationsView.vue'
import CollabListView from '@/views/boards/collabs/CollabListView.vue'
import ForbiddenView from '@/views/ForbiddenView.vue'
import LoginView from '@/views/LoginView.vue'
import LogoutView from '@/views/LogoutView.vue'
import StatusAddView from '@/views/statuses/StatusAddView.vue'
import StatusDetailsView from '@/views/statuses/StatusDetailsView.vue'
import StatusEditView from '@/views/statuses/StatusEditView.vue'
import StatusListView from '@/views/statuses/StatusListView.vue'
import TaskAddView from '@/views/tasks/TaskAddView.vue'
import TaskDetailsView from '@/views/tasks/TaskDetailsView.vue'
import TaskEditView from '@/views/tasks/TaskEditView.vue'
import TaskListView from '@/views/tasks/TaskListView.vue'
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: DefaultLayout,
      redirect: '/board',
      children: [
        {
          path: '/login',
          name: 'login',
          component: LoginView
        },
        {
          path: '/logout',
          name: 'logout',
          component: LogoutView
        },
        {
          path: '/login/oauth2/azure/callback',
          name: 'azure-login',
          component: AzureLoginView
        },
        {
          path: '/board',
          name: 'board-list',
          component: BoardListView
        },
        {
          path: '/board/:boardId',
          name: 'board-detail',
          component: TaskListView,
          meta: { requireViewer: true }
        },
        {
          path: '/board/:boardId/collab',
          name: 'board-collab',
          component: CollabListView,
          meta: { requireViewer: true }
        },
        {
          path: '/board/:boardId/collab/invitations',
          name: 'board-collab-invitations',
          component: CollabInvitationsView,
          meta: { requirePending: true }
        },
        {
          path: '/board/:boardId/task/add',
          name: 'task-add',
          component: TaskAddView,
          meta: { requireEditor: true }
        },
        {
          path: '/board/:boardId/task/:taskId',
          name: 'task-detail',
          component: TaskDetailsView,
          meta: { requireViewer: true }
        },
        {
          path: '/board/:boardId/task/:taskId/edit',
          name: 'task-edit',
          component: TaskEditView,
          meta: { requireEditor: true }
        },
        {
          path: '/board/:boardId/status',
          name: 'status-list',
          component: StatusListView,
          meta: { requireViewer: true }
        },
        {
          path: '/board/:boardId/status/add',
          name: 'status-add',
          component: StatusAddView,
          meta: { requireEditor: true }
        },
        {
          path: '/board/:boardId/status/:statusId',
          name: 'status-detail',
          component: StatusDetailsView,
          meta: { requireViewer: true }
        },
        {
          path: '/board/:boardId/status/:statusId/edit',
          name: 'status-edit',
          component: StatusEditView,
          meta: { requireEditor: true }
        },
        {
          path: '/forbidden',
          name: 'forbidden',
          component: ForbiddenView
        },
        {
          path: '/:pathMatch(.*)*',
          redirect: '/board'
        }
      ]
    }
  ]
})

router.beforeEach(async (to, from, next) => {
  const xPaths = ['/forbidden']

  if (xPaths.includes(to.path)) {
    return next()
  }

  const authStore = useAuthStore()
  authStore.initProfile()

  const boardStore = useBoardStore()

  const isBoardRoute = to.path.startsWith('/board/')
  const boardId = to.params.boardId || to.path.split('/').pop()

  if (isBoardRoute) {
    if (!to.meta.requirePending) {
      await boardStore.getBoard(boardId)
    }
  }

  if (to.meta.requireEditor && !boardStore.isCurrentBoardEditor) {
    // window.alert('Access denied, you do not have permission to view this page.')
    if (authStore.isLogged) {
      return next({ name: 'forbidden' })
    }
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  if (to.meta.requireViewer && !boardStore.isCurrentBoardViewer) {
    if (authStore.isLogged) {
      return next({ name: 'forbidden' })
    }
    // window.alert('Access denied, you do not have permission to view this page.')
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  if (to.meta.requireOwner && !boardStore.isCurrentBoardOwner) {
    if (authStore.isLogged) {
      return next({ name: 'forbidden' })
    }
    // window.alert('Access denied, you do not have permission to view this page.')
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  next()
})

export default router
