<template>
  <div class="reports-container">
    <!-- 页面标题 -->
    <div class="header">
      <h1>健康报告</h1>
      <el-button type="primary" @click="handleGenerateReport">
        <el-icon><DocumentAdd /></el-icon>
        生成报告
      </el-button>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-container">
      <el-select v-model="filterPatient" placeholder="选择患者" clearable @change="handleFilter">
        <el-option
            v-for="patient in patientOptions"
            :key="patient.id"
            :label="patient.name"
            :value="patient.id"
        />
      </el-select>

      <el-select v-model="filterReportType" placeholder="报告类型" clearable @change="handleFilter">
        <el-option label="日报" value="DAILY" />
        <el-option label="周报" value="WEEKLY" />
        <el-option label="月报" value="MONTHLY" />
        <el-option label="专项报告" value="SPECIAL" />
      </el-select>

      <el-date-picker
          v-model="filterDateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
      />
    </div>

    <!-- 报告列表 -->
    <el-table
        :data="reportList"
        v-loading="loading"
        style="width: 100%"
        :default-sort="{ prop: 'createTime', order: 'descending' }"
    >
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="patientName" label="患者姓名" min-width="120" />
      <el-table-column prop="reportType" label="报告类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getReportTypeTag(row.reportType)">
            {{ getReportTypeText(row.reportType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reportDate" label="报告日期" width="120" />
      <el-table-column prop="summary" label="报告摘要" min-width="200" show-overflow-tooltip />
      <el-table-column prop="doctorName" label="生成医生" width="120" />
      <el-table-column prop="createTime" label="生成时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewReport(row)">
            <el-icon><View /></el-icon>
            查看
          </el-button>
          <el-button type="success" link @click="handleDownloadReport(row)">
            <el-icon><Download /></el-icon>
            下载
          </el-button>
          <el-button type="danger" link @click="handleDeleteReport(row)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <!-- 报告详情对话框 -->
    <el-dialog
        v-model="detailDialogVisible"
        title="健康报告详情"
        width="800px"
        top="5vh"
    >
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DocumentAdd, View, Download, Delete } from '@element-plus/icons-vue'


// 响应式数据
const loading = ref(false)
const filterPatient = ref('')
const filterReportType = ref('')
const filterDateRange = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const currentReportId = ref('')

// 数据列表
const reportList = ref([])
const patientOptions = ref([])

// 生命周期
onMounted(() => {
  loadReportList()
  loadPatientOptions()
})

// 方法定义
/**
 * 加载报告列表
 */
const loadReportList = async () => {
  loading.value = true
  try {
    // 模拟API调用
    setTimeout(() => {
      reportList.value = [
        {
          id: 1,
          patientName: '张大爷',
          reportType: 'WEEKLY',
          reportDate: '2024-01-15',
          summary: '本周血压控制良好，血糖略有波动，建议继续监测',
          doctorName: '王医生',
          createTime: '2024-01-15 10:30:00'
        },
        {
          id: 2,
          patientName: '李奶奶',
          reportType: 'MONTHLY',
          reportDate: '2024-01-10',
          summary: '月度健康评估：整体状况稳定，需注意膝关节保养',
          doctorName: '王医生',
          createTime: '2024-01-10 14:20:00'
        }
      ]
      total.value = 2
      loading.value = false
    }, 500)
  } catch (error) {
    loading.value = false
    ElMessage.error('加载报告列表失败')
  }
}

/**
 * 加载患者选项
 */
const loadPatientOptions = async () => {
  try {
    // 模拟API调用
    patientOptions.value = [
      { id: 1, name: '张大爷' },
      { id: 2, name: '李奶奶' }
    ]
  } catch (error) {
    ElMessage.error('加载患者列表失败')
  }
}

/**
 * 获取报告类型标签样式
 */
const getReportTypeTag = (type) => {
  const typeMap = {
    DAILY: 'primary',
    WEEKLY: 'success',
    MONTHLY: 'warning',
    SPECIAL: 'danger'
  }
  return typeMap[type] || 'info'
}

/**
 * 获取报告类型文本
 */
const getReportTypeText = (type) => {
  const typeMap = {
    DAILY: '日报',
    WEEKLY: '周报',
    MONTHLY: '月报',
    SPECIAL: '专项报告'
  }
  return typeMap[type] || '未知'
}

/**
 * 处理筛选
 */
const handleFilter = () => {
  currentPage.value = 1
  loadReportList()
}

/**
 * 处理日期变化
 */
const handleDateChange = () => {
  currentPage.value = 1
  loadReportList()
}

/**
 * 处理分页大小变化
 */
const handleSizeChange = (size) => {
  pageSize.value = size
  loadReportList()
}

/**
 * 处理当前页变化
 */
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadReportList()
}

/**
 * 生成报告
 */
const handleGenerateReport = () => {
  ElMessage.info('跳转到生成报告页面')
  // 实际项目中这里可以跳转到专门的报告生成页面
}

/**
 * 查看报告详情
 */
const handleViewReport = (report) => {
  currentReportId.value = report.id
  detailDialogVisible.value = true
}

/**
 * 下载报告
 */
const handleDownloadReport = async (report) => {
  try {
    // 模拟下载过程
    loading.value = true
    setTimeout(() => {
      ElMessage.success(`报告"${report.reportDate} ${report.patientName}"下载成功`)
      loading.value = false
    }, 1000)
  } catch (error) {
    ElMessage.error('下载失败')
    loading.value = false
  }
}

/**
 * 删除报告
 */
const handleDeleteReport = async (report) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除"${report.patientName}"的${getReportTypeText(report.reportType)}报告吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 模拟API调用
    ElMessage.success('删除成功')
    loadReportList()
  } catch (error) {
    // 用户取消删除
  }
}
</script>

<style scoped>
.reports-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-container {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>