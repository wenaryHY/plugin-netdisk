import { definePlugin } from '@halo-dev/console-shared'
import { markRaw } from 'vue'
import RiCloudLine from '~icons/ri/cloud-line'
import NetdiskModal from './components/NetdiskModal.vue'
import NetdiskEditorExtension from './components/NetdiskEditorExtension.vue'

export default definePlugin({
  components: {
    NetdiskModal,
    NetdiskEditorExtension,
  },
  routes: [],
  extensionPoints: {
    // @ts-ignore - editor:toolbox 扩展点可能不在类型定义中，但实际可用
    'editor:toolbox': () => {
      return [
        {
          name: 'netdisk-link',
          title: '插入网盘链接',
          icon: markRaw(RiCloudLine),
          onClick: (editor: any, context: any) => {
            // 触发自定义事件，由 NetdiskEditorExtension 组件处理
            const event = new CustomEvent('netdisk:open-modal', {
              detail: { editor, context },
            })
            window.dispatchEvent(event)
          },
        },
      ]
    },
  },
  setup(halo: any) {
    // 确保编辑器扩展组件被挂载
    if (halo?.extension?.register) {
      halo.extension.register('editor:extension', {
        name: 'netdisk-editor-extension',
        component: markRaw(NetdiskEditorExtension),
      })
    }
  },
})
