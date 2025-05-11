<template>
  <el-container>
    <!-- 头部和侧边栏保持不变 -->
    <el-header style="padding: 0; margin: 0; height: 56px">
      <Header></Header>
    </el-header>
    <el-main style="padding: 0">
      <ReturnHome></ReturnHome>
      <div style="display:flex; justify-content: center;">
        <div style="width: 200px; height: 500px; margin-top: 10px;">
          <Aside></Aside>
        </div>
        <div class="favorite-container">
          <div class="favorite-header">
            <h2><i class="el-icon-collection"></i> 我的收藏</h2>
            <div class="favorite-stats">
              共收藏 <span class="highlight">{{tableData.length}}</span> 件商品
            </div>
          </div>

          <div class="favorite-grid">
            <div v-for="item in tableData" :key="item.id"  class="favorite-card"  :class="{'discontinued': item.status === 0}">
              <div class="card-top">
                <el-image
                    :src="require(`@/image/${item.image}`)"
                    class="product-image"
                    fit="cover">
                  <div slot="error" class="image-error">
                    <i class="el-icon-picture-outline"></i>
                  </div>
                </el-image>
                <div class="favorite-tag" :class="{'discontinued-tag': item.status === 0}">
                  <i class="el-icon-star-on"></i>
                </div>

              </div>

              <div class="card-body">
                <h3 class="product-name" :class="{'discontinued-text': item.status === 0}">{{ item.medicationName }}</h3>
                <p class="product-spec">{{ item.specification }}</p>

                <div class="price-section">
                  <span class="price" :class="{'discontinued-text': item.status === 0}">¥{{ item.price }}</span>
                  <span class="favorite-date">{{ formatShortDate(item.createTime) }}</span>
                </div>
              </div>

              <div class="card-actions">
                <el-button
                    v-show="item.status === 1"
                    type="primary"
                    size="small"
                    class="action-btn"
                    @click="goToDetail(item.medicationId)">
                  查看详情
                </el-button>
                <el-button
                    v-show="item.status === 0"
                    type="info"
                    size="small"
                    class="action-btn"
                    disabled>
                  已下架
                </el-button>
              </div>
              <div class="card-actions">
                <el-button
                    type="danger"
                    size="small"
                    class="action-btn"
                    @click="confirmRemove">
                  取消收藏
                </el-button>
              </div>
            </div>
            <el-dialog
                title="确定要取消收藏吗?"
                :visible.sync="DialogVisible"
                width="300px"
                center
                >
                    <span slot="footer" class="dialog-footer">
                  <el-button @click="DialogVisible = false">取 消</el-button>
                  <el-button type="primary" @click="removeFavorite(tableData[0].id)">确 定</el-button>
                    </span>
            </el-dialog>
          </div>

          <div v-if="tableData.length === 0" class="empty-favorites">
            <el-empty description="暂无收藏商品">
              <el-button type="primary" @click="$router.push('/')">去逛逛</el-button>
            </el-empty>
          </div>
        </div>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import Aside from "@/components/Aside.vue";
import ReturnHome from "@/components/ReturnHome.vue";

export default {
  name: "Favorite",
  components: { Aside, ReturnHome, Header },
  data() {
    return {
      tableData: [],
      user: {},
      DialogVisible:false,
    };
  },
  mounted() {
    this.initUser();
    this.loadPost();
  },
  methods: {
    initUser() {
      this.user = JSON.parse(sessionStorage.getItem('CurUser')) || {};
    },
    async loadPost() {
      try {
        if (!this.user.id) {
          this.$message.warning('请先登录');
          return;
        }

        const res = await this.$axios.get(this.$HttpUrl + "/favorites/list", {
          params: { userId: this.user.id }
        });

        if (res.data?.code === 200) {
          this.tableData = res.data.data
              .filter(item => item.status !== undefined && item.status !== null) // 过滤掉无 status 的数据
              .map(item => ({
                ...item,
                createTime: this.formatDate(item.createTime)
              }));
        }
      } catch (error) {
        console.error("获取收藏列表失败:", error);
        this.$message.error("获取收藏数据失败");
      }
    },
    formatDate(timestamp) {
      if (!timestamp) return "";
      return new Date(timestamp).toLocaleString();
    },
    formatShortDate(timestamp) {
      if (!timestamp) return "";
      const date = new Date(timestamp);
      return `${date.getMonth()+1}月${date.getDate()}日收藏`;
    },
    confirmRemove() {
      this.DialogVisible = true;
      },
    async removeFavorite(id) {
      try {
        await this.$axios.delete(`${this.$HttpUrl}/favorites/remove/${id}`);
        this.$message.success('取消收藏成功');
        this.DialogVisible = false;
        await this.loadPost();
      } catch (error) {
        this.$message.error('取消收藏失败');
      }
    },
    goToDetail(id) {
      this.$router.push(`/drugdetail/${id}`);
    }
  }
};
</script>

<style scoped>
.favorite-container {
  width: 760px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.favorite-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.favorite-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
  display: flex;
  align-items: center;
}

.favorite-header h2 i {
  margin-right: 10px;
  color: #ff6700;
}

.favorite-stats {
  color: #666;
  font-size: 14px;
}

.highlight {
  color: #ff6700;
  font-weight: bold;
}

.favorite-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.favorite-card {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #eee;
}

.favorite-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.card-top {
  position: relative;
  height: 180px;
  background-color: #f8f8f8;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 40px;
}

.favorite-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 30px;
  height: 30px;
  background-color: rgba(255, 103, 0, 0.9);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-body {
  padding: 15px;
}

.product-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-spec {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #999;
  height: 36px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.price {
  color: #ff6700;
  font-size: 18px;
  font-weight: bold;
}

.favorite-date {
  font-size: 12px;
  color: #999;
}

.card-actions {
  padding: 0 15px 15px;
  display: flex;
  justify-content: space-between;
}

.action-btn {
  flex: 1;
  margin: 0 5px;
}

.empty-favorites {
  padding: 50px 0;
  text-align: center;
}
@media (max-width: 768px) {
  .favorite-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .favorite-grid {
    grid-template-columns: 1fr;
  }
}
</style>