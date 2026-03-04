<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { websocketService } from './services/configsocket/websocket'
import themeConfig from './theme/themeConfig'
import viVN from 'ant-design-vue/es/locale/vi_VN'

onMounted(() => {
  websocketService.connect(() => { });
})
onUnmounted(() => {
  websocketService.disconnect();
})
</script>

<template>
  <a-config-provider :theme="themeConfig" :locale="viVN">
    <router-view />
  </a-config-provider>
</template>
