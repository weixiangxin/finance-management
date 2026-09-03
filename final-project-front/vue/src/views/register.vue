<template>
    <div class="register-container">
        <div class="register-box">
            <div class="register-left">
                <div class="welcome-text">
                    <img src="@/assets/image/logo.jpg" style="width: 120px; height: 120px; border-radius: 50%; margin-bottom: 25px; border: 4px solid rgba(255,255,255,0.4); box-shadow: 0 0 20px rgba(0,0,0,0.2)">
                    <h2>加入我们</h2>
                    <p>开启您的金融租赁之旅</p>
                </div>
            </div>
            <div class="register-right">
                <el-form ref="formRef" :model="data.form" :rules="data.rules" class="register-form">
                    <div class="form-title">欢 迎 注 册</div>
                    <el-form-item prop="userId">
                        <el-input size="large" v-model="data.form.userId" autocomplete="off" prefix-icon="User" placeholder="请输入账号ID" />
                    </el-form-item>
                    <el-form-item prop="password">
                        <el-input size="large" show-password v-model="data.form.password" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" />
                    </el-form-item>
                    <el-form-item prop="confirmPassword">
                        <el-input size="large" show-password v-model="data.form.confirmPassword" autocomplete="off" prefix-icon="Lock" placeholder="请再次确认密码" />
                    </el-form-item>
                    <div class="btn-group">
                        <el-button class="register-btn" size="large" type="primary" @click="register">注 册</el-button>
                    </div>
                    <div class="login-link">
                        已有账号？ <a href="/login">立即登录</a>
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

const validatePass = (rule, value, callback) => {
    if (value !== data.form.password) {
        callback(new Error("两次输入的密码不匹配！"))
    } else {
        callback()
    }
}

const formRef = ref()
const data = reactive({
    form: { 
        userId: '',
        password: '',
        confirmPassword: '',
        role: 'user' 
    },
    rules: {
        userId: [
            { required: true, message: '请输入账号', trigger: 'blur' },
            { min: 3, message: '账号最少3位', trigger: 'blur' },
        ],
        password: [
            { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        confirmPassword: [
            { required: true, message: '请再次确认密码', trigger: 'blur' },
            { validator: validatePass, trigger: 'blur' }
        ],
    }
})

const register = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            request.post('/register', data.form).then(res => {
                if (res.code === '200') {
                    sessionStorage.setItem("currentUser", data.form.userId)
                    sessionStorage.setItem("code_" + data.form.userId, JSON.stringify(res.data || {}))
                    ElMessage.success('注册成功')
                    router.push('/login')
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })
}
</script>

<style scoped>
.register-container {
    width: 100%;
    height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background: linear-gradient(135deg, #248243 0%, #0a5d26 100%);
    overflow: hidden;
}

.register-box {
    width: 900px;
    height: 550px;
    background-color: #fff;
    border-radius: 15px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
    display: flex;
    overflow: hidden;
}

.register-left {
    flex: 1;
    background-image: url("@/assets/image/register.png");
    background-size: cover;
    background-position: center;
    position: relative;
}

.register-left::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.2);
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

.register-right {
    width: 400px;
    padding: 50px;
    display: flex;
    align-items: center;
}

.register-form {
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

.register-btn {
    width: 100%;
    height: 45px;
    font-size: 16px;
    font-weight: bold;
    border-radius: 8px;
    background: linear-gradient(to right, #248243, #0a5d26);
    border: none;
    transition: all 0.3s;
}

.register-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(36, 130, 67, 0.4);
}

.login-link {
    margin-top: 20px;
    text-align: center;
    font-size: 14px;
    color: #666;
}

.login-link a {
    color: #248243;
    text-decoration: none;
    font-weight: bold;
}

.login-link a:hover {
    text-decoration: underline;
}

:deep(.el-input__wrapper) {
    border-radius: 8px;
}
</style>