<template>
  <el-container>
    <el-header style="height: 56px">
      <Header></Header>
    </el-header>

    <!-- 顶部导航栏 -->
    <div class="top-nav">
      <div class="nav-content">
        <el-image
            style="width: 200px; height: 60px"
            :src="require('@/image/logo.png')"
            fit="contain"
        ></el-image>
        <div class="nav-links">
          <router-link to="/orders/orderinfo" class="nav-link">
            <i class="el-icon-arrow-left"></i> 返回订单
          </router-link>
          <router-link to="/" class="nav-link">
            <i class="el-icon-s-home"></i> 首页
          </router-link>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div id="order-container" class="order-container">
      <!-- 订单概览卡片 -->
      <el-card class="order-overview">
        <div slot="header" class="order-header">
          <span>订单号: {{orderId}}</span>
          <div>
            <el-button type="primary" size="small" @click="handlePrint">打印订单</el-button>
            <el-button size="small" @click="handleContact">联系客服</el-button>
          </div>
        </div>

        <!-- 收货地址卡片 -->
        <el-card shadow="never" class="address-card">
          <div v-if="addressTableData && addressTableData.length" class="address-content">
            <div v-for="item in addressTableData" :key="item.id" class="address-item">
              <div class="address-title">
                <i class="el-icon-location"></i>
                <span>收货地址</span>
                <el-button
                    type="text"
                    size="mini"
                    @click="selectedAddress"
                    :disabled="ifShow"
                    class="edit-btn"
                >
                  修改地址 (剩余{{number}}次)
                </el-button>
              </div>
              <div class="address-details">
                <div class="address-row">
                  <span class="address-label">收货人：</span>
                  <span>{{ item.username }}</span>
                </div>
                <div class="address-row">
                  <span class="address-label">联系方式：</span>
                  <span>{{ item.mobile }}</span>
                </div>
                <div class="address-row">
                  <span class="address-label">收货地址：</span>
                  <span>{{ item.province }} {{ item.city }} {{ item.district }} {{ item.detail }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-card>

      <!-- 商品信息卡片 -->
      <el-card class="product-card">
        <div slot="header" class="product-header">
          <span>商品信息</span>
        </div>
        <el-table
            :data="tableData"
            style="width: 100%"
            class="product-table"
            :show-header="false"
        >
          <el-table-column width="60">
            <template #default="scope">
              <el-image
                  :src="require(`@/image/${scope.row.image}`)"
                  style="width: 50px; height: 50px;"
                  fit="contain"
              ></el-image>
            </template>
          </el-table-column>
          <el-table-column>
            <template #default="scope">
              <div class="product-name">{{ scope.row.name }}</div>
            </template>
          </el-table-column>
          <el-table-column width="100" align="right">
            <template #default="scope">
              <div class="product-price">¥{{ scope.row.price }}</div>
            </template>
          </el-table-column>
          <el-table-column width="80" align="center">
            <template #default="scope">
              <div class="product-quantity">x{{ scope.row.quantity }}</div>
            </template>
          </el-table-column>
          <el-table-column width="100" align="right">
            <template #default="scope">
              <div class="product-total">¥{{ scope.row.totalPrice }}</div>
            </template>
          </el-table-column>
        </el-table>

        <!-- 订单操作 -->
        <div class="order-actions">
          <div class="order-total">
            实付款：<span class="total-price">¥{{ AlltotalPrice }}</span>
          </div>
          <div class="action-buttons">
            <el-button
                v-if="status === '0'"
                type="primary"
                size="medium"
                @click="handlePayment"
            >立即支付</el-button>
            <el-button
                v-else-if="status === '2'"
                type="success"
                size="medium"
                @click="confirmReceipt"
            >确认收货</el-button>
            <el-tag v-else :type="statusTagType">{{statusText}}</el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 支付方式对话框 -->
    <el-dialog
        title="选择支付方式"
        :visible.sync="centerDialogVisible"
        width="500px"
        center>
      <div class="payment-options">
        <div
            v-for="(option, index) in paymentOptions"
            :key="index"
            class="payment-option"
            :class="{ 'payment-option-active': selectedPayment === option.name }"
            @click="selectPayment(option.name)"
        >
          <el-image
              :src="option.imageUrl"
              :alt="option.name"
              class="payment-image"
          ></el-image>
          <div class="payment-name">{{option.name}}</div>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </span>
    </el-dialog>

    <!-- 确认收货对话框 -->
    <el-dialog
        title="确认收货"
        :visible.sync="DialogVisible"
        width="400px"
        center>
      <div style="text-align: center; padding: 20px 0;">
        <i class="el-icon-question" style="font-size: 36px; color: #409EFF;"></i>
        <h3 style="margin: 15px 0;">已收到商品，是否确认收货？</h3>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="DialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmed">确 认</el-button>
      </span>
    </el-dialog>

    <!-- 地址选择对话框 -->
    <el-dialog
        title="选择收货地址"
        :visible.sync="AddDialogVisible"
        width="800px"
        center>
      <el-table
          :data="address.filter(item => !item.deleted)"
          style="width: 100%"
          @row-click="selectAddress"
          class="address-table"
      >
        <el-table-column
            prop="username"
            label="姓名"
            width="100">
        </el-table-column>
        <el-table-column
            prop="mobile"
            label="手机号码"
            width="150">
        </el-table-column>
        <el-table-column
            label="收货地址"
            min-width="300">
          <template #default="scope">
            {{ scope.row.province }} {{ scope.row.city }} {{ scope.row.district }} {{ scope.row.detail }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button
                @click.native.stop="selectAddress(scope.row)"
                type="primary"
                size="small">选择</el-button>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="AddDialogVisible = false">取 消</el-button>
      </span>
    </el-dialog>

    <!-- 修改地址确认对话框 -->
    <el-dialog
        title="修改收货地址"
        :visible.sync="Visible"
        width="400px"
        center>
      <div style="text-align: center; padding: 10px 0;">
        <i class="el-icon-warning" style="font-size: 36px; color: #E6A23C;"></i>
        <p style="margin: 15px 0; font-size: 16px;">您确定要修改收货地址吗？</p>
        <p style="color: #F56C6C;">剩余修改次数: {{number}}次</p>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="Visible = false">取 消</el-button>
        <el-button @click="changeAddress" type="primary">确 定</el-button>
      </span>
    </el-dialog>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";

export default {
  name:"OrderDetail",
  components: {Header},
  data(){
    return{
      form:{},
      numberData:[],
      tableData:[],
      addressTableData:[],
      address:[],
      orderId:'',
      status:'',
      number:0,
      useraddressId:'',
      AlltotalPrice:0,
      AddDialogVisible:false,
      centerDialogVisible: false,
      DialogVisible:false,
      Visible:false,
      AddressSelected:null,
      selectedPayment: '',
      paymentOptions: [
        { name: '支付宝', imageUrl: require('@/image/支付宝支付.png') },
        { name: '微信支付', imageUrl: require('@/image/微信支付.jpg') },
      ],
    }
  },
  computed: {
    ifShow() {
      return this.status === '2' || this.status === '3' || this.status === '5';
    },
    statusText() {
      switch(this.status) {
        case '0': return '待付款';
        case '1': return '待发货';
        case '2': return '待收货';
        case '3': return '已完成';
        default: return '已取消';
      }
    },
    statusTagType() {
      switch(this.status) {
        case '0': return 'danger';
        case '1': return 'warning';
        case '2': return 'primary';
        case '3': return 'success';
        default: return 'info';
      }
    }
  },
  mounted() {
    this.user = JSON.parse(sessionStorage.getItem('CurUser'));
    this.loadPost()
    this.AddressloadPost()
    this.loadPostNumber()
  },
  methods:{
    loadPostNumber(){
      this.$axios.post(this.$HttpUrl+"/orders/listnumber",{ orderId: this.orderId }).then(res=>res.data)
          .then(res=>{
            if(res.code === 200){
              this.numberData = res.data;
              this.number = this.numberData[0].number
            }
          }).catch(error=>{
        console.error('数据获取失败',error)
      })
    },
    loadPost(){
      this.$axios.get(this.$HttpUrl + "/orders/orderdetail", {
        params: {
          orderId: this.orderId,
          status: this.status,
          userId:this.user.id
        }
      }).then(res => res.data)
          .then(res=> {
            if(res.code === 200){
              this.$axios.post(this.$HttpUrl+"/orderItems/list",{orderId:this.orderId}).then(res=>res.data).then(res=>{
                if(res.code === 200){
                  this.tableData = res.data
                  // 计算总金额
                  this.AlltotalPrice = this.tableData.reduce((total, item) => {
                    return total + (item.price * item.quantity);
                  }, 0).toFixed(2);
                }
              }).catch(error=>{
                console.log('获取数据失败',error)
              })
            }else {
              window.location.href = '/404'
            }
          }).catch(error => {
        console.error('get请求异常',error)
      });
    },
    AddressloadPost(){
      this.$axios.post(this.$HttpUrl+"/orders/listAddress",{orderId:this.orderId}).then(res=>res.data).then(res=>{
        if(res.code === 200){
          this.addressTableData = res.data
        }
      }).catch(error=>{
        console.log('获取数据失败',error)
      })
    },
    handlePayment() {
      this.centerDialogVisible = true
    },
    confirmReceipt(){
      this.DialogVisible = true
    },
    selectPayment(paymentName) {
      this.selectedPayment = paymentName;
    },
    save(){
      this.$axios.post(this.$HttpUrl + "/orders/pay?id="+this.orderId,
      ).then(res=>res.data).then(res=>{
        if (res.code === 200){
          this.$message.success('支付成功')
          this.centerDialogVisible = false
          this.$router.push('/orders/orderinfo');
        }
      }).catch(error=> {
        this.$message.error('付款失败')
      })
    },
    confirmed(){
      const params = {
        id: this.orderId,
        status: 3
      };
      this.$axios.put(`${this.$HttpUrl}/orders/updateStatus`, params)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success("收货成功");
              this.DialogVisible = false
              this.$router.push('/orders/orderinfo');
            } else {
              this.$message.error(res.message || "收货失败");
            }
          })
          .catch(error => {
            console.error("请求失败:", error);
            this.$message.error("网络错误，请稍后重试");
          });
    },
    selectedAddress(){
      if(this.number>0) {
        this.$axios.post(this.$HttpUrl + "/userAddress/list", {id: this.user.id}).then(res => res.data)
            .then(res => {
              if (res.code === 200) {
                this.address = res.data;
                this.AddDialogVisible = true
              }
            }).catch(error => {
          console.error('数据获取失败', error)
        })
      }else {
        this.$message.error('您已经无修改地址次数')
      }
    },
    selectAddress(address) {
      this.Visible = true;
      this.AddressSelected = address.id
    },
    changeAddress(){
      this.$axios.post(this.$HttpUrl+"/orders/changeAddress",{orderId:this.orderId,useraddressId:this.AddressSelected,number:this.number})
          .then(res=>res.data).then(res=>{
        if(res.code === 200){
          this.$message.success('修改地址成功')
          this.number = this.number - 1;
          this.Visible = false
          this.AddDialogVisible = false
          window.location.reload()
        } else {
          window.location.reload()
          this.$message.error('修改失败,订单已超时或地址不存在')
        }
      }).catch(error => {
        window.location.reload()
        this.$message.error('请求后端失败')
      })
    },
    handlePrint() {
      document.body.innerHTML = document.getElementById('order-container').innerHTML;
      window.print();
      // 刷新
      window.location.reload()
    },
    handleContact() {
      this.$message.info('客服电话：400-123-4567');
    }
  },
  created() {
    this.orderId = this.$route.query.orderId;
    this.status = this.$route.query.status;
  }
}
</script>

