<template>
  <nav v-if="items.length" aria-label="探索更多" class="explore" :style="{ '--count': items.length }">
    <router-link v-for="item in items" :key="item.name" class="shortcut" :to="{ name: item.name }">
      <span class="object" aria-hidden="true">
        <span v-if="item.name === 'works'" class="folder">
          <span class="file"></span>
          <span class="folder-face">
            <svg viewBox="0 0 40 24" width="34" fill="none" stroke="currentColor" stroke-width="3" stroke-linejoin="round" stroke-linecap="round">
              <path d="m11 6-7 6 7 6M29 6l7 6-7 6M23 2l-6 20"/>
            </svg>
          </span>
        </span>
        <span v-else-if="item.name === 'gallery'" class="photos">
          <span></span><span></span>
        </span>
        <span v-else class="record"><i></i></span>
      </span>
      <span class="caption">
        <strong>{{ item.shortcut }}</strong>
        <span>{{ item.description }}</span>
      </span>
      <svg class="arrow" aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
        <path d="M5 19 19 5M6 5h13v13"/>
      </svg>
    </router-link>
  </nav>
</template>

<script setup>
import { computed } from 'vue'
import { visibleTabs } from '../stores/theme'

const items = computed(() => visibleTabs.value.filter(tab => tab.shortcut))
</script>

<style scoped>
.explore {
  display: grid;
  grid-template-columns: repeat(var(--count), minmax(0, 1fr));
  gap: clamp(14px, 1.65vw, 26px);
}
.shortcut {
  position: relative;
  display: flex;
  align-items: center;
  gap: clamp(14px, 1.6vw, 28px);
  padding: clamp(18px, 2.1vw, 32px);
  border-radius: 28px;
  background: linear-gradient(120deg, #ffffff29, #ffffff0a), #0b22483d;
  border: 1px solid #ffffff5e;
  box-shadow: inset 0 1px 1px #ffffff30, inset 0 -1px 1px #ffffff14, 0 14px 38px #071e4421;
  backdrop-filter: blur(24px) saturate(140%);
  -webkit-backdrop-filter: blur(24px) saturate(140%);
  transition: transform .32s ease, background-color .32s, box-shadow .32s;
}
.caption { display: grid; gap: 7px; }
.caption strong { font-size: clamp(18px, 1.5vw, 23px); font-weight: 600; }
.caption > span { color: #ffffffe0; font-size: 14px; }
.arrow { position: absolute; width: 18px; top: 22px; right: 24px; opacity: .86; }
.object {
  position: relative;
  display: grid;
  place-items: center;
  width: 1em;
  height: 1em;
  font-size: clamp(60px, 5.4vw, 84px);
  filter: drop-shadow(0 7px 7px #081c4a4a);
  transition: transform .35s cubic-bezier(.2,.8,.2,1.4);
}
.folder {
  position: relative; width: .9em; height: .64em;
  background: linear-gradient(#66caff, #0077ec);
  border-radius: .1em;
  transform: rotate(-9deg);
}
.folder::before {
  content: ''; position: absolute; top: -.08em; left: 0; width: .45em; height: .21em;
  border-radius: .08em .14em 0 0; background: #66caff;
}
.file, .folder-face { position: absolute; border-radius: .09em; }
.file { inset: .01em .05em .04em; background: linear-gradient(white, #99dfff); transform: rotate(5deg); }
.folder-face {
  display: grid; place-items: center; inset: .09em -.02em -.02em .01em;
  background: linear-gradient(165deg, #8be4ff, #3c9bff 70%, #2776ea);
  box-shadow: inset 0 1px 2px #ffffffc9;
  transform: skew(-6deg);
}
.photos span {
  position: absolute; inset: .08em .13em; border: .045em solid #fff; border-bottom-width: .12em;
  border-radius: .07em; box-shadow: 0 2px 7px #18264044;
  transform: translateX(-.09em) rotate(-15deg);
  background: linear-gradient(160deg, #79cedf, #f9eef0 48%, #3293ab 50%, #114a69);
}
.photos span + span {
  transform: translate(.085em,.035em) rotate(11deg);
  background: linear-gradient(#17465b70, #17465b70), url('/ridge.webp') 85% center / cover;
}
.record {
  width: .9em; height: .9em; border-radius: 50%; display: grid; place-items: center;
  background: repeating-radial-gradient(#1b203033 0 1px,#ffffff0c 1px 2px),
    repeating-conic-gradient(from 40deg, #0b1022, #191c2d 56deg, #62677b 88deg, #131422 118deg, #080b18 180deg);
  border: 1px solid #ffffff73;
}
.record i {
  width: 43%; height: 43%; border-radius: 50%;
  background: radial-gradient(#181628 10%, transparent 12%), linear-gradient(140deg,#addfe1,#579dba 40%,#315c9c);
}
@media (hover:hover) {
  .shortcut:hover { transform: translateY(-5px); background-color: #6c92c54d; box-shadow: 0 18px 44px #05193947; }
  .shortcut:hover .object { transform: rotate(8deg) scale(1.08); }
}
@media (max-width: 850px) {
  .shortcut { flex-direction: column; text-align: center; gap: 8px; border-radius: 22px; padding: 17px 5px; }
  .arrow { display: none; }
}
@media (max-width: 600px) {
  .explore { gap: 9px; }
  .object { font-size: 49px; }
  .folder-face svg { width: 23px; }
  .caption strong { font-size: 14px; }
  .caption > span { display: none; }
}
</style>
