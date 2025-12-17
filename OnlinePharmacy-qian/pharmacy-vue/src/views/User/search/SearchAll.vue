<template>
  <el-container class="search-container">
    <el-header class="search-header">
      <Header />
    </el-header>

    <!-- 搜索栏区域 -->
    <div class="search-bar-container">
      <div class="search-bar-content">
        <div class="logo-container">
          <el-image
              class="logo-image"
              :src="require('@/image/logo.png')"
              fit="contain"
          ></el-image>
        </div>

        <div class="search-input-group">
          <el-input
              v-model="name"
              placeholder="请输入药品名称、功效或症状"
              class="search-input"
              @keyup.enter.native="search"
          >
            <el-button
                slot="append"
                icon="el-icon-search"
                type="primary"
                @click="search"
                class="search-button"
            >搜索</el-button>
          </el-input>
          <div class="search-hints">
            热门搜索：<span class="hint-item" @click="setSearchHint('感冒')">感冒</span>
            <span class="hint-item" @click="setSearchHint('退烧')">退烧</span>
            <span class="hint-item" @click="setSearchHint('肠胃')">肠胃</span>
            <span class="hint-item" @click="setSearchHint('维生素')">维生素</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索结果统计栏 -->
    <div class="search-stats-bar">
      <div class="stats-content">
        <span class="stats-text">搜索"<span class="keyword">{{name || '所有药品'}}</span>" 共找到 <span class="highlight">{{total}}</span> 件商品</span>
        <router-link to="/" class="home-link">
          <i class="el-icon-s-home"></i> 返回首页
        </router-link>
      </div>
    </div>

    <!-- 搜索结果展示区 -->
    <el-main class="search-main">
      <div v-if="tableData && tableData.length" class="product-grid">
        <div v-for="item in tableData" :key="item.id" class="product-card">
          <router-link
              :to="`/drugdetail/${item.id}`"
              class="product-link"
              :class="{'out-of-stock': item.stockQuantity <= 0}"
          >
            <div class="product-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="product-image"
                  fit="contain"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div v-if="item.stockQuantity <= 0" class="stock-tag">缺货</div>
            </div>

            <div class="product-info">
              <h3 class="product-name">{{ item.genericName }}</h3>
              <div class="product-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ item.price }}</span>
              </div>
              <div v-if="item.stockQuantity <= 0" class="stock-message">暂时缺货</div>
              <div class="product-spec">{{ item.specification }}</div>
            </div>
          </router-link>
        </div>
      </div>

      <div v-else class="no-results">
        <el-empty description="没有找到相关药品">
          <el-button type="primary" @click="resetSearch">查看全部药品</el-button>
        </el-empty>
      </div>

      <!-- 分页控件 -->
      <div class="pagination-container">
        <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-sizes="[8, 16, 24]"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            background
        ></el-pagination>
      </div>
    </el-main>

    <el-footer class="search-footer">
      <Footer />
    </el-footer>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import Footer from "@/components/Footer.vue";

export default {
  name: "SearchAll",
  components: { Footer, Header },
  data() {
    return {
      name: '',
      tableData: [],
      pageSize: 8,
      pageNum: 1,
      total: 0,
    }
  },
  mounted() {
    this.loadPost();
  },
  methods: {
    loadPost() {
      this.$axios.post(this.$HttpUrl+"/medication/listPage", {
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: {
          name: this.name,
        }
      }).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.tableData = res.data;
              this.total = res.total;
            }
          }).catch(error => {
        console.error('获取数据失败:', error);
        this.$message.error('获取药品信息失败');
      });
    },
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
      this.loadPost();
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.loadPost();
    },
    search() {
      if (!this.name.trim()) {
        this.name = '感冒灵颗粒';
      }
      this.pageNum = 1;
      this.$router.push({ name: 'SearchAll', query: { name: this.name } });
      this.loadPost();
    },
    setSearchHint(hint) {
      this.name = hint;
      this.search();
    },
    resetSearch() {
      this.name = '';
      this.search();
    }
  },
  created() {
    this.name = this.$route.query.name || '';
  }
}
</script>

<style scoped>
.search-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.search-header {
  padding: 0;
  height: 56px;
}

/* 搜索栏样式 */
.search-bar-container {
  background-color: #409EFF;
  padding: 20px 0;
}

.search-bar-content {
  display: flex;
  align-items: center;
  justify-content: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.logo-container {
  margin-right: 30px;
}

.logo-image {
  width: 200px;
  height: 60px;
}

.search-input-group {
  flex: 1;
  max-width: 600px;
}

.search-input {
  width: 100%;
}

.search-input >>> .el-input__inner {
  height: 48px;
  border-radius: 24px;
  border: none;
  padding-left: 20px;
  font-size: 16px;
}

.search-input >>> .el-input-group__append {
  background-color: #ffffff;
  border: none;
  border-radius: 0 24px 24px 0;
  padding: 0 25px;
  cursor: pointer;
}

.search-button {
  height: 48px;
  font-size: 16px;
  border-radius: 0;
}

.search-hints {
  margin-top: 10px;
  color: white;
  font-size: 14px;
}

.hint-item {
  margin: 0 10px;
  cursor: pointer;
}

.hint-item:hover {
  text-decoration: underline;
}

/* 搜索结果统计栏 */
.search-stats-bar {
  background-color: white;
  padding: 15px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.stats-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-text {
  font-size: 14px;
  color: #666;
}

.keyword {
  color: #ff6700;
  font-weight: bold;
}

.highlight {
  color: #ff6700;
  font-weight: bold;
}

.home-link {
  color: #666;
  text-decoration: none;
  font-size: 14px;
}

.home-link:hover {
  color: #409EFF;
}

/* 商品网格布局 */
.search-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  flex: 1;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.product-card {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.product-link {
  display: block;
  text-decoration: none;
  color: #333;
}

.product-link.out-of-stock {
  opacity: 0.7;
}

.product-image-container {
  position: relative;
  width: 100%;
  height: 200px;
  background-color: #f8f8f8;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 30px;
}

.stock-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 3px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.product-info {
  padding: 15px;
}

.product-name {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: normal;
  height: 44px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  margin: 10px 0;
  color: #ff6700;
  font-size: 18px;
}

.price-symbol {
  font-size: 14px;
}

.price-value {
  font-weight: bold;
}

.stock-message {
  color: #f56c6c;
  font-size: 14px;
  margin-bottom: 10px;
}

.product-spec {
  color: #999;
  font-size: 14px;
  margin-top: 5px;
}

/* 无结果样式 */
.no-results {
  background-color: white;
  border-radius: 8px;
  padding: 50px 0;
  text-align: center;
  margin-bottom: 30px;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.search-footer {
  padding: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-bar-content {
    flex-direction: column;
  }

  .logo-container {
    margin-right: 0;
    margin-bottom: 15px;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}
</style>
