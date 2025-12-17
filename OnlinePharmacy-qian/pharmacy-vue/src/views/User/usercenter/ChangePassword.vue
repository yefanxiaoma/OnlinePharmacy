<template>
  <el-container>
    <el-header style="padding: 0; margin: 0; height: 56px">
      <Header></Header>
    </el-header>
    <el-main style="padding: 0;">
      <div style="display: flow;">
        <ReturnHome></ReturnHome>
        <div style="margin-top: 10px;display: flex;justify-content: center;">
          <div style="width: 200px;height: 500px">
            <Aside></Aside>
          </div>
          <div style="width: 800px;">
            <el-form :model="passwordCenterform" status-icon :rules="rules" ref="passwordCenterform" label-width="100px">
              <el-form-item label="手机号码: " prop="phone">
                <el-input v-model="passwordCenterform.phone"></el-input>
              </el-form-item>
              <el-form-item label="新密码" prop="newpassword">
                <el-input type="password"  v-model="passwordCenterform.newpassword"></el-input>
              </el-form-item>
            </el-form>
            <div style="margin-left: 90px;width: 800px">
              <el-button type="primary" style="margin-left: 10px;width: 200px" @click="updatePassword">确定</el-button>
              <el-button type="success" style="margin-left: 10px;width: 200px" @click="resetParam">重置</el-button>
            </div>
            <el-dialog
                title="用户信息更改提示"
                :visible.sync="DialogVisible"
                width="30%"
                center>
              您的用户信息已更改，请重新登录!
              <span slot="footer" class="dialog-footer">
                <el-button type="primary" @click="confirmUser">确 定</el-button>
               </span>
            </el-dialog>
          </div>
        </div>

      </div>
    </el-main>
    <el-footer style="margin-top: 50px">
      <Footer></Footer>
    </el-footer>
  </el-container>
</template>

<script>
import Header from "@/components/Header.vue";
import Footer from "@/components/Footer.vue";
import ReturnHome from "@/components/ReturnHome.vue";
import Aside from "@/components/Aside.vue";

export default {
  name: "ChangePassword",
  components: {Aside, ReturnHome, Header,Footer},
  data() {
    return {
      id:'',
      DialogVisible:false,
      passwordCenterform:{
        phone: '',
        newpassword:'',
      },
      rules: {
        phone: [{ required: true, message: '请输入手机号码', trigger: 'blur' },
          { pattern:/^1\d{10}$/,message: '请输入11位正确的手机号码',trigger: "blur" },
          {validator:this.checkPhone}
        ],
        newpassword: [{ required: true, message: '请输入新密码', trigger: 'blur' },
          {validator:this.checkNewPassword}],
      },
    };
  },
  mounted() {
  },
  methods: {
    updatePassword(){
      this.$axios.post(this.$HttpUrl + "/user/updatepassword", {id:this.user.id,password:this.passwordCenterform.newpassword})
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
             this.DialogVisible = true
            }
          })
          .catch(error => {
            this.$message.error('修改密码请求失败');
          });
    },
    checkNewPassword(rule,value,callback){
        callback();
    },
    checkPhone(rule,value,callback) {
      if (this.user.phone === value){
         callback();
      }else {
        callback(new Error('请输入本账号绑定的手机号码'));
      }
    },
    confirmUser(){
      sessionStorage.clear();
      this.$router.push("/user/login")
    },
    init() {
      this.user = JSON.parse(sessionStorage.getItem('CurUser'));
    },
    resetParam() {
      this.passwordCenterform.phone = ''
      this.passwordCenterform.newpassword = ''
    },
  },
  watch:{
    DialogVisible(newValue) {
      if (!newValue) {
        // 当 Dialog 关闭时跳转
        this.$router.push("/user/login")
      }
    }
  },
  created() {
    this.init()
  },
}
</script>

<style scoped>

</style>