<style scoped>
/* 顶部导航栏样式 */
.top-nav {
  background-color: #409EFF;
  padding: 10px 0;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.nav-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.nav-links {
  display: flex;
  gap: 30px;
}

.nav-link {
  color: white;
  text-decoration: none;
  font-size: 16px;
  display: flex;
  align-items: center;
}

.nav-link i {
  margin-right: 5px;
}

.nav-link:hover {
  color: #ecf5ff;
}

/* 主内容区样式 */
.order-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

/* 订单概览卡片 */
.order-overview {
  margin-bottom: 20px;
  border-radius: 8px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

/* 地址卡片样式 */
.address-card {
  margin-top: 10px;
  border: none;
}

.address-content {
  padding: 10px;
}

.address-item {
  position: relative;
}

.address-title {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  font-size: 16px;
  color: #333;
}

.address-title i {
  margin-right: 8px;
  color: #409EFF;
  font-size: 18px;
}

.edit-btn {
  margin-left: auto;
  color: #409EFF;
}

.address-details {
  padding-left: 26px;
}

.address-row {
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.5;
}

.address-label {
  color: #999;
  min-width: 70px;
  display: inline-block;
}

/* 商品卡片样式 */
.product-card {
  border-radius: 8px;
}

.product-header {
  font-size: 16px;
  font-weight: bold;
}

.product-table {
  border: none;
}

.product-table::before {
  display: none;
}

.product-name {
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

.product-price, .product-total {
  color: #F56C6C;
  font-weight: bold;
}

.product-quantity {
  color: #666;
}

/* 订单操作区域 */
.order-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.order-total {
  margin-right: 30px;
  font-size: 14px;
}

.total-price {
  font-size: 18px;
  color: #F56C6C;
  font-weight: bold;
}

/* 支付方式选择 */
.payment-options {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 20px;
}

.payment-option {
  width: 180px;
  padding: 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-option:hover {
  border-color: #409EFF;
}

.payment-option-active {
  border-color: #409EFF;
  background-color: #f5f7fa;
}

.payment-image {
  width: 120px;
  height: 120px;
  margin-bottom: 10px;
}

.payment-name {
  font-size: 16px;
  color: #333;
}

/* 地址表格样式 */
.address-table {
  cursor: pointer;
}

.address-table .el-table__row:hover {
  background-color: #f5f7fa;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .nav-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .nav-links {
    margin-top: 10px;
    width: 100%;
    justify-content: space-around;
  }

  .order-actions {
    flex-direction: column;
    align-items: flex-end;
  }

  .order-total {
    margin-right: 0;
    margin-bottom: 15px;
  }

  .payment-options {
    flex-direction: column;
    align-items: center;
  }
}
</style>