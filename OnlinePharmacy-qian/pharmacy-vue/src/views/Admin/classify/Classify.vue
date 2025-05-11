<template>
  <div>
    <div style="margin-bottom: 6px;width: 100%">
      <el-input v-model="name" placeholder="请输入药品类型ID" suffix-icon="el-icon-search" style="width: 250px;margin-left: 10px"
                @keyup.enter.native="loadPost" ></el-input>
      <el-button type="primary" style="margin-left: 5px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
      <el-button type="primary" style="margin-left: 10px" @click="add">新增</el-button>
      <el-button style="width: 70%;margin-top: 5px">1	日常用药 2	男科用药 3	妇科用药
        4	儿科用药
        5	滋补保健
        6	心血管科
        7	糖尿病科
        8	肝胆科药</el-button>
    </div>
    <el-table :data="tableData"
              :header-cell-style="{background:'#c1bebe', color:'#555'}"
              border
    >
      <el-table-column prop="ddtId" label="ID" width="100">
      </el-table-column>
      <el-table-column prop="medicationFId" label="药品名字" width="200" :formatter="formatMedication">
      </el-table-column>
      <el-table-column prop="typeFId" label="药品类型" width="200" :formatter="formatType">
      </el-table-column>
      <el-table-column prop="operate" label="操作" >
        <template #default="scope">
          <el-button size="small" type="success" @click="mod_type(scope.row)">编辑</el-button>
          <el-popconfirm style="margin-left: 5px"
                         title="确定删除吗?"
                         @confirm="delete_type(scope.row.ddtId)"
          >
            <el-button slot="reference" size="small" type="danger" >删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <div style="display: flex; justify-content: center;">
      <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[5, 10]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
      </el-pagination>
    </div>
    <!-- 新增的表单-->
    <el-dialog
        title="药品归类管理"
        :visible.sync="centerDialogVisible"
        width="30%"
        center>
      <el-form ref="form"  :model="form" label-width="80px">
        <el-form-item label="药品" prop="medicationFId">
          <el-col :span="20">
            <el-select v-model="form.medicationFId"  filterable placeholder="请选择药品" style="margin-left: 5px;">
              <el-option
                  v-for="item in medication"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id">
              </el-option>
            </el-select>
          </el-col>
        </el-form-item>
        <el-form-item label="药品类型" prop="typeFId">
          <el-col :span="20">
            <el-select v-model="form.typeFId" filterable placeholder="请选择药品类型" style="margin-left: 5px;">
              <el-option
                  v-for="items in medicationType"
                  :key="items.typeId"
                  :label="items.typeName"
                  :value="items.typeId">
              </el-option>
            </el-select>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
    <el-button @click="centerDialogVisible = false">取 消</el-button>
    <el-button type="primary" @click="save">确 定</el-button>
  </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name:"Classify",
  data(){
    return{
      pageSize:5,
      pageNum:1,
      total:0,
      name:"",
      centerDialogVisible:false,
      tableData:[],
      medication:[],
      medicationType:[],
      existingMedications:[],
      form: {
        ddtId:'',
        medicationFId:'',
        typeFId:'',
      },
    }
  },
  mounted(){
    this.loadPost();
    this.loadMedication();
    this.loadType();
  },
  methods:{
    loadMedication(){
      this.$axios.get(this.$HttpUrl+"/medication/listall"
      ).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.medication = res.data;
            }
          }).catch(error => {
        console.error('获取数据失败:', error)
      })
    },
    loadType(){
      this.$axios.get(this.$HttpUrl+"/medicationtype/list"
      ).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.medicationType = res.data;
            }
          }).catch(error => {
        console.error('获取数据失败:', error)
      })
    },
    loadPost(){
      this.$axios.post(this.$HttpUrl+"/drugdrugtype/listPage",{
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: {
          name: this.name,
        }
      }).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.tableData = res.data.sort((a, b) => {
                /*
                *假设 typeFId 是 tableData 中每个对象的属性
                * 这里进行升序排序 */
                return a.typeFId - b.typeFId;
              });
              this.total = res.total
            }
          }).catch(error => {
        console.error('获取数据失败:', error)
      })
    },
    //分页功能
    handleSizeChange(val) {
      //切换时候保证页数跳转到1
      this.pageNum = 1
      this.pageSize = val
      this.loadPost()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.loadPost()
    },
    //重置
    resetParam() {
      this.name = ''
    },

    resetForm() {
      this.$refs.form.resetFields();
    },
    //新增
    add() {
      this.centerDialogVisible = true
      this.$nextTick(() => {
        this.resetForm() // 重置填写的信息
        this.form.ddtId = ''
      })
    },
    //保存
    doSave(){
      this.$axios.post(this.$HttpUrl+"/drugdrugtype/save", this.form).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message({message: "操作成功!", type: 'success'})
              this.centerDialogVisible = false
              this.loadPost()
            } else {
              this.$message({message: "操作失败!", type: 'error'})
            }
          })
    },
    doMod(){
      this.$axios.post(this.$HttpUrl+"/drugdrugtype/update", this.form).then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message({message: "操作成功!", type: 'success'})
              this.centerDialogVisible = false
              this.loadPost()
            } else {
              this.$message({message: "操作失败!", type: 'error'})
            }
          })
    },
    save() {
      this.$refs.form.validate((valid) => {
          if (valid) {
            /*
            * 循环tabledata每一行看看是否有
            * tabledata.typeFId=this.form.typeFId &&
            * tabledata.medicationFId =this.form.medicationFId */
            const exists = this.tableData.some((item) => {
              return item.typeFId === this.form.typeFId && item.medicationFId === this.form.medicationFId;
            });
            if (exists) {
              // 如果存在，显示警告信息
              this.$message.warning('该药品已在所选药品类型里面');
            }else {
              if(this.form.ddtId){
            this.doMod();
          }else {
            this.doSave();
                 }
            }
          } else {
          return false;
        }
      });
    },
    //修改
    mod_type(row) {
      this.centerDialogVisible = true
      this.$nextTick(() => {
        //赋值到表单
        this.form.ddtId = row.ddtId
        this.form.typeFId = row.typeFId
        this.form.medicationFId = row.medicationFId
      })
    },
    //删除
    delete_type(id) {
      this.$axios.get(this.$HttpUrl+"/drugdrugtype/delete?id="+id).then(res=>res.data).then(res=>{
        if (res.code === 200) {
          this.$message({message: "操作成功!", type: 'success'})
          this.loadPost()
        } else {
          this.$message({message: "操作失败!", type: 'error'})
        }
      })
    },
    formatMedication(row){
      let temp = this.medication.find(item=>{
        return item.id === row.medicationFId
      })
      return temp && temp.name
    },
    formatType(row){
      let temp = this.medicationType.find(item=>{
        return item.typeId === row.typeFId
      })
      return temp && temp.typeName
    },
  },
}
</script>

<style scoped>

</style>