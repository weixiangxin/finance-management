<template>
    <div class="login-container">
        <div class="login-box">
            <div class="login-left">
                <div class="welcome-text">
                    <img src="@/assets/image/logo.jpg" style="width: 120px; height: 120px; border-radius: 50%; margin-bottom: 25px; border: 4px solid rgba(255,255,255,0.4); box-shadow: 0 0 20px rgba(0,0,0,0.2)">
                    <h2>金融租赁管理系统</h2>
                    <p>Financial Leasing Management System</p>
                </div>
            </div>
            <div class="login-right">
                <el-form ref="formRef" :model="data.form" :rules="data.rules" class="login-form">
                    <div class="form-title">欢 迎 登 录</div>
                    <el-form-item prop="id">
                        <el-input size="large" v-model="data.form.id" autocomplete="off" prefix-icon="User" placeholder="请输入账号ID" />
                    </el-form-item>
                    <el-form-item prop="password">
                        <el-input size="large" show-password v-model="data.form.password" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" />
                    </el-form-item>
                    <el-form-item prop="role">
                        <el-select size="large" style="width: 100%" v-model="data.form.role">
                            <el-option label="工作人员" value="worker"></el-option>
                            <el-option label="用户" value="user"></el-option>
                        </el-select>
                    </el-form-item>
                    <div class="btn-group">
                        <el-button class="login-btn" size="large" type="primary" @click="login">登 录</el-button>
                    </div>
                    <div class="register-link">
                        还没有账号？ <a href="/register">立即注册</a>
                    </div>
                </el-form>
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";
import { User, Lock } from "@element-plus/icons-vue";

const formRef = ref()
const data = reactive({
    form: {
        id: null,
        role: 'worker'
    },
    rules: {
        id: [
            { required: true, message: '请输入账号', trigger: 'blur' },
            { min: 3, message: '账号最少3位', trigger: 'blur' },
        ],
        password: [
            { required: true, message: '请输入密码', trigger: 'blur' }
        ],
    }
})

const login = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            request.post('/login', data.form).then(res => {
                if (res.code === '200') {
                    sessionStorage.setItem("currentUser", data.form.id)
                    sessionStorage.setItem("code_" + data.form.id, JSON.stringify(res.data || {}))
                    ElMessage.success('登录成功')
                    if (res.data.role === 'worker') {
                        if (res.data.department === "管理员") {
                            router.push('/admin/adminIndex')
                        }
                        else if (res.data.department === '业务经理') {
                            router.push('/bm-worker/BMIndex')
                        }
                        else if (res.data.department === '风控部门') {
                            router.push('/rd-worker/RDIndex')
                        }
                        else if (res.data.department === '财政部门') {
                            router.push('/fd-worker/FDIndex')
                        }
                    } else if (res.data.role === 'user') {
                        router.push('/user/userIndex')
                    }
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })
}
</script>

<style scoped>
.login-container {
    width: 100%;
    height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    overflow: hidden;
}

.login-box {
    width: 900px;
    height: 500px;
    background-color: #fff;
    border-radius: 15px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
    display: flex;
    overflow: hidden;
}

.login-left {
    flex: 1;
    background-image: url("@/assets/image/login.png");
    background-size: cover;
    background-position: center;
    position: relative;
}

.login-left::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.3);
}

.welcome-text {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    color: #fff;
    z-index: 1;
    text-align: center;
    width: 100%;
}

.welcome-text h2 {
    font-size: 28px;
    margin-bottom: 10px;
}

.welcome-text p {
    font-size: 16px;
    opacity: 0.8;
}

.login-right {
    width: 400px;
    padding: 50px;
    display: flex;
    align-items: center;
}

.login-form {
    width: 100%;
}

.form-title {
    font-size: 26px;
    font-weight: bold;
    color: #333;
    margin-bottom: 40px;
    text-align: center;
    letter-spacing: 2px;
}

.btn-group {
    margin-top: 30px;
}

.login-btn {
    width: 100%;
    height: 45px;
    font-size: 16px;
    font-weight: bold;
    border-radius: 8px;
    background: linear-gradient(to right, #667eea, #764ba2);
    border: none;
    transition: all 0.3s;
}

.login-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(118, 75, 162, 0.4);
}

.register-link {
    margin-top: 20px;
    text-align: center;
    font-size: 14px;
    color: #666;
}

.register-link a {
    color: #764ba2;
    text-decoration: none;
    font-weight: bold;
}

.register-link a:hover {
    text-decoration: underline;
}

:deep(.el-input__wrapper) {
    border-radius: 8px;
}
</style>