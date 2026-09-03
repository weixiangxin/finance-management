<template>
    <div class="main-layout">
        <!-- 头部区域开始 -->
        <div class="header">
            <div class="logo-area" :style="{ width: isCollapse ? '64px' : '240px' }">
                <img class="logo-img" src="@/assets/image/logo.jpg" alt="">
                <span class="logo-title" v-show="!isCollapse">金融租赁管理系统</span>
            </div>
            <div class="header-main">
                <div class="header-left">
                    <div class="collapse-btn" @click="isCollapse = !isCollapse">
                        <el-icon :size="20">
                            <Expand v-if="isCollapse" />
                            <Fold v-else />
                        </el-icon>
                    </div>
                    <div class="breadcrumb">
                        <el-breadcrumb separator="/">
                            <el-breadcrumb-item :to="{ path: '/fd-worker/FDIndex' }">首页</el-breadcrumb-item>
                            <el-breadcrumb-item>财务中心</el-breadcrumb-item>
                            <el-breadcrumb-item>{{ currentPathName }}</el-breadcrumb-item>
                        </el-breadcrumb>
                    </div>
                </div>
                <div class="header-right">
                    <el-dropdown trigger="click">
                        <div class="user-info">
                            <el-avatar :size="32" :src="data.worker?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                            <div class="user-details">
                                <span class="username">{{data.worker?.name}}</span>
                                <span class="user-role">财务专员</span>
                            </div>
                            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                        </div>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="router.push('/fd-worker/personInfo')">
                                    <el-icon><User /></el-icon>个人信息
                                </el-dropdown-item>
                                <el-dropdown-item divided @click="logout" style="color: #f56c6c">
                                    <el-icon><SwitchButton /></el-icon>退出登录
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </div>
        </div>
        <!--  头部区域结束 -->

        <!--  下方区域开始 -->
        <div class="content-wrapper">
            <!--  菜单区域开始 -->
            <div class="sidebar" :style="{ width: isCollapse ? '64px' : '240px' }">
                <el-menu 
                    router 
                    :collapse="isCollapse"
                    :collapse-transition="false"
                    :default-openeds="['1']" 
                    :default-active="router.currentRoute.value.path" 
                    class="side-menu"
                    background-color="#2b333e"
                    text-color="#adb5bd"
                    active-text-color="#fff"
                >
                    <el-menu-item index="/fd-worker/FDIndex">
                        <el-icon><House /></el-icon>
                        <template #title>控制台</template>
                    </el-menu-item>
                    <el-sub-menu index="1">
                        <template #title>
                            <el-icon><Money /></el-icon>
                            <span>合同管理中心</span>
                        </template>
                        <!-- 修改：这里保持原样，因为它是子菜单内的，样式不同 -->
                        <el-menu-item index="/fd-worker/FDTodo">
                            <el-icon><Bell /></el-icon>
                            <span style="position: relative; display: inline-block; line-height: 1;">
                                <span v-show="!isCollapse">待办放款</span>
                                <span v-if="number > 0" class="todo-badge">{{ number > 99 ? '99+' : number }}</span>
                            </span>
                        </el-menu-item>
                        <el-menu-item index="/fd-worker/FDContract">
                            <el-icon><DocumentChecked /></el-icon>
                            <template #title>合同列表</template>
                        </el-menu-item>
                    </el-sub-menu>
                    <!-- 修改：给这个菜单项也加上统一的容器 div -->
                    <el-menu-item index="/fd-worker/FDApply">
                        <el-icon><Pointer /></el-icon>
                        <span style="position: relative; display: inline-block; line-height: 1;">
                            <span v-show="!isCollapse">用户申请审核</span>
                            <span v-if="applyNumber > 0" class="todo-badge">{{ applyNumber > 99 ? '99+' : applyNumber }}</span>
                        </span>
                    </el-menu-item>
                </el-menu>
            </div>
            <!--  菜单区域结束 -->

            <!--  数据渲染区域开始 -->
            <div class="main-content">
                <div class="page-container">
                    <RouterView @updateWorker="updateWorker" />
                </div>
            </div>
            <!--  数据渲染区域结束 -->
        </div>
        <!--  下方区域结束 -->
    </div>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted, watch } from "vue";
import router from "@/router/index.js";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import { House, Monitor, ArrowDown, User, SwitchButton, Money, Bell, DocumentChecked, Pointer, Expand, Fold } from '@element-plus/icons-vue';
import ProjectWebSocket from "@/utils/websocket.js";

const currentUser = sessionStorage.getItem("currentUser") || 'null';
const data = reactive({
    worker: JSON.parse(sessionStorage.getItem("code_"+currentUser) || '{}'),
    pageNum: 1,
    pageSize: 10,
    workerId: JSON.parse(sessionStorage.getItem("code_"+currentUser) || '{}').workerId || ''
});
const number = ref(0);
const applyNumber = ref(0);
let webSocket = null;

const isCollapse = ref(false)
const currentPathName = ref('')

// 路径与名称的映射
const pathMap = {
    '/fd-worker/FDIndex': '控制台',
    '/fd-worker/FDTodo': '待办放款',
    '/fd-worker/FDContract': '合同列表',
    '/fd-worker/FDApply': '申请审核',
    '/fd-worker/personInfo': '个人信息'
}

