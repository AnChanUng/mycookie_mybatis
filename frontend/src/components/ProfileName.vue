<script setup>
import { ref, useTemplateRef } from 'vue';
import ProfilePopover from './ProfilePopover.vue';

// 닉네임을 감싸는 버튼. 누르면 그 옆에 프로필 카드가 뜬다.
// 뿌리가 여럿이라 class 가 저절로 붙지 않으므로 버튼에 직접 붙인다(className prop 과 class 속성 둘 다 받는다)
defineOptions({ inheritAttrs: false });
defineProps({
  nickname: { type: String, default: '' },
  className: { type: String, default: '' },
});

const anchor = ref(null);
const button = useTemplateRef('button');
function toggle() {
  anchor.value = anchor.value ? null : button.value.getBoundingClientRect();
}
</script>

<template>
  <slot v-if="!nickname" />
  <template v-else>
    <button ref="button" type="button" :class="['profile-name-btn', className, $attrs.class]" aria-haspopup="dialog" :aria-expanded="!!anchor"
      @click.stop="toggle">
      <slot>{{ nickname }}</slot>
    </button>
    <!-- createPortal(document.body) 자리 -->
    <Teleport v-if="anchor" to="body">
      <ProfilePopover :nickname="nickname" :anchor="anchor" :return-focus="button" @close="anchor = null" />
    </Teleport>
  </template>
</template>
