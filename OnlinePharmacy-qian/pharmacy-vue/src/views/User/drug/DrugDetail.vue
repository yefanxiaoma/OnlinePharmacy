<template>
  <el-container style="display: flex;height: 100%">
    <el-header style="padding: 0; margin: 0; height: 56px">
      <Header></Header>
    </el-header>

    <el-main class="detail-main">
      <div class="breadcrumb-container">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>药品详情</el-breadcrumb-item>
          <div v-if="!tableData[0].deleted">
          <el-breadcrumb-item>{{ tableData[0]?.genericName  || '药品' }}</el-breadcrumb-item>
          </div>
        </el-breadcrumb>
      </div>

      <div class="drug-content" v-if="tableData && tableData.length && !tableData[0].deleted ">
        <div class="drug-gallery">
          <el-image
              :src="require(`@/image/${tableData[0].image}`)"
              :preview-src-list="[require(`@/image/${tableData[0].image}`)]"
              fit="contain"
              class="main-image">
          </el-image>
        </div>

        <div class="drug-info">
          <h1 class="drug-title">{{ tableData[0].genericName }}</h1>
          <div class="drug-subtitle">{{ tableData[0].name }}</div>

          <div class="price-section">
            <span class="price-label">价格：</span>
            <span class="price-value">¥{{ tableData[0].price }}</span>
          </div>

          <div class="spec-section">
            <div class="spec-item">
              <span class="spec-label">规格：</span>
              <el-button>
                <span class="spec-value">{{ tableData[0].specification }}</span>
              </el-button>

            </div>
            <div class="spec-item">
              <span class="spec-label">剂型：</span>
              <span class="spec-value">{{ tableData[0].dosageForm }}</span>
            </div>
            <div class="spec-item">
              <span class="spec-label">用法：</span>
              <span class="spec-value">{{ tableData[0].routeOfAdministration }}</span>
            </div>
          </div>

          <div class="quantity-section">
            <span class="quantity-label">数量：</span>
            <el-input-number
                v-model="num"
                :min="1"
                :max="200"
                size="medium"
                controls-position="right"
                class="quantity-input"></el-input-number>
          </div>

          <div class="action-buttons" v-if="tableData[0].status === 1">
            <el-button
                type="primary"
                size="medium"
                class="action-btn"
                v-if="tableData[0].stockQuantity > 0"
                @click="addToCart(tableData[0])">
              <i class="el-icon-shopping-cart-2"></i> 加入购物车
            </el-button>
            <el-button
                type="danger"
                size="medium"
                class="action-btn"
                v-if="tableData[0].stockQuantity > 0"
                @click="dialogBuy(tableData[0])">
              <i class="el-icon-money"></i> 立即购买
            </el-button>
            <el-button
                type="danger"
                size="medium"
                class="action-btn"
                v-if="tableData[0].stockQuantity <= 0"
                disabled>
              <i class="el-icon-money"></i> 缺货中
            </el-button>
            <el-button
                type="warning"
                size="medium"
                class="action-btn"
                @click="toggleFavorite(tableData[0])">
              <i class="el-icon-star-off"></i> {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
          </div>
          <div v-else>
            <el-button
                type="info"
                size="medium"
                class="action-btn"
                disabled
                style="width: 400px; background-color: #c0c4cc; border-color: #c0c4cc;">
              <i class="el-icon-warning-outline"></i> 已下架
            </el-button>
          </div>
        </div>
      </div>

      <div class="drug-detail-tabs">
        <el-tabs type="border-card">
          <el-tab-pane label="药品详情" v-if="!tableData[0].deleted">
            <div class="detail-content">
              <h3>主要成分</h3>
              <p>{{ tableData[0]?.description || '暂无详情' }}</p>

              <h3>功能主治</h3>
              <p>{{ tableData[0]?.power || '暂无详情' }}</p>

              <h3>保质期</h3>
              <p>{{ tableData[0]?.expiryDate || '暂无详情' }}</p>
            </div>
          </el-tab-pane>
          <el-tab-pane label="使用说明">
            <div class="detail-content">
              <h3>用法用量</h3>
              <p>{{ tableData[0]?.usage || '请遵医嘱' }}</p>

              <h3>注意事项</h3>
              <p>{{ tableData[0]?.precautions || '请仔细阅读药品说明书或在医师指导下使用' }}</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 购买对话框 -->
      <el-dialog
          title="确认订单信息"
          :visible.sync="DialogVisible"
          width="800px"
          center>
        <div class="order-dialog-content">
          <div class="address-section">
            <h3>收货地址</h3>
            <div v-if="AddressSelected" class="selected-address">
              <div class="address-info">
                <span class="address-name">{{ AddressSelected.username }}</span>
                <span class="address-phone">{{ AddressSelected.mobile }}</span>
              </div>
              <div class="address-detail">
                {{ AddressSelected.province }}{{ AddressSelected.city }}{{ AddressSelected.district }}{{ AddressSelected.detail }}
              </div>
            </div>
            <el-button
                type="primary"
                size="small"
                plain
                @click="selectedAddress">
              {{ AddressSelected ? '更换地址' : '选择收货地址' }}
            </el-button>
          </div>

          <div class="medicine-section" v-if="tableData && tableData.length">
            <h3>商品信息</h3>
            <div class="medicine-card">
              <el-image
                  :src="require(`@/image/${tableData[0].image}`)"
                  class="medicine-image"
                  fit="contain"></el-image>
              <div class="medicine-info">
                <div class="medicine-name">{{ tableData[0].genericName }}</div>
                <div class="medicine-spec">{{ tableData[0].specification }}</div>
                <div class="medicine-price">¥{{ tableData[0].price }} x {{ num }}</div>
              </div>
            </div>
          </div>

          <div class="total-section">
            <span class="total-label">合计：</span>
            <span class="total-price">¥{{ totalPrice }}</span>
          </div>
        </div>

        <span slot="footer" class="dialog-footer">
          <el-button @click="DialogVisible = false">取消</el-button>
          <el-button type="primary" @click="toBuy(tableData[0])">提交订单</el-button>
        </span>
      </el-dialog>

      <!-- 地址选择对话框 -->
      <el-dialog
          title="选择收货地址"
          :visible.sync="AddressDialogVisible"
          width="850px"
          center>
        <el-table
            :data="address.filter(item => !item.deleted)"
            style="width: 100%"
           >
          <el-table-column
              prop="username"
              label="收货人"
              width="120">
          </el-table-column>
          <el-table-column
              prop="mobile"
              label="手机号码"
              width="150">
          </el-table-column>
          <el-table-column
              label="收货地址">
            <template #default="scope">
              {{ scope.row.province }}{{ scope.row.city }}{{ scope.row.district }}{{ scope.row.detail }}
            </template>
          </el-table-column>
          <el-table-column
              label="操作"
              width="120"
              align="center">
            <template #default="scope">
              <el-button
                  type="text"
                  @click="selectAddress(scope.row)">
                选择
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <span slot="footer" class="dialog-footer">
          <el-button @click="AddressDialogVisible = false">取消</el-button>
        </span>
      </el-dialog>
    </el-main>
    <el-footer class="detail-footer">
      <Footer />
    </el-footer>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import Footer from "@/components/Footer.vue"
export default {
  name:"DrugDetail",
  components: {Header,Footer},
  props:['id'],
  data(){
    return{
      tableData: [],
      num: 1,
      DialogVisible: false,
      AddressDialogVisible: false,
      AddressSelected: null,
      address: [],
      user: null,
      isFavorite: false,
      favoriteLoading: false,
      totalPrice: 0
    }
  },
  mounted() {
    this.loadPost();
    this.user = JSON.parse(sessionStorage.getItem('CurUser'));
    if (this.user) {
      this.checkFavorite();
    }
  },
  methods:{
    loadPost() {
      this.$axios.post(this.$HttpUrl + "/medication/list", { id: this.id })
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.tableData = res.data;
            }
          })
          .catch(error => {
            console.error('数据获取失败', error);
            this.$message.error('获取药品详情失败');
          });
    },
    checkFavorite() {
      if (!this.user || !this.user.id) return;

      this.$axios.get(this.$HttpUrl + '/favorites/check', {
        params: {
          userId: this.user.id,
          medicationId: this.id
        }
      }).then(res => {
        if (res.data.code === 200) {
          this.isFavorite = res.data.data;
        }
      });
    },
    toggleFavorite(item) {
      if (!this.user || !this.user.id) {
        this.$message.warning('请先登录');
        return;
      }
      this.favoriteLoading = true;
      this.$axios.post(this.$HttpUrl +'/favorites/toggle', {
        userId: this.user.id,
        medicationId: item.id
      }).then(res => {
        if (res.data.code === 200) {
          this.isFavorite = !this.isFavorite;
          this.$message.success(this.isFavorite ? '收藏成功' : '取消收藏成功');
        } else {
          this.$message.error(res.data.message);
        }
      }).catch(error => {
        this.$message.error('操作失败');
      }).finally(() => {
        this.favoriteLoading = false;
      });
    },
    doMod(item){
      this.$axios.post(this.$HttpUrl+"/Cart/update", {
        userId: this.user.id,
        medicationId: item.id,
        quantity: this.num,
      }).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message({message: "添加成功!", type: 'success'})
              this.loadPost()
            } else {
              this.$message({message: "添加失败!", type: 'error'})
            }
          })
    },
    dosumbit(item){
        this.$axios.post(this.$HttpUrl + "/orderItems/submit", {
          orderId:this.orderId,
          medicationId:item.id,
          quantity:this.num,
          price:item.price,
          totalPrice:this.totalPrice
        }).then(res=>res.data).then(res=>{
          if(res.code === 200){
            this.$message.success('您已提交订单，请去支付')
            this.$router.push("/orders/orderinfo")
          }
        }).catch(error=>{
          this.$message.error('数据上传失败')
        })
    },
    dialogBuy(item){
      if(this.user == null){
        this.$message.warning("请先登录")
      }else {
        this.totalPrice = (this.num * item.price).toFixed(2);
        this.DialogVisible = true
      }
    },
    toBuy(item){
       this.totalPrice = this.num * item.price;
      if (this.AddressSelected == null) {
        this.$message.warning("请先选择一个地址");
      } else {
        // 构造 medicationId 和 quantity 的对象
        const orderDetails = {
          medicationId: item.id,
          quantity: this.num
        };
        this.$axios.post(this.$HttpUrl + "/orders/submit", {
          userId: this.user.id,
          status:0,
          totalPrice: this.totalPrice,
          useraddressId: this.AddressSelected.id,
          orderDetails: [orderDetails],
          number:2,
        }).then(res => res.data).then(res => {
          if (res.code === 200) {
            this.orderId = res.data;
            this.dosumbit(item);
          }
        }).catch(error => {
          this.$message.error('提交订单失败')
        })
      }
    },
    doSave(item){
      const totalPrice = this.num * item.price;
      // 保存购物车
      this.$axios.post(this.$HttpUrl + "/Cart/save", {
        userId: this.user.id,
        medicationId: item.id,
        quantity: this.num,
        price: item.price,
        totalPrice:totalPrice
      }).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message({message: "添加成功!", type: 'success'})
              this.loadPost()
            } else {
              this.$message({message: "添加失败!", type: 'error'})
            }
          }).catch(error => {
        console.error("Error saving cart:", error);
        this.$message({ message: "添加失败!", type: 'error' });
      });
    },
    addToCart(item) {
      if(this.user == null){
        this.$message.warning("请先登录")
      }
      else {
      this.$axios.post(this.$HttpUrl+"/Cart/findId",{medicationId:item.id,userId:this.user.id}).then(res=>res.data)
          .then(res=> {
            if (res.code === 200) {
              /*
        * 如果已经加入购物车,重复添加只需要更改数量*/
              this.doMod(item);
            } else {
              // 如果未加入购物车, 添加新的购物车项
             this.doSave(item);
            }
          })
          .catch(error => {
            this.$message.error('添加失败');
          });
    }
    },
    selectedAddress(){
      this.$axios.post(this.$HttpUrl+"/userAddress/list",{ id: this.user.id }).then(res=>res.data)
          .then(res=>{
            /* 如果有数据就存到tableData*/
            if(res.code === 200){
              console.log(res.data)
              this.address = res.data;
              this.AddressDialogVisible = true
            }
          }).catch(error=>{
        console.error('数据获取失败',error)
      })
    },
    selectAddress(address) {
      this.AddressSelected = address; // 保存选中的地址
      this.AddressDialogVisible = false; // 关闭对话框
    }
  }
}
</script>

