/**
 * 网盘卡片交互脚本
 * 处理复制提取码等功能
 */
(function () {
  'use strict'

  /**
   * 复制提取码到剪贴板
   */
  function copyNetdiskPassword(button) {
    const password = button.getAttribute('data-password')
    if (!password) {
      return
    }

    // 使用 Clipboard API
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard
        .writeText(password)
        .then(() => {
          showCopySuccess(button)
        })
        .catch((err) => {
          console.error('Failed to copy password:', err)
          fallbackCopy(password, button)
        })
    } else {
      // 降级方案
      fallbackCopy(password, button)
    }
  }

  /**
   * 降级复制方案
   */
  function fallbackCopy(text, button) {
    const textArea = document.createElement('textarea')
    textArea.value = text
    textArea.style.position = 'fixed'
    textArea.style.left = '-999999px'
    textArea.style.top = '-999999px'
    document.body.appendChild(textArea)
    textArea.focus()
    textArea.select()

    try {
      const successful = document.execCommand('copy')
      if (successful) {
        showCopySuccess(button)
      } else {
        console.error('Fallback copy failed')
      }
    } catch (err) {
      console.error('Fallback copy error:', err)
    } finally {
      document.body.removeChild(textArea)
    }
  }

  /**
   * 显示复制成功提示
   */
  function showCopySuccess(button) {
    const originalText = button.textContent
    button.classList.add('copied')
    button.textContent = '已复制'

    setTimeout(() => {
      button.classList.remove('copied')
      button.textContent = originalText
    }, 2000)
  }

  // 将函数暴露到全局作用域
  window.copyNetdiskPassword = copyNetdiskPassword

  // 监听动态加载的卡片
  if (typeof MutationObserver !== 'undefined') {
    const observer = new MutationObserver(function (mutations) {
      mutations.forEach(function (mutation) {
        mutation.addedNodes.forEach(function (node) {
          if (node.nodeType === 1) {
            // 检查是否是网盘卡片
            const cards = node.querySelectorAll
              ? node.querySelectorAll('.halo-netdisk-card')
              : []
            cards.forEach(function (card) {
              const copyButton = card.querySelector('.halo-netdisk-card-copy')
              if (copyButton && !copyButton.dataset.listener) {
                copyButton.dataset.listener = 'true'
                copyButton.addEventListener('click', function () {
                  copyNetdiskPassword(this)
                })
              }
            })
          }
        })
      })
    })

    observer.observe(document.body, {
      childList: true,
      subtree: true,
    })
  }

  // 为已存在的卡片绑定事件
  document.addEventListener('DOMContentLoaded', function () {
    const copyButtons = document.querySelectorAll('.halo-netdisk-card-copy')
    copyButtons.forEach(function (button) {
      button.addEventListener('click', function () {
        copyNetdiskPassword(this)
      })
    })
  })
})()

