<template>
  <el-container>
    <el-header style="padding: 0; margin: 0; height: 56px">
      <Header></Header>
    </el-header>
    <el-main style="padding: 0">
      <ReturnHome></ReturnHome>
      <div style="display:flex;justify-content: center;">
        <div style="width: 200px;height: 500px;margin-top: 10px">
          <Aside></Aside>
        </div>
  <div class="cart-container">
    <el-steps :active="number" align-center class="steps">
      <el-step title="选择产品"></el-step>
      <el-step title="填写核对订单信息"></el-step>
      <el-step title="完成订单"></el-step>
    </el-steps>
    <div class="cart-content">
      <div class="table-wrapper">
        <el-table
            ref="multipleTable"
            :data="tableData"
            tooltip-effect="dark"
            height="100%"
            style="width: 100%"
            @selection-change="handleSelectionChange">
          <el-table-column
              type="selection"
              width="45"
              :selectable="checkSelectable">
          </el-table-column>
          <el-table-column
              label="商品信息"
              width="300px">
            <template slot-scope="scope">
              <div style="display: flex; align-items: center;">
                <el-image
                    :src="require(`@/image/${scope.row.image}`)"
                    style="width: 80px; height: 80px; margin-right: 10px;">
                </el-image>
                <span>{{ scope.row.medicationName }}</span>
                <span v-if="scope.row.status === 0" style="color: red; margin-left: 10px;">(已下架)</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
              prop="price"
              label="单价（元）"
              width="100">
          </el-table-column>
          <el-table-column
              prop="quantity"
              label="数量"
              width="160">
            <template slot-scope="scope">
              <el-input-number
                  v-model="scope.row.quantity"
                  @change="handleChange(scope.row)"
                  :min="1"
                  :max="200"
                  style="width: 130px"
                  :disabled="scope.row.status === 0">
              </el-input-number>
            </template>
          </el-table-column>
          <el-table-column
              prop="totalPrice"
              label="小计(元)"
              width="80">
          </el-table-column>
          <el-table-column
              prop="operate"
              label="操作"
             >
            <template #default="scope">
              <el-popconfirm
                  style="margin-left: 5px"
                  title="确定删除吗?"
                  @confirm="delete_cart(scope.row.id)">
                <el-button slot="reference" style="width: 70px;" type="danger">删除</el-button>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    <div style="margin-top: 20px;display: flex">
      <el-button type="primary" @click="allSelection">全选</el-button>
      <div style="margin-left: auto;">
        已选商品数量: <span style="color: red;font-weight: bold">{{ selectedCount }} </span>件
        总价:<span style="margin-left: 10px;color: red">￥{{ totalAmount }}</span>
      </div>
      <el-button type="primary" style="margin-left: auto;width: 150px" @click="selectedAddress">选择收货地址</el-button>
      <el-button type="success" style="width: 150px" @click="checkout">结算</el-button>
    </div>
  </div>
      <el-dialog
          title="选择收货地址"
          :visible.sync="DialogVisible"
          width="850px"
          center>
        <el-table
            :data="address.filter(item => !item.deleted)"
            style="width: 100%">
          <el-table-column
              prop="username"
              label="姓名"
              width="120">
          </el-table-column>
          <el-table-column
              prop="mobile"
              label="手机号码"
              width="150">
          </el-table-column>
          <el-table-column
              prop="province"
              label="省份"
              width="120">
          </el-table-column>
          <el-table-column
              prop="city"
              label="城市"
              width="120">
          </el-table-column>
          <el-table-column
              prop="district"
              label="区/县"
              width="120">
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button
                  @click="selectAddress(scope.row)"
                  type="primary"
                  size="small">选择</el-button>
            </template>
          </el-table-column>
        </el-table>
        <span slot="footer" class="dialog-footer">
        <el-button @click="DialogVisible = false">取 消</el-button>
      </span>
      </el-dialog>
      </div>
    </el-main>

  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import ReturnHome from "@/components/ReturnHome.vue";
import Aside from "@/components/Aside.vue";
import {iterator} from "core-js/stable/dom-collections";

