<template>
  <div class="netdisk-list">
    <div
      v-if="items.length === 0"
      class="empty-state"
    >
      <p>暂无网盘链接</p>
    </div>
    <div
      v-else
      class="netdisk-items"
    >
      <div
        v-for="(item, index) in items"
        :key="item.id"
        class="netdisk-item"
      >
        <div class="item-content">
          <div class="item-header">
            <span class="item-name">{{ item.name }}</span>
            <span class="item-source">{{ getSourceLabel(item.source) }}</span>
          </div>
          <div
            v-if="item.description"
            class="item-description"
          >
            {{ item.description }}
          </div>
          <div class="item-link">
            <span class="link-text">{{ item.link }}</span>
            <span
              v-if="item.password"
              class="password-badge"
            >
              提取码: {{ item.password }}
            </span>
          </div>
        </div>
        <div class="item-actions">
          <Button
            size="small"
            @click="handleEdit(index)"
          >
            编辑
          </Button>
          <Button
            size="small"
            type="danger"
            @click="handleDelete(index)"
          >
            删除
          </Button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Button } from '@halo-dev/components'
import type { NetdiskItem } from './NetdiskModal.vue'

interface Props {
  items: NetdiskItem[]
}

interface Emits {
  (e: 'edit', index: number): void
  (e: 'delete', index: number): void
}

defineProps<Props>()
const emit = defineEmits<Emits>()

const sourceLabels: Record<string, string> = {
  baidu: '百度网盘',
  aliyun: '阿里云盘',
  quark: '夸克网盘',
  lanzou: '蓝奏云',
  '123pan': '123云盘',
  googledrive: 'Google Drive',
  dropbox: 'Dropbox',
  onedrive: 'OneDrive',
  other: '其他',
}

function getSourceLabel(source: string): string {
  return sourceLabels[source] || '其他'
}

function handleEdit(index: number) {
  emit('edit', index)
}

function handleDelete(index: number) {
  emit('delete', index)
}
</script>

<style scoped>
.netdisk-list {
  padding: 12px;
}

.empty-state {
  text-align: center;
  padding: 24px;
  color: #999;
}

.netdisk-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.netdisk-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #f9fafb;
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.item-name {
  font-weight: 500;
  color: #111827;
}

.item-source {
  font-size: 12px;
  color: #6b7280;
  background: #e5e7eb;
  padding: 2px 8px;
  border-radius: 4px;
}

.item-description {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 4px;
}

.item-link {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.link-text {
  color: #3b82f6;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.password-badge {
  color: #059669;
  background: #d1fae5;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 500;
}

.item-actions {
  display: flex;
  gap: 8px;
  margin-left: 12px;
}
</style>

