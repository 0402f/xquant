<template>
  <span class="media-thumb">
    <button v-if="src" type="button" :aria-label="'预览' + alt" @click="opened = true">
      <video v-if="video" muted playsinline preload="metadata" :src="src" />
      <img v-else-if="!failed" :src="source" :alt="alt" loading="lazy" @error="retry" />
      <el-icon v-else><Picture /></el-icon>
      <el-icon class="zoom" :class="{ play: video }"><VideoPlay v-if="video" /><ZoomIn v-else /></el-icon>
    </button>
    <el-icon v-else><Picture /></el-icon>
    <el-dialog v-if="video" v-model="opened" append-to-body destroy-on-close width="840px" :title="alt">
      <video :src="src" controls autoplay playsinline style="width:100%;max-height:70vh"></video>
    </el-dialog>
    <el-image-viewer v-else-if="opened" teleported hide-on-click-modal :url-list="images"
      :initial-index="Math.max(0, images.indexOf(src))" @close="opened = false" />
  </span>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { Picture, ZoomIn, VideoPlay } from '@element-plus/icons-vue'

const props = defineProps({
  src: String, alt: { type: String, default: '图片' }, urls: Array, width: { type: Number, default: 480 }
})
const isVideo = url => /\.(mp4|webm)(\?|$)/i.test(url)
const video = computed(() => isVideo(props.src))
const images = computed(() => props.urls?.length ? props.urls.filter(url => !isVideo(url)) : [props.src])
const opened = ref(false)
const failed = ref(false)
const source = ref('')
watch(() => props.src, url => {
  failed.value = false
  source.value = url?.includes('aliyuncs.com') && !url.includes('?')
    ? url + '?x-oss-process=image/resize,w_' + props.width + '/format,webp/quality,q_78'
    : url
}, { immediate: true })
const retry = () => {
  if (source.value !== props.src) source.value = props.src
  else failed.value = true
}
</script>

<style scoped>
.media-thumb {
  position: relative;
  display: grid;
  place-items: center;
  overflow: hidden;
  padding: 0;
  width: 100%;
  height: 100%;
  flex-shrink: 0;
  border-radius: 10px;
  border: none;
  font-size: 20px;
  color: #9aafd5;
  background: linear-gradient(135deg,#e7effd,#f4f4ff);
}
.media-thumb button {
  display: grid;
  place-items: center;
  position: absolute;
  inset: 0;
  color: inherit;
  background: none;
  border: none;
  cursor: zoom-in;
  font-size: 20px;
}
.media-thumb button:focus-visible { outline-offset: -3px; }
.zoom.play { opacity: 1; font-size: 28px; }
.media-thumb :is(img, video) { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; transition: transform .4s; }
.media-thumb:is(:hover,:focus-within) img { transform: scale(1.07); }
.zoom { color: white; opacity: 0; position: absolute; inset: 0; width: 100%; height: 100%; background: #12244a44; transition: opacity .2s; }
.media-thumb:is(:hover,:focus-within) .zoom { opacity: 1; }
</style>
