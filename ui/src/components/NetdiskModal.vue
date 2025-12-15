<template>
  <Modal
    v-model:visible="visible"
    :title="$t('core.common.buttons.add') + '网盘链接'"
    :width="600"
    @close="handleClose"
  >
    <Form
      ref="formRef"
      :model="formState"
      :label-width="80"
      label-position="left"
    >
      <FormItem
        label="资源名称"
        name="name"
        :rules="[{ required: true, message: '请输入资源名称' }]"
      >
        <Input
          v-model="formState.name"
          placeholder="请输入资源名称"
        />
      </FormItem>

      <FormItem
        label="网盘类型"
        name="source"
        :rules="[{ required: true, message: '请选择网盘类型' }]"
      >
        <Select
          v-model="formState.source"
          placeholder="请选择网盘类型"
        >
          <Option
            v-for="item in diskTypes"
            :key="item.value"
            :value="item.value"
          >
            <div class="flex items-center gap-2">
              <component
                :is="item.icon"
                class="w-5 h-5"
              />
              <span>{{ item.label }}</span>
            </div>
          </Option>
        </Select>
      </FormItem>

      <FormItem
        label="链接地址"
        name="link"
        :rules="[
          { required: true, message: '请输入链接地址' },
          { type: 'url', message: '请输入有效的 URL 地址' },
        ]"
      >
        <Input
          v-model="formState.link"
          placeholder="请输入网盘链接地址"
          @paste="handlePaste"
        />
      </FormItem>

      <FormItem
        label="提取码"
        name="password"
      >
        <Input
          v-model="formState.password"
          placeholder="请输入提取码（可选）"
          :maxlength="20"
        />
      </FormItem>

      <FormItem
        label="描述信息"
        name="description"
      >
        <Textarea
          v-model="formState.description"
          placeholder="请输入描述信息（可选）"
          :rows="3"
        />
      </FormItem>
    </Form>

    <template #footer>
      <Space>
        <Button @click="handleClose">
          {{ $t('core.common.buttons.cancel') }}
        </Button>
        <Button
          type="primary"
          @click="handleSubmit"
        >
          {{ $t('core.common.buttons.confirm') }}
        </Button>
      </Space>
    </template>
  </Modal>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  Modal,
  Form,
  FormItem,
  Input,
  Select,
  Option,
  Textarea,
  Button,
  Space,
} from '@halo-dev/components'
import IconCloud from '~icons/ri/cloud-line'
import IconBaidu from '~icons/ri/cloud-line'
import IconGoogleDrive from '~icons/ri/cloud-line'
import IconDropbox from '~icons/ri/cloud-line'
import IconMicrosoftOnedrive from '~icons/ri/cloud-line'

export interface NetdiskItem {
  id: string
  source: string
  name: string
  link: string
  password?: string
  description?: string
}

interface Props {
  visible: boolean
  initialData?: NetdiskItem
}

interface Emits {
  (e: 'update:visible', visible: boolean): void
  (e: 'confirm', data: NetdiskItem): void
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
})

const emit = defineEmits<Emits>()

const formRef = ref()
const visible = ref(props.visible)

const diskTypes = [
  { value: 'baidu', label: '百度网盘', icon: IconBaidu },
  { value: 'aliyun', label: '阿里云盘', icon: IconCloud },
  { value: 'quark', label: '夸克网盘', icon: IconCloud },
  { value: 'lanzou', label: '蓝奏云', icon: IconCloud },
  { value: '123pan', label: '123云盘', icon: IconCloud },
  { value: 'googledrive', label: 'Google Drive', icon: IconGoogleDrive },
  { value: 'dropbox', label: 'Dropbox', icon: IconDropbox },
  { value: 'onedrive', label: 'OneDrive', icon: IconMicrosoftOnedrive },
  { value: 'other', label: '其他', icon: IconCloud },
]

const formState = reactive<NetdiskItem>({
  id: props.initialData?.id || generateId(),
  source: props.initialData?.source || '',
  name: props.initialData?.name || '',
  link: props.initialData?.link || '',
  password: props.initialData?.password || '',
  description: props.initialData?.description || '',
})

function generateId(): string {
  return `netdisk-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
}

function handlePaste(event: ClipboardEvent) {
  const pastedText = event.clipboardData?.getData('text') || ''
  
  // 尝试从粘贴的文本中提取提取码（常见格式：链接后跟提取码）
  const patterns = [
    /提取码[：:]\s*([a-zA-Z0-9]{4,8})/i,
    /密码[：:]\s*([a-zA-Z0-9]{4,8})/i,
    /code[：:]\s*([a-zA-Z0-9]{4,8})/i,
    /\s+([a-zA-Z0-9]{4,8})\s*$/,
  ]
  
  for (const pattern of patterns) {
    const match = pastedText.match(pattern)
    if (match && match[1]) {
      formState.password = match[1]
      break
    }
  }
}

function handleSubmit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      emit('confirm', { ...formState })
      handleClose()
    }
  })
}

function handleClose() {
  visible.value = false
  emit('update:visible', false)
  
  // 重置表单
  formState.id = generateId()
  formState.source = ''
  formState.name = ''
  formState.link = ''
  formState.password = ''
  formState.description = ''
  formRef.value?.resetFields()
}
</script>

<style scoped>
.flex {
  display: flex;
}

.items-center {
  align-items: center;
}

.gap-2 {
  gap: 0.5rem;
}
</style>

