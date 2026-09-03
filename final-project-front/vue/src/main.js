

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import '../src/assets/css/globle.css'
const app = createApp(App)
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import {zhCn} from "element-plus/es/locale/index";

import * as ElementPlusIconsVue from '@element-plus/icons-vue'
app.use(router)
app.use(ElementPlus,{
    locale:zhCn,
})
app.mount('#app')
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}