watch(() => router.currentRoute.value.path, (newPath) => {
    currentPathName.value = pathMap[newPath] || '财务中心'
}, { immediate: true })

const load = () => {
    if (!data.workerId) return;
    
    // 1. 获取待放款数量
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            status: '待放款'
        }
    }).then(res => {
        if (res.code === '200') {
            number.value = res.data.total;
        }
    });

    // 2. 获取资金变更审核数量
    request.get('/user/selectApplyUserPage', {
        params: {
            pageNum: 1,
            pageSize: 100
        }
    }).then(res => {
        if (res.code === '200') {
            // 过滤仅显示“待审核”状态的申请
            const pendingList = (res.data.list || []).filter(item => {
                try {
                    const applyInfo = JSON.parse(item.attach) || {};
                    return applyInfo.status === '待审核';
                } catch (e) {
                    return false;
                }
            });
            applyNumber.value = pendingList.length;
        }
    });
};

const logout = () => {
    sessionStorage.removeItem("code_"+currentUser);
    sessionStorage.removeItem("currentUser");
    location.href = '/login';
};

const updateWorker = () => {
    data.worker = JSON.parse(sessionStorage.getItem("code_"+currentUser) || '{}');
    data.workerId = data.worker.workerId || '';
    load();
};

const fetchWorkerInfo = () => {
    if (data.worker.workerId) {
        request.get('/admin/selectById/' + data.worker.workerId).then(res => {
            if (res.code === '200' && res.data) {
                const token = data.worker.token;
                data.worker = res.data;
                data.worker.token = token;
                sessionStorage.setItem("code_" + currentUser, JSON.stringify(data.worker));
            }
        })
    }
}

const handleProjectUpdate = (message) => {
    load();
    window.dispatchEvent(new CustomEvent("refreshFDTodo"));
    if (message === 'refreshTodo') {
        load();
    }
};

onMounted(() => {
    if (!data.worker.workerId) {
        location.href = '/login';
    } else {
        fetchWorkerInfo();
        load();
        webSocket = new ProjectWebSocket(data.worker.workerId, handleProjectUpdate);
        window.addEventListener("refreshFDTodo", load);
        window.addEventListener("refreshTodo", load);
    }
});

onUnmounted(() => {
    if (webSocket) {
        webSocket.close();
    }
    window.removeEventListener("refreshFDTodo", load);
    window.removeEventListener("refreshTodo", load);
});
</script>

<style scoped>
.main-layout {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.header {
    height: 60px;
    display: flex;
    background-color: #fff;
    box-shadow: 0 1px 4px rgba(0,21,41,.08);
    z-index: 100;
}

.logo-area {
    background-color: #2b333e;
    display: flex;
    align-items: center;
    padding-left: 16px;
    transition: width 0.3s ease-in-out;
    overflow: hidden;
    white-space: nowrap;
}

.logo-img {
    width: 32px;
    height: 32px;
    border-radius: 6px;
    flex-shrink: 0;
}

.logo-title {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    margin-left: 12px;
    letter-spacing: 1px;
    font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
}

.header-main {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
}

.header-left {
    display: flex;
    align-items: center;
}

.collapse-btn {
    padding: 0 15px;
    cursor: pointer;
    height: 60px;
    display: flex;
    align-items: center;
    transition: all 0.3s;
    color: #606266;
}

.collapse-btn:hover {
    background-color: #f6f6f6;
    color: #1890ff;
}

.breadcrumb {
    margin-left: 10px;
}

.header-right {
    display: flex;
    align-items: center;
}

.user-info {
    display: flex;
    align-items: center;
    padding: 0 12px;
    height: 60px;
    transition: all 0.3s;
    cursor: pointer;
}

.user-info:hover {
    background-color: #f6f6f6;
}

.user-details {
    display: flex;
    flex-direction: column;
    margin: 0 10px;
    line-height: 1.4;
}

.username {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
}

.user-role {
    font-size: 11px;
    color: #909399;
}

.todo-badge {
    position: absolute;
    top: 50%;
    right: -25px;
    transform: translateY(-50%);
    background-color: #f56c6c;
    color: #fff;
    font-size: 10px;
    padding: 2px 6px;
    border-radius: 10px;
    line-height: 1;
    font-weight: bold;
}

.content-wrapper {
    flex: 1;
    display: flex;
    overflow: hidden;
}

.sidebar {
    background-color: #2b333e;
    transition: width 0.3s ease-in-out;
    overflow-x: hidden;
    box-shadow: 2px 0 6px rgba(0,21,41,.15);
    z-index: 90;
}

.side-menu {
    border-right: none;
}

.side-menu:not(.el-menu--collapse) {
    width: 240px;
}

:deep(.el-menu) {
    border-right: none;
}

:deep(.el-menu-item) {
    height: 50px;
    line-height: 50px;
    margin: 4px 0;
}

:deep(.el-menu-item.is-active) {
    background-color: #1890ff !important;
    color: #fff !important;
}

:deep(.el-menu-item:hover), :deep(.el-sub-menu__title:hover) {
    color: #fff !important;
    background-color: rgba(255, 255, 255, 0.08) !important;
}

:deep(.el-sub-menu.is-active .el-sub-menu__title) {
    color: #fff !important;
}

.main-content {
    flex: 1;
    overflow-y: auto;
    background-color: #f0f2f5;
    padding: 20px;
}

.page-container {
    min-height: 100%;
}
</style>