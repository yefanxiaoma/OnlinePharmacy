import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import './assets/global.css'
import Element from "element-ui"
import "element-ui/lib/theme-chalk/index.css"
import axios from 'axios';
import  MD5 from 'js-md5';

Vue.config.productionTip = false
// 1. 挂载到 Vue 原型（供组件使用）
Vue.prototype.$axios=axios; //跨域处理插件
Vue.prototype.md5 = MD5;
Vue.prototype.$HttpUrl = 'http://localhost:8090'


Vue.use(Element)

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
