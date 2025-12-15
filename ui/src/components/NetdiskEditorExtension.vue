<template>
  <NetdiskModal
    v-model:visible="modalVisible"
    :initial-data="editingItem"
    @confirm="handleConfirm"
  />
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import NetdiskModal, { type NetdiskItem } from './NetdiskModal.vue'

const modalVisible = ref(false)
const editingItem = ref<NetdiskItem | undefined>(undefined)
let currentEditor: any = null
let currentContext: any = null

function handleOpenModal(event: CustomEvent) {
  currentEditor = event.detail.editor
  currentContext = event.detail.context
  editingItem.value = undefined
  modalVisible.value = true
}

function handleConfirm(item: NetdiskItem) {
  if (!currentEditor) {
    return
  }

  // 插入代码标签到编辑器
  const tag = `[netdisk:${item.id}]`
  
  // 获取当前光标位置
  const cursor = currentEditor.getCursor()
  
  // 插入标签
  currentEditor.replaceRange(tag, cursor)
  
  // 将光标移动到标签后
  const newCursor = {
    line: cursor.line,
    ch: cursor.ch + tag.length,
  }
  currentEditor.setCursor(newCursor)
  currentEditor.focus()
  
  // 保存到 metadata
  saveToMetadata(item)
}

async function saveToMetadata(item: NetdiskItem) {
  if (!currentContext || !currentContext.post) {
    return
  }

  try {
    const post = currentContext.post
    const spec = post.spec || {}
    const metadata = spec.metadata || {}
    const items = metadata['plugin.netdisk.items'] 
      ? JSON.parse(metadata['plugin.netdisk.items']) 
      : []
    
    // 检查是否已存在相同 ID 的项
    const existingIndex = items.findIndex((i: NetdiskItem) => i.id === item.id)
    if (existingIndex >= 0) {
      items[existingIndex] = item
    } else {
      items.push(item)
    }
    
    // 更新 metadata
    metadata['plugin.netdisk.items'] = JSON.stringify(items)
    
    // 通过 API 更新文章
    const apiClient = (window as any).halo?.apiClient
    if (apiClient && post.metadata?.name) {
      await apiClient.post.update({
        name: post.metadata.name,
        post: {
          spec: {
            ...spec,
            metadata: {
              ...metadata,
            },
          },
        },
      })
    }
  } catch (error) {
    console.error('Failed to save netdisk item to metadata:', error)
  }
}

onMounted(() => {
  window.addEventListener('netdisk:open-modal', handleOpenModal as EventListener)
})

onUnmounted(() => {
  window.removeEventListener('netdisk:open-modal', handleOpenModal as EventListener)
})
</script>

