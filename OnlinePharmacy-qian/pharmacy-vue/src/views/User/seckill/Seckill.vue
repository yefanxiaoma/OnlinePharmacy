<template>
  <div class="seckill-container">
    <!-- 页面头部 -->
    <header class="seckill-header">
      <div class="header-content">
        <div class="logo">
          <i class="fas fa-pills"></i>
          <h1>药品秒杀专区</h1>
        </div>
        <div class="countdown">
          <div class="countdown-text">距本场秒杀结束</div>
          <div class="countdown-timer">
            <div class="time-unit">{{ countdown.hours }}</div>
            <div>:</div>
            <div class="time-unit">{{ countdown.minutes }}</div>
            <div>:</div>
            <div class="time-unit">{{ countdown.seconds }}</div>
          </div>
        </div>
      </div>
    </header>

    <!-- 秒杀商品区域 -->
    <section class="seckill-section">
      <div class="section-title">
        <i class="fas fa-bolt"></i>
        <h2>限时秒杀</h2>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <i class="fas fa-spinner fa-spin"></i>
        <p>正在加载药品信息...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="medications.length === 0" class="empty-state">
        <i class="fas fa-box-open"></i>
        <p>暂无秒杀药品</p>
      </div>

      <!-- 药品列表 -->
      <div v-else class="medication-grid">
        <div
            v-for="med in medications"
            :key="med.id"
            class="medication-card"
            :class="{ 'sold-out': med.stockQuantity <= 0 }"
        >
          <div class="card-header">
            <div class="image-container">
              <el-image
                  :src="getImageUrl(med.image)"
                  class="product-image"
                  fit="contain"
                  :preview-src-list="[getImageUrl(med.image)]"
              >
                <div slot="error" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
            <div v-if="med.stockQuantity < 10 && med.stockQuantity > 0" class="stock-badge">
              仅剩{{ med.stockQuantity }}件
            </div>
          </div>
          <div class="card-content">
            <h3 class="med-name">{{ med.name }}</h3>
            <div class="med-price">
              <span class="current-price">¥{{ med.price }}</span>
              <span class="original-price">¥{{ (med.price * 1.2).toFixed(2) }}</span>
            </div>
            <div class="stock-info">
              <span>库存: {{ med.stockQuantity }}件</span>
              <span>已售: {{ getSoldCount(med) }}件</span>
            </div>
            <div class="progress-bar">
              <div class="progress" :style="{ width: getSoldPercentage(med) + '%' }"></div>
            </div>
            <button
                class="seckill-btn"
                :class="{ 'sold-out': med.stockQuantity <= 0 }"
                :disabled="med.stockQuantity <= 0 || seckillLoading || med.deleted"
                @click="handleSeckillClick(med)"
            >
              {{ getButtonText(med) }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 秒杀结果弹窗 -->
    <el-dialog
        :title="dialogTitle"
        :visible.sync="showDialog"
        width="30%"
        center
    >
      <span>{{ dialogMessage }}</span>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="showDialog = false">确 定</el-button>
      </span>
    </el-dialog>

    <!-- 购买对话框 -->
    <el-dialog
        title="确认秒杀订单"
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
          <div v-else class="no-address">
            <p class="address-tip">请先选择收货地址</p>
          </div>
          <el-button
              type="primary"
              size="small"
              plain
              @click="selectedAddress">
            {{ AddressSelected ? '更换地址' : '选择收货地址' }}
          </el-button>
        </div>

        <div class="medicine-section">
          <h3>秒杀商品信息</h3>
          <div class="medicine-card" v-if="currentMedication">
            <el-image
                :src="getImageUrl(currentMedication.image)"
                class="medicine-image"
                fit="contain">
              <div slot="error" class="image-slot">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
            <div class="medicine-info">
              <div class="medicine-name">{{ currentMedication.name }}</div>
              <div class="medicine-spec">{{ currentMedication.specification || '暂无规格信息' }}</div>
              <div class="seckill-price">
                <span class="current">秒杀价: ¥{{ currentMedication.price }}</span>
                <span class="original">原价: ¥{{ (currentMedication.price * 1.2).toFixed(2) }}</span>
              </div>
              <div class="stock-info">库存: {{ currentMedication.stockQuantity }}件</div>
            </div>
          </div>
        </div>

        <div class="total-section">
          <span class="total-label">合计：</span>
          <span class="total-price">¥{{ currentMedication ? currentMedication.price : '0.00' }}</span>
          <span class="seckill-tip">(秒杀商品限购1件)</span>
        </div>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button @click="DialogVisible = false">取消</el-button>
        <el-button
            type="primary"
            :disabled="!AddressSelected"
            @click="submitSeckillOrder"
            :loading="seckillLoading">
          {{ seckillLoading ? '秒杀中...' : '立即秒杀' }}
        </el-button>
      </span>
    </el-dialog>

    <!-- 地址选择对话框 -->
    <el-dialog
        title="选择收货地址"
        :visible.sync="AddressDialogVisible"
        width="850px"
        center>
      <el-table
          :data="address"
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
  </div>
</template>

<script>
export default {
  name: "Seckill",
  data() {
    return {
      medications: [],
      loading: true,
      seckillLoading: false,
      DialogVisible: false,
      AddressDialogVisible: false,
      AddressSelected: null,
      address: [],
      user: null,
      currentMedication: null, // 当前选中的药品
      countdown: {
        hours: '00',
        minutes: '00',
        seconds: '00'
      },
      showDialog: false,
      dialogTitle: '',
      dialogMessage: ''
    }
  },
  mounted() {
    this.init();
    this.loadMedications();
    this.startCountdown();
  },
  methods: {
    init() {
      this.user = JSON.parse(sessionStorage.getItem('CurUser'));
    },

    // 安全的图片URL获取
    getImageUrl(imagePath) {
      if (!imagePath) return '';
      try {
        return require(`@/image/${imagePath}`);
      } catch (e) {
        console.warn('图片加载失败:', imagePath);
        return '';
      }
    },

    // 获取药品列表
    loadMedications() {
      this.loading = true;
      this.$axios.get(this.$HttpUrl + "/medication/listall")
          .then(res => {
            if (res.data.code === 200) {
              this.medications = res.data.data || [];
              console.log('药品数据:', this.medications);
              // 为每个药品初始化秒杀库存
              this.medications.forEach(med => {
                if (med.id && med.stockQuantity) {
                  this.initSeckillStock(med.id, med.stockQuantity);
                }
              });
            } else {
              this.$message.error('获取药品信息失败: ' + res.data.msg);
            }
          })
          .catch(error => {
            console.error('获取数据失败:', error);
            this.$message.error('获取药品信息失败');
          })
          .finally(() => {
            this.loading = false;
          });
    },

    // 点击秒杀按钮
    handleSeckillClick(medication) {
      if (!this.user) {
        this.$message.warning("请先登录");
        return;
      }

      if (medication.stockQuantity <= 0) {
        this.$message.warning("该商品已售罄");
        return;
      }

      // 设置当前药品并打开对话框
      this.currentMedication = medication;
      this.AddressSelected = null; // 重置地址选择
      this.DialogVisible = true;
    },

    // 初始化秒杀库存
    initSeckillStock(medicineId, stock) {
      this.$axios.post(this.$HttpUrl + `/seckill/init?medicineId=${medicineId}&stock=${stock}`)
          .then(res => {
          })
          .catch(error => {
            console.error('初始化秒杀库存失败:', error);
          });
    },

    // 提交秒杀订单
    submitSeckillOrder() {
      if (!this.AddressSelected) {
        this.$message.warning("请先选择收货地址");
        return;
      }

      if (!this.currentMedication || this.currentMedication.stockQuantity <= 0) {
        this.$message.warning("商品已售罄");
        this.DialogVisible = false;
        return;
      }
      this.seckillLoading = true;
      this.$axios.post(this.$HttpUrl + `/seckill/${this.currentMedication.id}?userId=${this.user.id}&addressId=${this.AddressSelected.id}`)
          .then(res => {
            if (res.data.success) {
              this.dialogTitle = "秒杀成功";
              this.dialogMessage = `恭喜您，秒杀成功！请前往订单页面付款。完成支付后商品将发货至：${this.AddressSelected.province}${this.AddressSelected.city}${this.AddressSelected.district}${this.AddressSelected.detail}`;
              this.showDialog = true;
              this.DialogVisible = false;
              //刷新药品库存
              this.loadMedications()
            } else {
              this.dialogTitle = "秒杀失败";
              this.dialogMessage = res.data.message || "秒杀失败，请重试";
              this.showDialog = true;
            }
          })
          .catch(error => {
            console.error('秒杀失败:', error);
            this.dialogTitle = "秒杀失败";
            this.dialogMessage = error.response?.data?.message || "网络错误，请重试";
            this.showDialog = true;
          })
          .finally(() => {
            this.seckillLoading = false;
          });
    },
    // 选择地址
    selectedAddress() {
      if (!this.user || !this.user.id) {
        this.$message.warning("用户信息异常，请重新登录");
        return;
      }

      this.$axios.post(this.$HttpUrl + "/userAddress/list", { id: this.user.id })
          .then(res => {
            if (res.data.code === 200) {
              this.address = res.data.data || [];
              this.AddressDialogVisible = true;
            } else {
              this.$message.error('获取地址列表失败: ' + res.data.msg);
            }
          }).catch(error => {
        console.error('数据获取失败', error);
        this.$message.error('获取地址列表失败');
      });
    },

    selectAddress(address) {
      this.AddressSelected = address;
      this.AddressDialogVisible = false;
      this.$message.success('地址选择成功');
    },

    // 获取已售数量
    getSoldCount(med) {
      const initialStock = 100; // 假设初始库存为100
      return Math.max(0, initialStock - (med.stockQuantity || 0));
    },

    // 获取销售进度百分比
    getSoldPercentage(med) {
      const initialStock = 100; // 假设初始库存为100
      const sold = initialStock - (med.stockQuantity || 0);
      return Math.min(100, Math.max(0, (sold / initialStock) * 100));
    },

    // 获取按钮文本
    getButtonText(med) {
      if (med.deleted) return '已下架';
      if (med.stockQuantity <= 0) return '已售罄';
      if (this.seckillLoading) return '秒杀中...';
      return '立即秒杀';
    },

    // 倒计时功能
    startCountdown() {
      const endTime = new Date();
      endTime.setHours(endTime.getHours() + 2); // 2小时后结束

      const updateCountdown = () => {
        const now = new Date();
        const timeLeft = endTime.getTime() - now.getTime();

        if (timeLeft <= 0) {
          this.countdown.hours = '00';
          this.countdown.minutes = '00';
          this.countdown.seconds = '00';
          return;
        }

        const hours = Math.floor(timeLeft / (1000 * 60 * 60));
        const minutes = Math.floor((timeLeft % (1000 * 60 * 60)) / (1000 * 60));
        const seconds = Math.floor((timeLeft % (1000 * 60)) / 1000);

        this.countdown.hours = hours.toString().padStart(2, '0');
        this.countdown.minutes = minutes.toString().padStart(2, '0');
        this.countdown.seconds = seconds.toString().padStart(2, '0');
      };

      updateCountdown();
      setInterval(updateCountdown, 1000);
    }
  }
}
</script>

<style scoped>
.seckill-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.seckill-header {
  background: linear-gradient(135deg, #4a90e2 0%, #63b3ed 100%);
  color: white;
  padding: 20px 0;
  border-radius: 10px;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo i {
  font-size: 2.5rem;
}

.logo h1 {
  font-size: 1.8rem;
  font-weight: 700;
}

.countdown {
  background: rgba(255, 255, 255, 0.2);
  padding: 10px 20px;
  border-radius: 50px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.countdown-text {
  font-size: 1rem;
  font-weight: 500;
}

.countdown-timer {
  display: flex;
  gap: 5px;
}

.time-unit {
  background: white;
  color: #4a90e2;
  padding: 5px 10px;
  border-radius: 5px;
  font-weight: 700;
  min-width: 40px;
  text-align: center;
}

.seckill-section {
  margin-bottom: 30px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e2e8f0;
}

.section-title h2 {
  font-size: 1.5rem;
  color: #2d3748;
}

.section-title i {
  color: #4a90e2;
}

.medication-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
}

.medication-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.medication-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.12);
}

.medication-card.sold-out {
  opacity: 0.7;
}

.card-header {
  position: relative;
  height: 160px;
  background: linear-gradient(135deg, #a0c8f8 0%, #c3dbf5 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 15px;
}

.image-container {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.product-image {
  width: 100%;
  height: 100%;
  max-width: 120px;
  max-height: 120px;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-image:hover {
  transform: scale(1.05);
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  font-size: 30px;
}

.stock-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background: #ff4757;
  color: white;
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.card-content {
  padding: 20px;
}

.med-name {
  font-size: 1.2rem;
  font-weight: 700;
  margin-bottom: 10px;
  color: #2d3748;
}

.med-price {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.current-price {
  font-size: 1.4rem;
  font-weight: 700;
  color: #ff4757;
}

.original-price {
  font-size: 1rem;
  color: #a0aec0;
  text-decoration: line-through;
}

.stock-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  font-size: 0.9rem;
  color: #718096;
}

.progress-bar {
  height: 6px;
  background: #e2e8f0;
  border-radius: 3px;
  margin-bottom: 15px;
  overflow: hidden;
}

.progress {
  height: 100%;
  background: linear-gradient(90deg, #4a90e2 0%, #63b3ed 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.seckill-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #4a90e2 0%, #63b3ed 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.seckill-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #3a7bc8 0%, #4a90e2 100%);
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.3);
}

.seckill-btn:disabled {
  background: #cbd5e0;
  cursor: not-allowed;
  box-shadow: none;
}

.seckill-btn.sold-out {
  background: #e2e8f0;
  color: #a0aec0;
}

.loading-state {
  text-align: center;
  padding: 40px;
  color: #4a90e2;
}

.loading-state i {
  font-size: 2rem;
  margin-bottom: 15px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #718096;
}

.empty-state i {
  font-size: 3rem;
  margin-bottom: 15px;
  color: #cbd5e0;
}

/* 对话框样式 */
.selected-address {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  margin-bottom: 12px;
}

.address-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.address-name {
  font-weight: bold;
}

.address-phone {
  color: #666;
}

.no-address .address-tip {
  color: #f56c6c;
  margin: 12px 0;
}

.medicine-card {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 4px;
  margin: 12px 0;
}

.medicine-image {
  width: 80px;
  height: 80px;
  margin-right: 16px;
}

.medicine-info {
  flex: 1;
}

.medicine-name {
  font-weight: bold;
  margin-bottom: 4px;
}

.medicine-spec {
  color: #666;
  margin-bottom: 8px;
}

.seckill-price {
  display: flex;
  gap: 16px;
}

.seckill-price .current {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.seckill-price .original {
  color: #999;
  text-decoration: line-through;
}

.total-section {
  text-align: right;
  padding: 16px 0;
  border-top: 1px solid #eee;
}

.total-label {
  font-size: 14px;
}

.total-price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
  margin: 0 8px;
}

.seckill-tip {
  color: #999;
  font-size: 12px;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .medication-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
}

@media (max-width: 480px) {
  .seckill-container {
    padding: 10px;
  }

  .medication-grid {
    grid-template-columns: 1fr;
  }
}
</style>