export default {
  name:"ShoppingCart",
  components: {Aside, ReturnHome, Header},
  data(){
    return{
      number:1,
      address:[],
      tableData:[],
      id:'',
      orderId:'',
      ids:[],
      multipleSelection: [],
      submits:[],
      allSelected:false,
      selectedCount: 0, // 新增选中商品数量
      totalAmount: 0,   // 新增小计之和
      form:{},
      DialogVisible:false,
      AddressSelected:null,
    }
  },
  mounted() {
    this.user = JSON.parse(sessionStorage.getItem('CurUser'));
    this.loadPost();
  },
  methods: {
    iterator() {
      return iterator
    },
    checkSelectable(row) {
      // 只有当商品状态不为0时才可选
      return row.status !== 0;
    },
    loadPost() {
      this.id = this.user.id;
      const token = JSON.parse(sessionStorage.getItem('Token'));
      this.$axios.get(this.$HttpUrl + "/Cart/list", {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      }).then(res => res.data)
          .then(res => {
            /* 如果有数据就存到tableData*/
            if (res.code === 200) {
              this.tableData = res.data;
              console.log(this.tableData)
            }
            else {
              this.$message.error('获取数据失败')
            }
          }).catch(error=>{
            this.$message.error('数据传入失败')
      })
    },
    allSelection(){
      this.allSelected = !this.allSelected;
      this.$refs.multipleTable.clearSelection(); // 清空之前的选中
      if (this.allSelected) {
        this.tableData.forEach(item => {
          if(item.status === 1){
            this.$refs.multipleTable.toggleRowSelection(item, true);
          }
        });
      }
    },
    //计数器
    handleChange(row) {
       // 重新计算该行的 totalPrice,确保精确2位，返回数值类型
      row.totalPrice = parseFloat((row.quantity * row.price).toFixed(2));
      // 调用选中项重新统计总价
      this.handleSelectionChange(this.multipleSelection);
    },
    handleSelectionChange(val) {
      this.multipleSelection = val;
      const selectedCount = val.length;
      const totalAmount = val.reduce((sum, item) => {
        // 假设每个item都有一个totalPrice属性，计算所选商品总价之和
        return sum + item.totalPrice;
      }, 0).toFixed(2);
      this.selectedCount = selectedCount;
      this.totalAmount = parseFloat(totalAmount);
    },
    delete_cart(id) {
      this.$axios.get(this.$HttpUrl + "/Cart/delete?id="+id).then(res=>res.data).then(res=>{
        if (res.code === 200) {
          this.$message({message: "操作成功!", type: 'success'})
          this.loadPost()
        } else {
          this.$message({message: "操作失败!", type: 'error'})
        }
      })
    },
    dosumbit(orderId){
      this.submits = [];
      // 遍历 multipleSelection，将每个选中的商品信息添加到 submits 数组中
      this.multipleSelection.forEach(item => {
        this.submits.push({
          orderId: orderId,
          medicationId: item.medicationId,
          quantity: item.quantity,
          price: item.price,
          totalPrice: item.totalPrice
        });
      });
      this.submits.forEach(submitData => {
        this.$axios.post(this.$HttpUrl + "/orderItems/submit", submitData)
      });
    },
    checkout(){
      if(this.selectedCount  > 0) {
        if (this.AddressSelected == null) {
          this.$message.warning("请先选择一个地址");
        } else {
          // 构造 medicationId 和 quantity 的数组
          const orderDetails = this.multipleSelection.map(item => ({
            medicationId: item.medicationId,
            quantity: item.quantity
          }));
          this.$axios.post(this.$HttpUrl + "/orders/submit", {
            userId: this.user.id,
            status: 0,//支付状态
            totalPrice: this.totalAmount,
            useraddressId: this.AddressSelected.id,
            orderDetails: orderDetails,
            number:2,
          }).then(res => res.data).then(res => {
            if (res.code === 200) {
              this.orderId = res.data;
              this.dosumbit(this.orderId);
              this.number = 2
              this.$message.success('提交订单成功')
              //清空选择的药品
              this.clearCart();
              //跳转到支付订单页面
              this.$router.push("/orders/orderinfo")
            }
          }).catch(error => {
            this.$message.error('提交订单失败')
          })
        }
      }else {
        this.$message.warning("请先选择要购买的商品");
      }
    },
    clearCart() {
      const idsToDelete = this.multipleSelection.map(item => item.id);
      if (idsToDelete.length > 0) {
        this.$axios.post(this.$HttpUrl + "/Cart/deleteCarts", idsToDelete)
            .then(res => res.data).then(res => {
          if (res.code === 200) {
            this.loadPost(); // 重新加载购物车数据
          } else {
            this.$message.error('清空购物车失败');
          }
        }).catch(error => {
          this.$message.error('请求失败');
        });
      }
    },
    selectedAddress(){
      this.$axios.post(this.$HttpUrl+"/userAddress/list",{ id: this.user.id }).then(res=>res.data)
          .then(res=>{
            /* 如果有数据就存到tableData*/
            if(res.code === 200){
              this.address = res.data;
              this.DialogVisible = true
            }
          }).catch(error=>{
        console.error('数据获取失败',error)
      })
    },
    selectAddress(address) {
      this.AddressSelected = address; // 保存选中的地址
      this.DialogVisible = false; // 关闭对话框
    },
  },
}
</script>


<style scoped>
.cart-container {
  display: flex;
  flex-direction: column;
  width: 800px;

}
.steps {
  width: 100%;
  margin: 20px 0;
}
.table-wrapper {
  height: 571px; /* 固定高度，超出会出现滚动条 */
  overflow-y: hidden;
}
.item-details h3 {
  margin: 0;
  font-size: 1.2em;
}

.item-details p {
  margin: 5px 0 0;
  color: #666;
}
.payment-options {
  display: flex;
  justify-content: space-between; /* 横向排列 */
  margin-bottom: 20px;
}
.el-image {
  width: 300px; /* 设置图片宽度 */
  height: 200px; /* 设置图片高度 */
}
</style>