<style scoped>
.drug-detail-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.detail-header {
  padding: 0;
  height: 56px;
}

.detail-main {
  flex: 1;
  padding: 20px 10%;
  background-color: #f5f7fa;
}

.breadcrumb-container {
  margin-bottom: 20px;
}

.drug-content {
  display: flex;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
  margin-bottom: 20px;
}

.drug-gallery {
  width: 40%;
  padding-right: 30px;
}

.main-image {
  width: 100%;
  height: 400px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.drug-info {
  width: 60%;
}

.drug-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 5px;
}

.drug-subtitle {
  font-size: 16px;
  color: #999;
  margin-bottom: 20px;
}

.price-section {
  margin: 20px 0;
}

.price-label {
  font-size: 16px;
  color: #666;
}

.price-value {
  font-size: 28px;
  color: #f56c6c;
  font-weight: bold;
}

.spec-section {
  margin: 25px 0;
  padding: 15px 0;
  border-top: 1px dashed #eee;
  border-bottom: 1px dashed #eee;
}

.spec-item {
  margin: 10px 0;
  font-size: 14px;
}

.spec-label {
  color: #999;
  display: inline-block;
  width: 60px;
}

.spec-value {
  color: #333;
}

.quantity-section {
  margin: 25px 0;
  display: flex;
  align-items: center;
}

