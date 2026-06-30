<template>
  <span class="role-tag" :class="roleClass">{{ roleLabel }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ role: { type: String, default: '' } })

const roleLabel = computed(() => props.role === 'MENTOR' ? '导师' : '实习生')
const roleClass = computed(() => props.role === 'MENTOR' ? 'mentor' : 'intern')
</script>

<style scoped>
.role-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.12);
}

.role-tag.mentor {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.role-tag.intern {
  background: linear-gradient(135deg, #16a34a, #22c55e);
}
</style>

