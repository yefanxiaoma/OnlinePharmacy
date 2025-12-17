<template>
  <el-container class="search-container">
    <el-header class="header">
      <Header></Header>
    </el-header>

    <!-- 搜索区域 -->
    <div class="search-banner">
      <div class="search-content">
        <div class="logo-container">
          <el-image
              class="logo"
              :src="require('@/image/logo.png')"
              fit="contain"
          ></el-image>
        </div>
        <div class="search-box">
          <el-input
              v-model="name"
              placeholder="请输入产品分类"
              class="search-input"
              @keyup.enter.native="search"
          >
            <el-button
                slot="append"
                icon="el-icon-search"
                type="primary"
                @click="search"
            ></el-button>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 结果统计区域 -->
    <div class="result-bar">
      <div class="result-info">
        全部结果: "<span class="keyword">{{this.name}}</span>"
      </div>
      <div class="result-stats">
        <router-link to="/" class="home-link">首页</router-link>
        共计 <span class="total-count">{{this.total}}</span> 件药品
      </div>
    </div>

    <!-- 药品展示区域 -->
    <el-main class="main-content">
      <div v-if="tableData && tableData.length" class="drug-grid">
        <div
            v-for="item in tableData"
            :key="item.id"
            class="drug-card"
            :class="{'out-of-stock': item.stockQuantity <= 0,'discontinued': item.status === 0}"
        >
          <!-- 正常商品-->
          <router-link
              :to="`/drugdetail/${item.id}`"
              class="drug-link"
              v-if="item.status === 1 && item.stockQuantity > 0"
          >
            <div class="drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="drug-image"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>

            </div>
            <div class="drug-info">
              <div class="price-tag">¥{{item.price}}</div>
              <h3 class="drug-name">{{ item.genericName }}</h3>
              <div class="stock-info" v-if="item.stockQuantity > 0">
                <span class="in-stock">有货</span>
              </div>
            </div>
          </router-link>

          <div class="out-of-stock-card" v-else-if="item.status ===1 && item.stockQuantity<=0">
            <div class="drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="drug-image gray-scale"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
            <div class="drug-info">
              <div class="price-tag">¥{{item.price}}</div>
              <h3 class="drug-name">{{ item.genericName }}</h3>
              <div class="stock-info">
                <span class="out-of-stock-label">缺货</span>
              </div>
            </div>
            <div class="overlay-mask">
              <span>暂时缺货</span>
            </div>
          </div>
          <!-- 已下架商品 -->
          <div
              v-else-if="item.status === 0"
              class="discontinued-card"
          >
            <div class="drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="drug-image gray-scale"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="price-tag discontinued-price">¥{{item.price}}</div>
            </div>
            <div class="drug-info">
              <h3 class="drug-name discontinued-name">{{ item.genericName }}</h3>
              <div class="stock-info">
                <span class="discontinued-label">已下架</span>
              </div>
            </div>
            <div class="overlay-mask discontinued-overlay">
              <span>商品已下架</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="no-result">
        <el-empty description="没有找到相关药品">
          <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
        </el-empty>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-sizes="[8, 16, 24, 32]"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            background
        ></el-pagination>
      </div>

      <Footer></Footer>
    </el-main>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import Footer from "@/components/Footer.vue";

export default {
  name:"SearchAll",
  components: {Footer, Header},
  data(){
    return{
      name:'',
      tableData:[],
      pageSize:8,
      pageNum:1,
      total:0,
    }
  },
  mounted() {
    this.loadPost();
  },
  methods: {
    loadPost() {
      this.$axios.post(this.$HttpUrl+"/medicationtype/listPage", {
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: {
          name: this.name,
        }
      }).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.tableData = res.data;
              this.total = res.total
            }
          }).catch(error => {
        console.error('获取数据失败:', error)
      })
    },
    handleSizeChange(val) {
      this.pageNum = 1
      this.pageSize = val
      this.loadPost()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.loadPost()
    },
    search() {
      if (!this.name.trim()) {
        this.name = '男科用药';
      }
      this.$router.push({ name: 'TypeShow', query: { name: this.name } });
      this.loadPost()
    },
  },
  created() {
    this.name = this.$route.query.name;
  }
}
</script>

<style scoped>
.search-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  padding: 0;
  height: 60px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-banner {
  background: linear-gradient(135deg, #409EFF, #64b5f6);
  padding: 30px 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

.search-content {
  display: flex;
  align-items: center;
  max-width: 1200px;
  width: 100%;
  padding: 0 20px;
}

.logo-container {
  margin-right: 30px;
}

.logo {
  width: 250px;
  height: 80px;
}

.search-box {
  flex: 1;
  max-width: 600px;
}

.search-input {
  border-radius: 4px;
  overflow: hidden;

  /deep/ .el-input__inner {
    height: 50px;
    font-size: 16px;
    border: none;
    padding-left: 20px;
  }

  /deep/ .el-input-group__append {
    background-color: #ff6d00;
    border: none;
    width: 60px;
    display: flex;
    justify-content: center;
    align-items: center;

    .el-icon-search {
      font-size: 20px;
      color: white;
    }
  }
}

.result-bar {
  background: linear-gradient(135deg, #64b5f6, #409EFF);
  height: 50px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  color: white;
  font-size: 16px;
}

.result-info, .result-stats {
  display: flex;
  align-items: center;
}

.keyword {
  color: #ffeb3b;
  font-weight: bold;
  margin: 0 5px;
}

.home-link {
  color: white;
  text-decoration: none;
  margin-right: 20px;
  transition: color 0.3s;

  &:hover {
    color: #ffeb3b;
    text-decoration: underline;
  }
}

.total-count {
  color: #ffeb3b;
  font-weight: bold;
  margin-left: 5px;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.drug-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 25px;
  padding: 20px 0;
}

.drug-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  position: relative;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
  }
}

.drug-link {
  text-decoration: none;
  color: inherit;
  display: block;
}

.drug-image-container {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.drug-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s;

  &:hover {
    transform: scale(1.05);
  }
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

.price-tag {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background-color: rgba(255, 109, 0, 0.9);
  color: white;
  padding: 5px 10px;
  border-radius: 4px;
  font-weight: bold;
}

.drug-info {
  padding: 15px;
}

.drug-name {
  margin: 0;
  font-size: 16px;
  color: #333;
  font-weight: normal;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 48px;
}

.stock-info {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.in-stock {
  color: #4caf50;
  font-size: 14px;
}

.out-of-stock-card {
  position: relative;
}

.out-of-stock-label {
  color: #f44336;
  font-size: 14px;
}

.overlay-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  color: #f44336;
  font-weight: bold;
  font-size: 18px;
}

.gray-scale {
  filter: grayscale(100%);
  opacity: 0.7;
}

.no-result {
  padding: 50px 0;
  text-align: center;
}

.pagination-container {
  margin: 40px 0;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .search-content {
    flex-direction: column;
  }

  .logo-container {
    margin-right: 0;
    margin-bottom: 20px;
  }

  .drug-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 15px;
  }

  .drug-image-container {
    height: 150px;
  }

  .result-bar {
    padding: 0 15px;
    font-size: 14px;
  }
}
</style>