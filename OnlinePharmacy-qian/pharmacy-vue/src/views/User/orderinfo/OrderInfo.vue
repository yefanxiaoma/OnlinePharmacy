<template>
  <el-container>
    <el-header style="padding: 0; margin: 0; height: 56px">
      <Header></Header>
    </el-header>
    <ReturnHome></ReturnHome>
    <el-main style="padding:0;overflow: hidden">
  <div>
    <div style="display: flex;justify-content: center">
      <div style="width: 200px;height: 650px;margin-top: 10px">
        <Aside></Aside>
      </div>
      <div class="order-container">
        <div class="order-filter">
          <el-button type="text" @click="goToOrderInfo"><h2>全部订单</h2></el-button>
          <el-button
              v-for="filter in filters"
              :key="filter.status"
              type="text"
              @click="fetchOrders(filter.status)"
          >
            {{ filter.label }}(<span style="color: red">{{ filter.count }}</span>)
          </el-button>
        </div>

        <el-table
            :data="tableData"
            height="600px"
        >
          <el-table-column label="下单人" width="120">
            <template #default>{{ user.name || user.userno }}</template>
          </el-table-column>

          <el-table-column label="订单状态" width="140">
            <template #default="{row}">
              <el-tag :type="statusTagType[row.status]">
                {{ statusText[row.status] || '未知状态' }}
                <countdown
                    v-if="row.status === 0 && row.expireTime"
                    :value="new Date(row.expireTime).getTime()"
                    @finish="handleOrderTimeout(row)"
                />
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="orderDate" label="下单时间" width="220" />

          <el-table-column prop="totalPrice" label="订单金额(元)" width="120" />

          <el-table-column label="操作">
            <template #default="{row}">
              <el-button type="text" @click="viewOrderDetails(row)">订单详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
 </div>
    </el-main>
    <el-footer>
      <Footer></Footer>
    </el-footer>
  </el-container>
</template>

<script>
 import Header from "@/components/Header.vue";
 import ReturnHome from "@/components/ReturnHome.vue";
 import Footer from "@/components/Footer.vue"
 import Aside from "@/components/Aside.vue";
 import Countdown from "@/components/Countdown.vue";
 export default {
   name: "OrderInfo",
   components: {Countdown, ReturnHome, Aside, Header, Footer },
   data() {
     return {
       tableData: [],
       user: {},
       status: null,
       pollInterval: null,
       statusText: ['待付款', '待发货', '待收货', '待评价', '已取消', '已超时'],
       statusTagType: {
         0: 'danger',  // 待付款
         1: 'warning', // 待发货
         2: 'primary', // 待收货
         3: '',        // 待评价
         4: 'info',    // 已取消
         5: 'danger'   // 已超时
       }
     }
   },
   computed: {
     filters() {
       return [
         { status: 0, label: '待付款', count: this.getOrderCount(0) },
         { status: 1, label: '待发货', count: this.getOrderCount(1) },
         { status: 2, label: '待收货', count: this.getOrderCount(2) },
         { status: 3, label: '待评价', count: this.getOrderCount(3) },
         { status: 5, label: '已超时', count: this.getOrderCount(5) }
       ]
     }
   },
   mounted() {
     this.initUser()
     this.loadOrders()
     this.startPolling()
   },
   beforeDestroy() {
     this.stopPolling()
   },
   methods: {
     initUser() {
       this.user = JSON.parse(sessionStorage.getItem('CurUser')) || {}
     },

     formatOrderDate(orderDate) {
       if (!orderDate) return ''
       const date = new Date(orderDate)
       const formatted = date.toLocaleString('zh-CN', {
         year: 'numeric',
         month: '2-digit',
         day: '2-digit',
         hour: '2-digit',
         minute: '2-digit',
         second: '2-digit',
         hour12: false
       })
       // 2025/03/29 14:30:15 → 2025年03月29日 14:30:15
       return formatted
           .replace(/(\d+)\/(\d+)\/(\d+)/, '$1年$2月$3日')
     },
     getOrderCount(status) {
       return this.tableData.filter(order => order.status === status).length
     },

     async loadOrders() {
       try {
         const url = this.status !== null
             ? "/orders/listType"
             : "/orders/list"
         const params = this.status !== null
             ? { userId: this.user.id, status: this.status }
             : { id: this.user.id }

         const res = await this.$axios.post(this.$HttpUrl + url, params)
         if (res.data?.code === 200) {
           this.tableData = res.data.data.map(order => ({
             ...order,
             orderDate: this.formatOrderDate(order.orderDate)
           }))
         }
       } catch (error) {
         console.error('获取订单失败:', error)
         this.$message.error('获取订单数据失败')
       }
     },

     fetchOrders(status) {
       this.status = status
       this.loadOrders()
     },

     viewOrderDetails(order) {
       this.$router.push({
         path: '/orders/orderdetail',
         query: {
           orderId: order.orderId,
           status: order.status,
         },
       })
     },
     handleOrderTimeout(order) {
       // 构造请求参数
       const params = {
         id: order.orderId, // 使用当前订单的ID
         status: 5     // 设置状态为5(超时状态)
       };
       // 发送请求到统一接口
       this.$axios.put(`${this.$HttpUrl}/orders/updateStatus`, params)
           .then(res => res.data)
           .then(res => {
             if (res.code === 200) {

               this.loadOrders()
             } else {

               this.$message.error(res.message || "订单状态更新失败");
             }
           })
           .catch(error => {
             console.error("请求失败:", error);
             this.$message.error("网络错误，请稍后重试");
           });
     },
     goToOrderInfo() {
       this.status = null
       this.loadOrders()
     },

     startPolling() {
       this.pollInterval = setInterval(() => {
         this.loadOrders()
       }, 300000) // 每1分钟轮询一次
     },
     stopPolling() {
       if (this.pollInterval) {
         clearInterval(this.pollInterval)
         this.pollInterval = null
       }
     }
   }
 }
</script>

<style scoped>
.order-container {
  display: flex;
  flex-direction: column;
  width: 800px;
}

.order-filter {
  margin-bottom: 20px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.order-filter .el-button {
  margin-right: 15px;
  padding: 0 10px;
}

.el-table {
  margin-top: 20px;
}
</style>