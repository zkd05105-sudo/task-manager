<template>
  <PageContainer title="我的课表" subtitle="导入学校总课表，按班级和周次查看个人上课安排">
    <template #actions>
      <el-button type="primary" @click="importVisible = true">
        <el-icon><UploadFilled /></el-icon>导入课表
      </el-button>
      <el-button :disabled="!entries.length" @click="handleExportPdf">
        <el-icon><Download /></el-icon>导出 PDF
      </el-button>
    </template>

    <section class="timetable-controls" aria-label="课表筛选">
      <el-select
        v-model="selectedImportId"
        class="schedule-select"
        placeholder="选择已导入课表"
        :disabled="!schedules.length"
        @change="loadTimetable"
      >
        <el-option
          v-for="schedule in schedules"
          :key="schedule.id"
          :label="`${schedule.term} · ${schedule.className}`"
          :value="schedule.id"
        />
      </el-select>
      <label class="week-control">
        <span>查看周次</span>
        <el-input-number v-model="week" :min="1" :max="30" controls-position="right" @change="loadTimetable" />
      </label>
      <el-button :loading="loading" :disabled="!selectedImportId" @click="loadTimetable">
        <el-icon><Refresh /></el-icon>刷新
      </el-button>
    </section>

    <div ref="pdfSurface" class="pdf-export-surface">
      <section v-if="viewData?.importId" class="timetable-summary">
        <div>
          <p class="summary-eyebrow">{{ viewData.term }}</p>
          <h3>{{ viewData.className }} · 第 {{ week }} 周</h3>
        </div>
        <div class="summary-count"><strong>{{ entries.length }}</strong><span>门本周课程</span></div>
      </section>

      <section v-if="viewData?.importId" class="timetable-board" aria-label="每周课程表">
        <article v-for="day in days" :key="day.value" class="day-column">
          <header class="day-header">
            <span>{{ day.label }}</span>
            <small>{{ coursesByDay(day.value).length }} 门</small>
          </header>
          <div class="day-content">
            <article v-for="course in coursesByDay(day.value)" :key="courseKey(course)" class="course-block">
              <p class="course-period">第 {{ course.startPeriod }}-{{ course.endPeriod }} 节</p>
              <h4>{{ course.courseName }}</h4>
              <p v-if="course.teacher">{{ course.teacher }}</p>
              <p v-if="course.classroom">{{ course.classroom }}</p>
              <p class="course-weeks">{{ weekLabel(course) }}</p>
            </article>
            <p v-if="!coursesByDay(day.value).length" class="free-slot">无课程</p>
          </div>
        </article>
      </section>

      <section v-if="viewData?.specialNotes" class="special-notes">
        <div class="notes-heading"><el-icon><DocumentChecked /></el-icon><h3>特别安排</h3></div>
        <pre>{{ viewData.specialNotes }}</pre>
      </section>

      <el-empty v-if="!loading && !viewData?.importId" description="还没有课表，导入学校总课表后即可查看" />
    </div>

    <el-dialog v-model="importVisible" title="导入总课表" width="760px" class="import-dialog" @closed="resetImport">
      <div class="import-body">
        <el-alert title="支持学校导出的 .xls 和 .xlsx 总课表。系统会先读取班级列并展示预览，确认后才会写入你的个人课表。" type="info" :closable="false" show-icon />

        <el-upload
          class="file-picker"
          drag
          :auto-upload="false"
          :limit="1"
          accept=".xls,.xlsx"
          :on-change="handleFileChange"
          :on-remove="resetFile"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="el-upload__text">拖入总课表，或点击选择文件</div>
          <template #tip><div class="el-upload__tip">仅支持 XLS、XLSX，文件最大 10 MB</div></template>
        </el-upload>

        <div v-if="selectedFile" class="import-step">
          <el-button :loading="parsing" @click="loadClassOptions">读取班级列</el-button>
          <span>{{ selectedFile.name }}</span>
        </div>

        <div v-if="classOptions.length" class="import-step class-step">
          <el-select v-model="selectedClass" filterable placeholder="选择你的班级" @change="loadPreview">
            <el-option v-for="name in classOptions" :key="name" :label="name" :value="name" />
          </el-select>
          <span v-if="preview?.term" class="term-label">{{ preview.term }}</span>
        </div>

        <section v-if="preview?.entries?.length" class="preview-panel">
          <div class="preview-heading">
            <div><h3>导入预览</h3><p>将写入 {{ preview.entries.length }} 条常规课程</p></div>
            <el-tag v-if="preview.replaceExisting" type="warning">将替换已有 {{ preview.existingEntryCount }} 条课程</el-tag>
          </div>
          <el-table :data="preview.entries" max-height="260" size="small">
            <el-table-column prop="courseName" label="课程" min-width="180" />
            <el-table-column label="时间" min-width="130">
              <template #default="{ row }">{{ dayLabel(row.weekday) }} {{ row.startPeriod }}-{{ row.endPeriod }} 节</template>
            </el-table-column>
            <el-table-column label="周次" min-width="100">
              <template #default="{ row }">{{ weekLabel(row) }}</template>
            </el-table-column>
            <el-table-column prop="classroom" label="地点" min-width="120" />
          </el-table>
        </section>
      </div>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!preview?.entries?.length" :loading="importing" @click="confirmImport">
          确认导入 {{ preview?.entries?.length || 0 }} 条课程
        </el-button>
      </template>
    </el-dialog>
  </PageContainer>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { DocumentChecked, Download, Refresh, UploadFilled } from '@element-plus/icons-vue'
