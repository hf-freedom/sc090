<template>
  <div class="app">
    <header class="header">
      <h1>📚 学习计划监督系统</h1>
    </header>

    <div class="container">
      <div class="sidebar">
        <div class="card sidebar-card">
          <h3>📋 我的计划</h3>
          <div class="plan-list">
            <div
              v-for="plan in allPlans"
              :key="plan.id"
              class="plan-item"
              :class="{ active: currentPlanId === plan.id }"
              @click="selectPlan(plan.id)"
            >
              <div class="plan-item-name">{{ plan.name }}</div>
              <div class="plan-item-info">
                {{ plan.totalLessons }}节 · {{ plan.dailyLessons }}节/天
              </div>
            </div>
            <div v-if="allPlans.length === 0" class="no-plans">
              暂无计划，请创建一个新计划
            </div>
          </div>
          <button @click="showCreateForm = true" class="btn btn-create">
            ➕ 创建新计划
          </button>
        </div>
      </div>

      <div class="main-content">
        <div v-if="showCreateForm" class="create-plan-modal">
          <div class="modal-overlay" @click="showCreateForm = false"></div>
          <div class="modal-content">
            <div class="card">
              <div class="modal-header">
                <h2>创建学习计划</h2>
                <button @click="showCreateForm = false" class="btn-close">✕</button>
              </div>
              <form @submit.prevent="createPlan" class="plan-form">
                <div class="form-group">
                  <label>计划名称</label>
                  <input v-model="planForm.name" type="text" placeholder="例如：Python基础课程" required />
                </div>
                <div class="form-group">
                  <label>总课程数</label>
                  <input v-model.number="planForm.totalLessons" type="number" min="1" placeholder="例如：120" required />
                </div>
                <div class="form-group">
                  <label>每日学习节数</label>
                  <input v-model.number="planForm.dailyLessons" type="number" min="1" placeholder="例如：3" required />
                </div>
                <div class="form-actions">
                  <button type="button" @click="showCreateForm = false" class="btn btn-secondary">取消</button>
                  <button type="submit" class="btn btn-primary">创建计划</button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <div v-if="currentPlanId" class="dashboard">
          <div class="alert" :class="alertClass">
            <span class="alert-icon">{{ alertIcon }}</span>
            <div>
              <strong>{{ statistics ? statistics.statusDescription : '正常' }}</strong>
              <p v-if="statistics && statistics.delayedDays > 0">当前延期 {{ statistics.delayedDays }} 天，累计 {{ statistics.completedLessons }} 节，剩余 {{ statistics.remainingLessons }} 节</p>
            </div>
          </div>

          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-value">{{ statistics ? statistics.totalCompletionRate : 0 }}%</div>
              <div class="stat-label">总完成率</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ statistics ? statistics.todayCompletionRate : 0 }}%</div>
              <div class="stat-label">今日完成率</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ statistics ? statistics.currentStreak : 0 }}</div>
              <div class="stat-label">连续学习天数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ statistics ? statistics.longestStreak : 0 }}</div>
              <div class="stat-label">最长连续天数</div>
            </div>
          </div>

          <div class="today-task-section">
            <div class="card">
              <h3>📅 今日任务</h3>
              <div v-if="todayTask" class="task-info">
                <div class="task-date">{{ todayTask.taskDate }}</div>
                <div class="task-status" :class="getStatusClass(todayTask.status)">
                  {{ getStatusText(todayTask.status) }}
                </div>
                <div class="task-detail">
                  <p>计划学习：<strong>{{ todayTask.plannedLessons }}</strong> 节</p>
                  <p v-if="todayTask.carriedOverLessons > 0">
                    延期累积：<strong>{{ todayTask.carriedOverLessons }}</strong> 节
                  </p>
                  <p>今日需完成：<strong class="highlight">{{ todayTask.totalRequired }}</strong> 节</p>
                  <p>已完成：<strong>{{ todayTask.completedLessons }}</strong> 节</p>
                </div>

                <div v-if="todayTask.status === 'PENDING'" class="checkin-section">
                  <div class="checkin-input">
                    <label>完成节数</label>
                    <input
                      v-model.number="checkInLessons"
                      type="number"
                      :min="0"
                      :max="todayTask.totalRequired"
                      placeholder="请输入完成节数"
                    />
                  </div>
                  <div class="checkin-buttons">
                    <button @click="handleCheckIn" class="btn btn-success">
                      ✅ 打卡
                    </button>
                    <button @click="handleLeave" class="btn btn-warning">
                      📝 请假
                    </button>
                    <button @click="handleSkip" class="btn btn-secondary">
                      ⏭️ 跳过
                    </button>
                  </div>
                </div>

                <div v-else class="task-completed">
                  <p>该任务已处理完成，状态：{{ getStatusText(todayTask.status) }}</p>
                </div>
              </div>
              <div v-else class="no-task">
                <p>暂无今日任务</p>
              </div>
            </div>
          </div>

          <div class="plan-info-section">
            <div class="card">
              <h3>📋 计划详情</h3>
              <div v-if="currentPlan" class="plan-details">
                <div class="detail-row">
                  <span class="detail-label">计划名称：</span>
                  <span class="detail-value">{{ currentPlan.name }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">总课程数：</span>
                  <span class="detail-value">{{ currentPlan.totalLessons }} 节</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">每日学习：</span>
                  <span class="detail-value">{{ currentPlan.dailyLessons }} 节</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">开始日期：</span>
                  <span class="detail-value">{{ currentPlan.startDate }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">预计完成：</span>
                  <span class="detail-value">{{ currentPlan.estimatedEndDate }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="welcome-section">
          <div class="card welcome-card">
            <div class="welcome-icon">📚</div>
            <h2>欢迎使用学习计划监督系统</h2>
            <p>创建您的第一个学习计划，开始您的学习之旅！</p>
            <button @click="showCreateForm = true" class="btn btn-primary btn-large">
              ➕ 创建学习计划
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="message" class="toast" :class="message.type">
      {{ message.text }}
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { planApi, taskApi, checkInApi, statisticsApi } from './api'

export default {
  name: 'App',
  setup() {
    const allPlans = ref([])
    const currentPlanId = ref(null)
    const currentPlan = ref(null)
    const todayTask = ref(null)
    const statistics = ref(null)
    const checkInLessons = ref(0)
    const message = ref(null)
    const showCreateForm = ref(false)

    const planForm = ref({
      name: '',
      totalLessons: 120,
      dailyLessons: 3
    })

    const alertClass = computed(() => {
      if (!statistics.value) return 'alert-normal'
      switch (statistics.value.reminderStatus) {
        case 'NORMAL': return 'alert-normal'
        case 'MILD_DELAY': return 'alert-warning'
        case 'SEVERE_DELAY': return 'alert-danger'
        case 'NEED_ADJUSTMENT': return 'alert-danger'
        default: return 'alert-normal'
      }
    })

    const alertIcon = computed(() => {
      if (!statistics.value) return '✅'
      switch (statistics.value.reminderStatus) {
        case 'NORMAL': return '✅'
        case 'MILD_DELAY': return '⚠️'
        case 'SEVERE_DELAY': return '🚨'
        case 'NEED_ADJUSTMENT': return '🚨'
        default: return '✅'
      }
    })

    const showMessageFn = (text, type = 'success') => {
      message.value = { text, type }
      setTimeout(() => {
        message.value = null
      }, 3000)
    }

    const getStatusClass = (status) => {
      switch (status) {
        case 'PENDING': return 'status-pending'
        case 'PARTIAL': return 'status-partial'
        case 'COMPLETED': return 'status-completed'
        case 'LEAVE': return 'status-leave'
        case 'SKIPPED': return 'status-skipped'
        case 'DELAYED': return 'status-delayed'
        default: return 'status-pending'
      }
    }

    const getStatusText = (status) => {
      switch (status) {
        case 'PENDING': return '待完成'
        case 'PARTIAL': return '部分完成'
        case 'COMPLETED': return '已完成'
        case 'LEAVE': return '请假'
        case 'SKIPPED': return '跳过'
        case 'DELAYED': return '延期'
        default: return '待完成'
      }
    }

    const loadAllPlans = async () => {
      try {
        const response = await planApi.getAll()
        if (response.data.success) {
          allPlans.value = response.data.data
        }
      } catch (error) {
        console.error('加载计划列表失败:', error)
      }
    }

    const selectPlan = async (planId) => {
      currentPlanId.value = planId
      await loadData()
    }

    const createPlan = async () => {
      try {
        const response = await planApi.create(planForm.value)
        if (response.data.success) {
          showCreateForm.value = false
          showMessageFn('学习计划创建成功！')
          await loadAllPlans()
          currentPlanId.value = response.data.data.id
          await loadData()
          planForm.value = {
            name: '',
            totalLessons: 120,
            dailyLessons: 3
          }
        } else {
          showMessageFn(response.data.message, 'error')
        }
      } catch (error) {
        showMessageFn('创建计划失败：' + (error.response?.data?.message || error.message), 'error')
      }
    }

    const loadData = async () => {
      if (!currentPlanId.value) return

      try {
        const [planRes, taskRes, statsRes] = await Promise.all([
          planApi.get(currentPlanId.value),
          taskApi.getToday(currentPlanId.value),
          statisticsApi.get(currentPlanId.value)
        ])

        if (planRes.data.success) {
          currentPlan.value = planRes.data.data
        }

        if (taskRes.data.success) {
          todayTask.value = taskRes.data.data
          if (todayTask.value) {
            checkInLessons.value = todayTask.value.totalRequired
          }
        }

        if (statsRes.data.success) {
          statistics.value = statsRes.data.data
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      }
    }

    const handleCheckIn = async () => {
      if (!todayTask.value) return
      
      if (checkInLessons.value < 0 || checkInLessons.value > todayTask.value.totalRequired) {
        showMessageFn('完成节数必须在 0 到 ' + todayTask.value.totalRequired + ' 之间', 'error')
        return
      }

      try {
        const response = await checkInApi.checkIn({
          taskId: todayTask.value.id,
          completedLessons: checkInLessons.value
        })

        if (response.data.success) {
          showMessageFn('打卡成功！')
          await loadData()
        } else {
          showMessageFn(response.data.message, 'error')
        }
      } catch (error) {
        showMessageFn('打卡失败：' + (error.response?.data?.message || error.message), 'error')
      }
    }

    const handleLeave = async () => {
      if (!todayTask.value) return
      
      try {
        const response = await checkInApi.leave({
          taskId: todayTask.value.id
        })

        if (response.data.success) {
          showMessageFn('请假成功！任务已顺延。')
          await loadData()
        } else {
          showMessageFn(response.data.message, 'error')
        }
      } catch (error) {
        showMessageFn('请假失败：' + (error.response?.data?.message || error.message), 'error')
      }
    }

    const handleSkip = async () => {
      if (!todayTask.value) return
      
      try {
        const response = await checkInApi.skip({
          taskId: todayTask.value.id
        })

        if (response.data.success) {
          showMessageFn('已跳过任务！任务已顺延。')
          await loadData()
        } else {
          showMessageFn(response.data.message, 'error')
        }
      } catch (error) {
        showMessageFn('跳过失败：' + (error.response?.data?.message || error.message), 'error')
      }
    }

    onMounted(async () => {
      await loadAllPlans()
      if (allPlans.value.length > 0) {
        currentPlanId.value = allPlans.value[0].id
        await loadData()
      }
    })

    return {
      allPlans,
      currentPlanId,
      currentPlan,
      todayTask,
      statistics,
      checkInLessons,
      message,
      showCreateForm,
      planForm,
      alertClass,
      alertIcon,
      selectPlan,
      createPlan,
      loadAllPlans,
      handleCheckIn,
      handleLeave,
      handleSkip,
      getStatusClass,
      getStatusText
    }
  }
}
</script>

<style>
.app {
  max-width: 1400px;
  margin: 0 auto;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h1 {
  color: white;
  font-size: 2.5rem;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.container {
  display: flex;
  gap: 20px;
}

.sidebar {
  width: 280px;
  flex-shrink: 0;
}

.sidebar-card {
  padding: 20px;
}

.sidebar-card h3 {
  margin-bottom: 15px;
  color: #333;
  font-size: 1.1rem;
}

.plan-list {
  max-height: 500px;
  overflow-y: auto;
  margin-bottom: 15px;
}

.plan-item {
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 8px;
  border: 2px solid transparent;
}

.plan-item:hover {
  background: #f5f7ff;
}

.plan-item.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-color: #667eea;
}

.plan-item-name {
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.plan-item-info {
  font-size: 0.85rem;
  color: #888;
}

.no-plans {
  text-align: center;
  padding: 30px 10px;
  color: #999;
  font-size: 0.9rem;
}

.btn-create {
  width: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.create-plan-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
}

.modal-content {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 450px;
  margin: 20px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.modal-header h2 {
  margin: 0;
  color: #333;
}

.btn-close {
  width: 36px;
  height: 36px;
  border: none;
  background: #f0f0f0;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.btn-close:hover {
  background: #e0e0e0;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 10px;
}

.welcome-section {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}

.welcome-card {
  text-align: center;
  padding: 60px 40px;
}

.welcome-icon {
  font-size: 5rem;
  margin-bottom: 20px;
}

.welcome-card h2 {
  color: #333;
  margin-bottom: 15px;
}

.welcome-card p {
  color: #666;
  margin-bottom: 30px;
}

.btn-large {
  padding: 16px 40px;
  font-size: 1.1rem;
}

.card {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0,0,0,0.1);
}

.card h2, .card h3 {
  margin-bottom: 20px;
  color: #333;
}

.plan-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: 600;
  color: #555;
}

.form-group input {
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.btn-success {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
}

.btn-success:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(17, 153, 142, 0.4);
}

.btn-warning {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.btn-warning:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(245, 87, 108, 0.4);
}

.btn-secondary {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.btn-secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(79, 172, 254, 0.4);
}

.alert {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.alert-normal {
  background: #e8f5e9;
  border-left: 4px solid #4caf50;
}

.alert-warning {
  background: #fff3e0;
  border-left: 4px solid #ff9800;
}

.alert-danger {
  background: #ffebee;
  border-left: 4px solid #f44336;
}

.alert-icon {
  font-size: 2rem;
}

.alert strong {
  display: block;
  font-size: 1.1rem;
}

.alert p {
  margin: 5px 0 0;
  color: #666;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0,0,0,0.08);
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  margin-top: 8px;
  color: #666;
  font-size: 0.9rem;
}

.today-task-section {
  margin-bottom: 20px;
}

.task-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.task-date {
  font-size: 1.1rem;
  color: #666;
}

.task-status {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 0.9rem;
  width: fit-content;
}

.status-pending {
  background: #e3f2fd;
  color: #1976d2;
}

.status-partial {
  background: #fff8e1;
  color: #f57c00;
}

.status-completed {
  background: #e8f5e9;
  color: #388e3c;
}

.status-leave {
  background: #f3e5f5;
  color: #7b1fa2;
}

.status-skipped {
  background: #eceff1;
  color: #546e7a;
}

.status-delayed {
  background: #ffebee;
  color: #d32f2f;
}

.task-detail {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
}

.task-detail p {
  margin: 8px 0;
  color: #555;
}

.task-detail strong {
  color: #333;
  font-size: 1.1rem;
}

.task-detail .highlight {
  color: #667eea;
}

.checkin-section {
  background: #f5f7ff;
  padding: 20px;
  border-radius: 8px;
}

.checkin-input {
  margin-bottom: 15px;
}

.checkin-input label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #555;
}

.checkin-input input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
}

.checkin-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.task-completed {
  background: #e8f5e9;
  padding: 15px;
  border-radius: 8px;
  text-align: center;
  color: #388e3c;
}

.no-task {
  text-align: center;
  padding: 40px;
  color: #999;
}

.plan-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.detail-label {
  color: #666;
}

.detail-value {
  font-weight: 600;
  color: #333;
}

.toast {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 15px 25px;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  z-index: 2000;
  animation: slideIn 0.3s ease;
}

.toast.success {
  background: #4caf50;
}

.toast.error {
  background: #f44336;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@media (max-width: 1024px) {
  .container {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
  }
  
  .plan-list {
    max-height: 200px;
    display: flex;
    gap: 10px;
    overflow-x: auto;
    padding-bottom: 10px;
  }
  
  .plan-item {
    min-width: 180px;
    margin-bottom: 0;
    flex-shrink: 0;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .plan-details {
    grid-template-columns: 1fr;
  }
  
  .checkin-buttons {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>
