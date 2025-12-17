<template>
  <div class="main-container">
    <!-- 顶部分类和轮播图区域 -->
    <div class="top-section">
      <div class="category-sidebar">
        <div class="category-header">
          <i class="el-icon-menu"></i> 全部产品分类
        </div>
        <div class="category-list" v-if="tableDataType && tableDataType.length">
          <div
              v-for="item in tableDataType"
              :key="item.id"
              class="category-item"
              @click="typeShow(item.typeName)"
          >
            {{item.typeName}}
            <i class="el-icon-arrow-right"></i>
          </div>
        </div>
        <router-link
            :to="`/Seckill`">
          秒杀</router-link>
      </div>

      <div class="carousel-container">
        <el-carousel height="400px" indicator-position="outside">
          <el-carousel-item
              v-for="(item, index) in drugImages"
              :key="index"
              @click.native="goToDrugDetail(item.id)"
          >
            <el-image
                :src="item.image"
                class="carousel-image"
                fit="cover"
                style="cursor: pointer;"
            ></el-image>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <!-- 药品展示区域 -->
    <div class="drug-section">
      <div class="section-header">
        <h2><i class="el-icon-medal"></i> 药品展示</h2>
        <div class="pagination-wrapper">
          <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="pageNum"
              :page-sizes="[9, 18]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next"
              :total="total"
              small
          ></el-pagination>
        </div>
      </div>

      <div class="drug-grid">
        <div
            v-for="item in tableData"
            v-if="!item.deleted"
            :key="item.id"
            class="drug-card"
            :class="{
            'discontinued': item.status === 0,
            'out-of-stock': item.status === 1 && item.stockQuantity <= 0
          }"
        >
          <!-- 已下架商品 -->
          <div v-if="item.status === 0" class="drug-discontinued">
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
              <h3 class="drug-name discontinued-text">{{ item.genericName }}</h3>
              <div class="drug-price discontinued-text">¥{{ item.price }}</div>
              <div class="drug-status">
                <el-tag type="info" size="small" effect="dark">已下架</el-tag>
              </div>
            </div>
          </div>

          <!-- 缺货商品 -->
          <router-link
              v-else-if="item.status === 1 && item.stockQuantity <= 0"
              :to="`/drugdetail/${item.id}`"
              class="drug-link"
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
              <div class="stock-overlay">
                <span>暂时缺货</span>
              </div>
            </div>
            <div class="drug-info">
              <h3 class="drug-name">{{ item.genericName }}</h3>
              <div class="drug-price">¥{{ item.price }}</div>
              <div class="drug-status">
                <el-tag type="danger" size="small" effect="light">缺货中</el-tag>
              </div>
            </div>
          </router-link>

          <!-- 正常商品 -->
          <router-link
              v-else
              :to="`/drugdetail/${item.id}`"
              class="drug-link"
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
              <h3 class="drug-name">{{ item.genericName }}</h3>
              <h4 class="drug-name">{{ item.manufacturer }}</h4>
              <div class="drug-price">¥{{ item.price }}</div>
              <div class="drug-status">
                <el-tag type="success" size="small" effect="light">有现货</el-tag>
              </div>
            </div>
          </router-link>
        </div>
      </div>
    </div>

    <!-- 热销药品区域 -->
    <div class="hot-section">
      <div class="section-header hot-header">
        <h2><i class="el-icon-fire"></i> Top 热销药品</h2>
      </div>

      <div class="hot-drug-grid">
        <div
            v-for="item in hotData"
            v-if="!item.deleted"
            :key="item.id"
            class="hot-drug-card"
            :class="{
            'discontinued': item.status === 0,
            'out-of-stock': item.status === 1 && item.stockQuantity <= 0
          }"
        >
          <!-- 热销商品状态判断逻辑与普通药品相同 -->
          <!-- 已下架 -->
          <div v-if="item.status === 0" class="drug-discontinued">
            <div class="hot-drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="hot-drug-image gray-scale"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="hot-tag">
                <i class="el-icon-trophy"></i> 热销
              </div>
            </div>
            <div class="hot-drug-info">
              <h3 class="hot-drug-name discontinued-text">{{ item.genericName }}</h3>
              <div class="hot-drug-price discontinued-text">¥{{ item.price }}</div>
              <div class="hot-drug-status">
                <el-tag type="info" size="small" effect="dark">已下架</el-tag>
              </div>
            </div>
          </div>

          <!-- 缺货 -->
          <router-link
              v-else-if="item.status === 1 && item.stockQuantity <= 0"
              :to="`/drugdetail/${item.id}`"
              class="hot-drug-link"
          >
            <div class="hot-drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="hot-drug-image gray-scale"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="hot-tag">
                <i class="el-icon-trophy"></i> 热销
              </div>
              <div class="stock-overlay">
                <span>暂时缺货</span>
              </div>
            </div>
            <div class="hot-drug-info">
              <h3 class="hot-drug-name">{{ item.genericName }}</h3>
              <div class="hot-drug-price">¥{{ item.price }}</div>
              <div class="hot-drug-status">
                <el-tag type="danger" size="small" effect="light">缺货中</el-tag>
              </div>
            </div>
          </router-link>

          <!-- 正常 -->
          <router-link
              v-else
              :to="`/drugdetail/${item.id}`"
              class="hot-drug-link"
          >
            <div class="hot-drug-image-container">
              <el-image
                  :src="require(`@/image/${item.image}`)"
                  class="hot-drug-image"
                  fit="cover"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <div class="hot-tag">
                <i class="el-icon-trophy"></i> 热销
              </div>
            </div>
            <div class="hot-drug-info">
              <h3 class="hot-drug-name">{{ item.genericName }}</h3>
              <div class="hot-drug-price">¥{{ item.price }}</div>
              <div class="hot-drug-status">
                <el-tag type="success" size="small" effect="light">有现货</el-tag>
              </div>
            </div>
          </router-link>
        </div>
      </div>

      <div class="hot-pagination-wrapper">
        <el-pagination
            @size-change="hotSizeChange"
            @current-change="hotCurrentChange"
            :current-page="hotNum"
            :page-sizes="[4,8]"
            :page-size="hotSize"
            layout="total, sizes, prev, pager, next"
            :total="hotDatatotal"
            small
        ></el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Main",
  data() {
    return {
      tableDataType: [],
      tableData: [],
      hotData:[],
      pageSize: 9,
      pageNum: 1,
      total: 0,
      hotSize: 4,
      hotNum: 1,
      hotDatatotal:0,
      drugImages: [
        {
          id: 16,  // 药品1的ID
          image: require('@/image/shenbaopian.jpg')
        },
        {
          id: 17,  // 药品2的ID
          image: require('@/image/fufangejiao.jpg')
        },
        {
          id: 18,  // 药品3的ID
          image: require('@/image/erchenwan.jpg')
        }
      ]
    };
  },
  mounted() {
    this.loadPost();
    this.loadPostType()
    this.loadPostHot()
  },
  methods: {
    goToDrugDetail(id) {
      this.$router.push(`/drugdetail/${id}`)
    },
    loadPostHot() {
      this.$axios.post(this.$HttpUrl + "/medication/hotPage", {
        hotSize: this.hotSize,
        hotNum: this.hotNum,
      }).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.hotData = res.data;
          this.hotDatatotal = res.total
        }
      }).catch(error => {
        console.error('数据获取失败', error)
      })
    },
    hotSizeChange(val) {
      this.hotNum = 1
      this.hotSize = val
      this.loadPost()
    },
    hotCurrentChange(val) {
      this.hotNum = val
      this.loadPostHot()
    },
    loadPost() {
      this.$axios.post(this.$HttpUrl + "/medication/listPage", {
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: {
          name: this.name
        }
      }).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.tableData = res.data;
          this.total = res.total
        }
      }).catch(error => {
        console.error('数据获取失败', error)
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
    loadPostType() {
      this.$axios.get(this.$HttpUrl + "/medicationtype/list").then(res => res.data).then(res => {
        if (res.code === 200) {
          this.tableDataType = res.data;
        }
      }).catch(error => {
        console.error('数据获取失败', error)
      })
    },
    typeShow(typename) {
      this.$router.push({name:'TypeShow', query: {name: typename}});
    },
  },
}
</script>