import PageContainer from '@/components/common/PageContainer.vue'
import { getTimetable, importTimetable, previewTimetable } from '@/api/timetable'
import { exportTimetablePdf } from '@/utils/exportTimetablePdf'

const days = [
  { value: 1, label: '周一' }, { value: 2, label: '周二' }, { value: 3, label: '周三' },
  { value: 4, label: '周四' }, { value: 5, label: '周五' }, { value: 6, label: '周六' }, { value: 7, label: '周日' }
]
const loading = ref(false)
const importVisible = ref(false)
const selectedImportId = ref(null)
const week = ref(1)
const viewData = ref(null)
const selectedFile = ref(null)
const classOptions = ref([])
const selectedClass = ref('')
const preview = ref(null)
const parsing = ref(false)
const importing = ref(false)
const pdfSurface = ref(null)

const entries = computed(() => viewData.value?.entries || [])
const schedules = computed(() => viewData.value?.schedules || [])

onMounted(loadTimetable)

async function loadTimetable() {
  loading.value = true
  try {
    const result = await getTimetable({ importId: selectedImportId.value || undefined, week: week.value })
    viewData.value = result
    if (!selectedImportId.value && result.importId) selectedImportId.value = result.importId
  } finally {
    loading.value = false
  }
}

function coursesByDay(day) {
  return entries.value.filter(course => course.weekday === day)
}

function dayLabel(day) {
  return days.find(item => item.value === day)?.label || '未标注'
}

function weekLabel(course) {
  const range = course.startWeek && course.endWeek ? `${course.startWeek}-${course.endWeek}周` : '周次未标注'
  const pattern = course.weekPattern === 'ODD' ? ' 单周' : course.weekPattern === 'EVEN' ? ' 双周' : ''
  return `${range}${pattern}`
}

function courseKey(course) {
  return `${course.id || course.courseName}-${course.weekday}-${course.startPeriod}-${course.weekPattern}`
}

function handleFileChange(file) {
  selectedFile.value = file.raw
  classOptions.value = []
  selectedClass.value = ''
  preview.value = null
}

function resetFile() {
  selectedFile.value = null
  classOptions.value = []
  selectedClass.value = ''
  preview.value = null
}

function resetImport() {
  resetFile()
  parsing.value = false
  importing.value = false
}

async function loadClassOptions() {
  if (!selectedFile.value) return
  parsing.value = true
  try {
    const result = await previewTimetable(selectedFile.value)
    classOptions.value = result.availableClasses || []
    preview.value = result
    if (!classOptions.value.length) ElMessage.warning('未从该文件读取到班级列')
  } finally {
    parsing.value = false
  }
}

async function loadPreview() {
  if (!selectedFile.value || !selectedClass.value) return
  parsing.value = true
  try {
    preview.value = await previewTimetable(selectedFile.value, selectedClass.value)
  } finally {
    parsing.value = false
  }
}

async function confirmImport() {
  importing.value = true
  try {
    const result = await importTimetable(selectedFile.value, selectedClass.value)
    viewData.value = result
    selectedImportId.value = result.importId
    importVisible.value = false
    ElMessage.success(`已导入 ${result.entries.length} 条课程`)
  } finally {
    importing.value = false
  }
}

