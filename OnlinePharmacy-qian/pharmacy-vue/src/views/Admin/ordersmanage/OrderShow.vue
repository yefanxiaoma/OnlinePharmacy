<template>
  <el-container class="order-detail-container">
    <el-header class="order-header">
      <div class="header-content">
        <div class="logo-area">
          <el-image
              class="logo"
              :src="require('@/image/logo.png')"
              fit="contain"
          />
        </div>
        <div class="nav-area">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item :to="{ path: '/Classify' }">订单列表</el-breadcrumb-item>
            <el-breadcrumb-item>订单详情</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </div>
    </el-header>

    <el-main class="order-main">
      <!-- 订单状态卡片 -->
      <el-card class="status-card" shadow="never">
        <div class="status-content">
          <div class="status-info">
            <span class="order-number">订单编号：{{ orderId }}</span>
            <el-tag :type="status | statusTypeFilter" class="status-tag">
              {{ status | statusTextFilter }}
            </el-tag>
          </div>
        </div>
      </el-card>

      <!-- 收货信息卡片 -->
      <el-card class="address-card" shadow="never">
        <div slot="header" class="card-header">
          <span>收货信息</span>
        </div>
        <div v-if="addressTableData && addressTableData.length" class="address-content">
          <div class="address-item">
            <div class="address-line">
              <span class="label">收货人：</span>
              <span class="value">{{ addressTableData[0].username }}</span>
            </div>
            <div class="address-line">
              <span class="label">联系电话：</span>
              <span class="value">{{ addressTableData[0].mobile }}</span>
            </div>
            <div class="address-line">
              <span class="label">收货地址：</span>
              <span class="value">{{ addressTableData[0].province }} {{ addressTableData[0].city }} {{ addressTableData[0].district }} {{ addressTableData[0].detail }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-address">
          暂无收货地址信息
        </div>
      </el-card>

      <!-- 商品信息卡片 -->
      <el-card class="product-card" shadow="never">
        <div slot="header" class="card-header">
          <span>商品信息</span>
        </div>
        <el-table
            :data="tableData"
            style="width: 100%"
            class="product-table"
            :show-header="tableData.length > 0"
            :empty-text="'暂无商品信息'"
        >
          <el-table-column label="商品" width="400">
            <template #default="{row}">
              <div class="product-info">
                <el-image
                    :src="require(`@/image/${row.image}`)"
                    class="product-image"
                    fit="contain"
                />
                <div class="product-detail">
                  <div class="product-name">{{ row.name }}</div>
                  <div class="product-spec">规格：{{ row.spec || '默认规格' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="单价" align="center" width="120">
            <template #default="{row}">
              <span class="price">¥{{ row.price.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" align="center" width="120">
            <template #default="{row}">
              <span class="quantity">x{{ row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column label="小计" align="center" width="120">
            <template #default="{row}">
              <span class="subtotal">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>

        <div class="order-summary">
          <div class="summary-line">
            <span class="label">商品总数：</span>
            <span class="value">{{ tableData.reduce((sum, item) => sum + item.quantity, 0) }}件</span>
          </div>
          <div class="summary-line">
            <span class="label">商品总价：</span>
            <span class="value">¥{{ tableData.reduce((sum, item) => sum + (item.price * item.quantity), 0).toFixed(2) }}</span>
          </div>
          <div class="summary-line total">
            <span class="label">应付总额：</span>
            <span class="value">¥{{ tableData.reduce((sum, item) => sum + (item.price * item.quantity), 0).toFixed(2) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 订单操作栏 -->
      <div class="order-actions">
        <el-button @click="$router.go(-1)">返回订单列表</el-button>
      </div>
    </el-main>
  </el-container>
</template>

<script>
export default {
  name: "OrderShow",
  data() {
    return {
      form: {},
      tableData: [],
      addressTableData: [],
      orderId: '',
      status: '',
      useraddressId: '',
    }
  },
  filters: {
    statusTypeFilter(status) {
      const map = {
        0: 'info',
        1: 'warning',
        2: 'success',
        3: 'danger',
        4: 'danger',
        5: 'danger',
      }
      return map[status] || 'info'
    },
    statusTextFilter(status) {
      const map = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '待评价',
        4: '已取消',
        5: '已超时',
      }
      return map[status] || '未知状态'
    }
  },
  mounted() {
    this.orderId = this.$route.query.orderId;
    this.status = this.$route.query.status;
    this.loadPost();
    this.AddressloadPost();
  },
  methods: {
    loadPost() {
      this.$axios.post(this.$HttpUrl + "/orderItems/list", {orderId: this.orderId})
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.tableData = res.data;
            }
          })
          .catch(error => {
            console.log('获取数据失败', error);
            this.$message.error('获取订单商品信息失败');
          });
    },
    AddressloadPost() {
      this.$axios.post(this.$HttpUrl + "/orders/listAddress", {orderId: this.orderId})
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.addressTableData = res.data;
            }
          })
          .catch(error => {
            console.log('获取数据失败', error);
            this.$message.error('获取收货地址信息失败');
          });
    },
  }
}
</script>

<style scoped>
.order-detail-container {
  min-height: 100vh;
  background-color: #f5f7fa;

  .order-header {
    height: 80px;
    background-color: #409EFF;
    padding: 0;

    .header-content {
      height: 100%;
      max-width: 1200px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 20px;

      .logo-area {
        .logo {
          width: 310px;
          height: 60px;
        }
      }

      .nav-area {
        ::v-deep .el-breadcrumb {
          font-size: 16px;

          .el-breadcrumb__item {
            .el-breadcrumb__inner {
              color: white;

              &.is-link {
                &:hover {
                  color: #e6f7ff;
                }
              }
            }

            &:last-child {
              .el-breadcrumb__inner {
                color: #e6f7ff;
                font-weight: bold;
              }
            }
          }
        }
      }
    }
  }

  .order-main {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;

    .status-card {
      margin-bottom: 20px;
      border-radius: 4px;

      .status-content {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .status-info {
          display: flex;
          align-items: center;

          .order-number {
            font-size: 16px;
            font-weight: bold;
            margin-right: 20px;
          }

          .status-tag {
            font-size: 14px;
            padding: 5px 10px;
          }
        }
      }
    }

    .address-card, .product-card {
      margin-bottom: 20px;
      border-radius: 4px;

      .card-header {
        font-size: 16px;
        font-weight: bold;
        color: #333;
        padding: 12px 20px;
        border-bottom: 1px solid #ebeef5;
      }

      .address-content {
        padding: 20px;

        .address-item {
          .address-line {
            margin-bottom: 10px;
            font-size: 14px;

            &:last-child {
              margin-bottom: 0;
            }

            .label {
              color: #909399;
              width: 80px;
              display: inline-block;
            }

            .value {
              color: #606266;
            }
          }
        }
      }

      .empty-address {
        padding: 20px;
        text-align: center;
        color: #909399;
        font-size: 14px;
      }
    }

    .product-card {
      .product-table {
        ::v-deep .el-table__row {
          td {
            padding: 10px 0;
          }
        }

        .product-info {
          display: flex;
          align-items: center;

          .product-image {
            width: 60px;
            height: 60px;
            margin-right: 15px;
            border: 1px solid #ebeef5;
            border-radius: 4px;
          }

          .product-detail {
            .product-name {
              font-size: 14px;
              color: #303133;
              margin-bottom: 5px;
              line-height: 1.4;
              display: -webkit-box;
              -webkit-box-orient: vertical;
              -webkit-line-clamp: 2;
              overflow: hidden;
            }

            .product-spec {
              font-size: 12px;
              color: #909399;
            }
          }
        }

        .price, .subtotal {
          font-weight: bold;
          color: #f56c6c;
        }

        .quantity {
          color: #606266;
        }
      }

      .order-summary {
        margin-top: 20px;
        padding: 15px 20px;
        background-color: #f9f9f9;
        border-radius: 4px;
        text-align: right;

        .summary-line {
          margin-bottom: 10px;
          font-size: 14px;

          .label {
            color: #606266;
            margin-right: 10px;
          }

          .value {
            color: #303133;
            min-width: 100px;
            display: inline-block;
            text-align: left;
          }

          &.total {
            .value {
              font-size: 18px;
              font-weight: bold;
              color: #f56c6c;
            }
          }
        }
      }
    }

    .order-actions {
      text-align: center;
      margin-top: 30px;

      .el-button {
        width: 200px;
      }
    }
  }
}

@media print {
  .order-header, .status-card, .order-actions {
    display: none !important;
  }

  .order-detail-container {
    background-color: white !important;
  }

  .address-card, .product-card {
    box-shadow: none !important;
    border: 1px solid #ddd !important;
  }
}
</style>