<style scoped>
.main-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

/* 顶部区域样式 */
.top-section {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.category-sidebar {
  width: 250px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.category-header {
  height: 50px;
  background: linear-gradient(135deg, #409EFF, #64b5f6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  border-radius: 8px 8px 0 0;

  i {
    margin-right: 8px;
    font-size: 18px;
  }
}

.category-list {
  padding: 10px 0;
}

.category-item {
  padding: 12px 20px;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;

  &:hover {
    background-color: #f5f7fa;
    color: #409EFF;
    transform: translateX(5px);

    i {
      color: #409EFF;
    }
  }

  i {
    color: #c0c4cc;
    transition: color 0.3s;
  }
}

.carousel-container {
  flex: 1;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.carousel-image {
  width: 100%;
  height: 100%;
  display: block;
}

/* 药品展示区域样式 */
.drug-section, .hot-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;

  h2 {
    margin: 0;
    font-size: 22px;
    color: #333;
    display: flex;
    align-items: center;

    i {
      margin-right: 10px;
      color: #409EFF;
    }
  }
}

.hot-header h2 i {
  color: #f56c6c;
}

.drug-grid, .hot-drug-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.drug-card, .hot-drug-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  position: relative;

  &:hover:not(.discontinued) {
    transform: translateY(-5px);
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  }
}

.drug-link, .hot-drug-link {
  text-decoration: none;
  color: inherit;
  display: block;
}

.drug-image-container, .hot-drug-image-container {
  position: relative;
  height: 300px;
  overflow: hidden;
}

.drug-image, .hot-drug-image {
  width: 100%;
  height: 100%;
  transition: transform 0.5s;

  &:hover {
    transform: scale(1.05);
  }
}

.hot-drug-image-container {
  height: 180px;
}

.hot-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background-color: rgba(245, 108, 108, 0.9);
  color: white;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  z-index: 2;

  i {
    margin-right: 5px;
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

.drug-info, .hot-drug-info {
  padding: 15px;
}

.drug-name, .hot-drug-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 48px;
}

.hot-drug-name {
  font-size: 15px;
  min-height: 42px;
}

.drug-price, .hot-drug-price {
  color: #ff6700;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
}

.hot-drug-price {
  font-size: 16px;
}

.drug-status, .hot-drug-status {
  margin-top: 5px;
}

/* 下架商品样式 */
.discontinued {
  background-color: #f9f9f9;
}

.gray-scale {
  filter: grayscale(100%);
  opacity: revert;
}
</style>