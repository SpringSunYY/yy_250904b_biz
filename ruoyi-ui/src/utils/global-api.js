import { listDept } from '@/api/system/dept'
import { listUser } from '@/api/system/user'
import { getDicts } from '@/api/system/dict/data'


const GlobalApi = {
  //申请部门
  async listDeptForm(query) {
    const res = await listDept(query)
    const options = res.data.map(item => { // 直接转换为 options 数组
      return {
        label: item.deptName,
        value: item.deptId
      }
    })
    return options || [] // 直接返回 options 数组
  },
  //用户
  listUserForm: async function(query) {
    const res = await listUser(query)
    const options = res.rows.map(item => {
      return {
        label: item.userName,
        value: item.userId
      }
    })
    return options || []
  },
  //字典
  listDictForm: async function(query) {
    const res = await getDicts(query)
    return res.data.map(item => {
      return {
        label: item.dictLabel,
        value: item.dictValue.toString()
      }
    })
  },
}

// 导出一个 Vue 插件对象
export default {
  install(Vue) {
    // 关键步骤：将整个 API 对象挂载到 Vue 原型上
    // $globalApi 这个命名非常清晰，不会造成污染
    Vue.prototype.$globalApi = GlobalApi
  }
}
