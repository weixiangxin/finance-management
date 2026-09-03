import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {path: '/', redirect: '/login'},
    { path: '/admin',  component: ()=>import('../views/Admin/Admin.vue'),
      children:[
        { path: 'adminIndex',  component:()=> import('../views/Admin/AdminIndex.vue') },
        { path: 'workerQuery',  component:()=> import('../views/Admin/WorkerQuery.vue') },
        { path: 'userQuery',  component:()=> import('../views/Admin/UserQuery.vue') },
        { path: 'orderQuery',  component:()=> import('../views/Admin/OrderQuery.vue') },
        { path: 'equipmentQuery',  component:()=> import('../views/Admin/EquipmentQuery.vue') },
        { path: 'infoAudit',  component:()=> import('../views/Admin/InfoAudit.vue') },
        { path: 'personInfo',  component:()=> import('../views/Admin/PersonInfo.vue') },
      ]
    },
    { path: '/user',  component: ()=>import('../views/User/User.vue'),
      children:[
        { path: 'userIndex',  component:()=> import('../views/User/UserIndex.vue') },
        { path: 'equipmentQuery',  component:()=> import('../views/User/EquipmentQuery.vue') },
        { path: 'bookRent',  component:()=> import('../views/User/BookRent.vue') },
        { path: 'myApply',  component:()=> import('../views/User/MyApply.vue') },
        { path: 'myOrder',  component:()=> import('../views/User/MyOrder.vue') },
        { path: 'myContract',  component:()=> import('../views/User/MyContract.vue') },
        { path: 'myDefault',  component:()=> import('../views/User/MyDefault.vue') },
        { path: 'personInfo',  component:()=> import('../views/User/PersonInfo.vue') },
      ]
    },
    { path: '/bm-worker',  component: ()=>import('../views/BMworker/BMWorker.vue'),
      children:[
        { path: 'BMIndex',  component:()=> import('../views/BMworker/BMIndex.vue') },
        { path: 'BMMyUser',  component:()=> import('../views/BMworker/BMMyUser.vue') },
        { path: 'BMTodo',  component:()=> import('../views/BMworker/BMTodo.vue') },
        { path: 'BMAccount',  component:()=> import('../views/BMworker/BMAccount.vue') },
        { path: 'personInfo',  component:()=> import('../views/BMworker/PersonInfo.vue') },
      ]
    },
    { path: '/fd-worker',  component: ()=>import('../views/FDworker/FDWorker.vue'),
      children:[
        { path: 'FDIndex',  component:()=> import('../views/FDworker/FDIndex.vue') },
        { path: 'personInfo',  component:()=> import('../views/FDworker/PersonInfo.vue') },
        { path: 'FDTodo',  component:()=> import('../views/FDworker/FDTodo.vue') },
        { path: 'FDContract',  component:()=> import('../views/FDworker/FDContract.vue') },
        { path: 'FDApply',  component:()=> import('../views/FDworker/FDApply.vue') },
      ]
    },
    { path: '/rd-worker',  component: ()=>import('../views/RDworker/RDWorker.vue'),
      children:[
        { path: 'RDIndex',  component:()=> import('../views/RDworker/RDIndex.vue') },
        { path: 'RDTodo',  component:()=> import('../views/RDworker/RDTodo.vue') },
        { path: 'personInfo',  component:()=> import('../views/RDworker/PersonInfo.vue') },
        { path: 'RDDefault',  component:()=> import('../views/RDworker/RDDefault.vue') },
      ]
    },
    { path: '/default',  component:()=> import('../views/default.vue') },
    { path: '/login',  component:()=> import('../views/login.vue') },
    { path: '/register',  component:()=> import('../views/register.vue') },
    { path: '/:pathMatch(.*)',  redirect:'./default' },
  ],
})

export default router