.quantity-label {
  font-size: 16px;
  color: #666;
  margin-right: 15px;
}

.quantity-input {
  width: 120px;
}

.action-buttons {
  margin-top: 30px;
}

.action-btn {
  width: 140px;
  margin-right: 15px;
  margin-bottom: 10px;
}

.drug-detail-tabs {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.detail-content {
  padding: 20px;
}

.detail-content h3 {
  color: #333;
  margin: 15px 0 10px;
  font-size: 18px;
}

.detail-content p {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

/* 订单对话框样式 */
.order-dialog-content {
  padding: 0 20px;
}

.address-section {
  margin-bottom: 30px;
}

.address-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
}

.selected-address {
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
  margin-bottom: 15px;
  border: 1px solid #eee;
}

.address-info {
  margin-bottom: 8px;
}

.address-name {
  font-weight: bold;
  margin-right: 15px;
}

.address-phone {
  color: #666;
}

.address-detail {
  color: #333;
}

.medicine-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
}

.medicine-card {
  display: flex;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
  margin-bottom: 20px;
}

.medicine-image {
  width: 80px;
  height: 80px;
  margin-right: 20px;
  border: 1px solid #eee;
}

.medicine-info {
  flex: 1;
}

.medicine-name {
  font-size: 16px;
  margin-bottom: 8px;
}

.medicine-spec {
  color: #999;
  font-size: 14px;
  margin-bottom: 8px;
}

.medicine-price {
  color: #f56c6c;
  font-weight: bold;
}

.total-section {
  text-align: right;
  padding: 15px 0;
  border-top: 1px solid #eee;
  margin-top: 20px;
}

.total-label {
  font-size: 16px;
  margin-right: 10px;
}

.total-price {
  font-size: 24px;
  color: #f56c6c;
  font-weight: bold;
}

.detail-footer {
  padding: 0;
}

@media (max-width: 992px) {
  .detail-main {
    padding: 20px 5%;
  }

  .drug-content {
    flex-direction: column;
  }

  .drug-gallery, .drug-info {
    width: 100%;
  }

  .drug-gallery {
    padding-right: 0;
    margin-bottom: 20px;
  }

  .action-btn {
    width: 80px;
    margin-right: 0;
    margin-bottom: 10px;
  }
}
</style>