async function handleExportPdf() {
  if (!pdfSurface.value || !entries.value.length) return
  const term = viewData.value?.term || '课表'
  const className = viewData.value?.className || '我的课表'
  try {
    await exportTimetablePdf(pdfSurface.value, `${term}-${className}-第${week.value}周课表.pdf`)
    ElMessage.success('PDF 已开始下载')
  } catch {
    ElMessage.error('PDF 导出失败，请稍后重试')
  }
}
</script>

<style scoped>
.timetable-controls {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
  padding: 14px;
  border: 1px solid var(--border-soft);
  background: #f8fafc;
}

.schedule-select { width: min(360px, 100%); }
.week-control { display: grid; gap: 6px; color: var(--text-secondary); font-size: 13px; font-weight: 700; }

.pdf-export-surface { margin-top: 18px; }

.timetable-summary {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
  padding: 18px 20px;
  color: #fff;
  background: linear-gradient(135deg, #0f3b82, #2563eb 58%, #0ea5e9);
}

.summary-eyebrow { margin: 0 0 4px; font-size: 13px; opacity: 0.82; }
.timetable-summary h3 { margin: 0; font-size: 20px; letter-spacing: 0; }
.summary-count { display: flex; align-items: baseline; gap: 5px; white-space: nowrap; }
.summary-count strong { font-size: 28px; }
.summary-count span { font-size: 13px; opacity: 0.88; }

.timetable-board {
  display: grid;
  grid-template-columns: repeat(7, minmax(148px, 1fr));
  overflow-x: auto;
  border: 1px solid var(--border-soft);
  border-top: 0;
  background: #fff;
}

.day-column { min-height: 360px; border-right: 1px solid var(--border-soft); }
.day-column:last-child { border-right: 0; }
.day-header { display: flex; justify-content: space-between; align-items: center; padding: 12px; color: #1e3a8a; background: #eff6ff; border-bottom: 1px solid #dbeafe; font-weight: 800; }
.day-header small { color: var(--text-secondary); font-size: 12px; font-weight: 600; }
.day-content { display: grid; gap: 10px; padding: 10px; }
.course-block { min-height: 115px; padding: 10px; border-left: 4px solid #2563eb; background: #f8fbff; }
.course-block p { margin: 0; color: var(--text-secondary); font-size: 12px; line-height: 1.45; }
.course-block h4 { margin: 6px 0; color: var(--text-main); font-size: 14px; line-height: 1.45; letter-spacing: 0; }
.course-block .course-period { color: #1d4ed8; font-weight: 800; }
.course-block .course-weeks { margin-top: 7px; color: #475569; font-weight: 700; }
.free-slot { margin: 28px 0; color: #94a3b8; font-size: 13px; text-align: center; }

.special-notes { margin-top: 18px; padding: 16px 18px; border: 1px solid #bfdbfe; background: #f8fbff; }
.notes-heading { display: flex; align-items: center; gap: 8px; color: #1e40af; }
.notes-heading h3 { margin: 0; font-size: 15px; }
.special-notes pre { margin: 10px 0 0; white-space: pre-wrap; color: var(--text-secondary); font-family: inherit; font-size: 13px; line-height: 1.7; }

.import-body { display: grid; gap: 18px; }
.file-picker { width: 100%; }
.upload-icon { margin-bottom: 10px; color: var(--primary-color); font-size: 42px; }
.import-step { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; color: var(--text-secondary); font-size: 13px; }
.class-step .el-select { width: min(360px, 100%); }
.term-label { color: #1d4ed8; font-weight: 700; }
.preview-panel { border: 1px solid var(--border-soft); overflow: hidden; }
.preview-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 14px 16px; background: #f8fafc; }
.preview-heading h3 { margin: 0 0 4px; font-size: 16px; }
.preview-heading p { margin: 0; color: var(--text-secondary); font-size: 13px; }

@media (max-width: 760px) {
  .timetable-summary { align-items: flex-start; flex-direction: column; }
  .timetable-board { grid-template-columns: repeat(7, 170px); }
  .timetable-controls > * { width: 100%; }
  .week-control { width: 100%; }
  .week-control :deep(.el-input-number) { width: 100%; }
  .preview-heading { align-items: flex-start; flex-direction: column; }
}
</style>
