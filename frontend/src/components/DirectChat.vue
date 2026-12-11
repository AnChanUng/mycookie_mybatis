<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { account } from '../sync';
import { membershipHeaders } from '../membership';
import Avatar from './Avatar.vue';
import DayDivider from './DayDivider.vue';
import EmojiButton from './EmojiButton.vue';
import ReactionChips from './ReactionChips.vue';
import ReactionPicker from './ReactionPicker.vue';
import SendIcon from './SendIcon.vue';
import { clock, layout, shortWhen, toggled } from './chatFormat';
import './Chat.css';
import { usePublicLooks } from '../profileStore';

const config = () => ({ headers: membershipHeaders(), timeout: 20000 });
const STATE_LABEL = { friends: '친구', sent: '요청 보냄', received: '요청 받음', none: '' };
const ACTIONS = {
  none: [['친구 요청', 'request', '친구 요청을 보냈어요.']],
  sent: [['요청 취소', 'remove', '친구 요청을 취소했어요.']],
  received: [['친구 수락', 'accept', '이제 친구예요!'], ['요청 거절', 'remove', '친구 요청을 거절했어요.']],
  friends: [['친구 삭제', 'remove', '친구에서 삭제했어요.']],
};

// 친구 찾기 · 받은 요청 · 추천 · 친구 목록과 1:1 대화. 모두 로그인한 계정끼리만 쓴다
// 계정이 바뀌면 부모(LoungeChat)가 :key 로 다시 만든다. 그래서 로그인 여부와 내 닉네임은 만들 때 한 번만 읽는다
const props = defineProps({
  participants: { type: Array, required: true },
  self: { type: String, default: '' },
  openWith: { type: Object, default: null },
});

const loggedIn = !!account();
const myName = account()?.nickname;

const threads = shallowRef([]);
const selected = shallowRef(null);
const messages = shallowRef([]);
const text = ref('');
const query = ref('');
const results = shallowRef(null);
const suggested = shallowRef([]);
const error = ref('');
const notice = ref('');
const busy = ref(false);
const loaded = ref(false);
const menu = ref(false);
let retry = null;
let active = true;
const list = useTemplateRef('list');
const inputRef = useTemplateRef('inputRef');

// 전체 채팅 접속자 가운데 닉네임이 같은 사람을 온라인으로 본다
const onlineNames = computed(() => new Set(props.participants.filter(p => p.id !== props.self).map(p => p.nickname)));
const onlineKey = computed(() => [...onlineNames.value].filter(n => n !== myName).sort().join('\n'));

const looks = usePublicLooks(() => [...threads.value.map(t => t.nickname), ...suggested.value.map(p => p.nickname), ...(results.value || []).map(p => p.nickname), selected.value?.nickname]);

async function refresh() {
  const { data } = await api.get('/direct', config());
  if (active) { threads.value = data; loaded.value = true; }
}

// 대화 목록은 5초마다 다시 받는다. 컴포넌트가 사라지면 멈춘다
let listTimer = null;
onMounted(() => {
  let pending = false;
  const poll = async () => {
    if (document.hidden || pending || !account()) return;
    pending = true;
    try { await refresh(); } catch { if (active) error.value = '목록을 불러오지 못했습니다. 잠시 후 다시 확인합니다.'; }
    finally { pending = false; }
  };
  poll();
  listTimer = setInterval(poll, 5000);
});
onUnmounted(() => { active = false; clearInterval(listTimer); });

// 접속 중인 계정 사용자를 친구 추천으로 보여 준다
async function loadSuggestions() {
  const key = onlineKey.value;
  if (!key || !account()) { suggested.value = []; return; }
  try {
    const { data } = await api.post('/direct/members', { nicknames: key.split('\n') }, config());
    if (active) suggested.value = data;
  } catch { /* 추천은 없어도 된다 */ }
}
watch(onlineKey, (_, __, onCleanup) => {
  const timer = setTimeout(loadSuggestions, 0);
  onCleanup(() => clearTimeout(timer));
}, { immediate: true });

// 입력이 잠깐 멈추면 닉네임 일부로 찾는다
watch(query, (value, _, onCleanup) => {
  const q = value.trim();
  let alive = true;
  const timer = setTimeout(async () => {
    if (!q) { if (alive) results.value = null; return; }
    try {
      const { data } = await api.get('/direct/search', { ...config(), params: { q } });
      if (alive) results.value = data;
    } catch { if (alive) results.value = []; }
  }, q ? 250 : 0);
  onCleanup(() => { alive = false; clearTimeout(timer); });
}, { immediate: true });

// 고른 대화는 3초마다 다시 받고 읽음으로 표시한다. 다른 대화를 고르거나 목록으로 돌아가면 멈춘다
watch(selected, (thread, _, onCleanup) => {
  if (!thread) return;
  let alive = true, pending = false;
  const poll = async () => {
    if (document.hidden || pending) return;
    pending = true;
    try {
      const { data } = await api.get(`/direct/${thread.id}/messages`, config());
      if (!alive) return;
      messages.value = data;
      if (data.length) await api.post(`/direct/${thread.id}/read`, { last: data.at(-1).id }, config());
    } catch { if (alive) error.value = '대화를 불러오지 못했습니다. 잠시 후 다시 확인합니다.'; }
    finally { pending = false; }
  };
  poll(); const timer = setInterval(poll, 3000);
  onCleanup(() => { alive = false; clearInterval(timer); });
});
// 글이 늘면 그린 뒤에 맨 아래로 내린다
watch(() => messages.value.length, () => { if (list.value) list.value.scrollTop = list.value.scrollHeight; }, { flush: 'post' });

async function run(action, done) {
  if (busy.value) return;
  busy.value = true; error.value = ''; notice.value = '';
  try {
    await action(); await refresh();
    if (done && active) notice.value = done;
    if (query.value.trim()) {
      const { data } = await api.get('/direct/search', { ...config(), params: { q: query.value.trim() } });
      if (active) results.value = data;
    }
    loadSuggestions();
  }
  catch (e) { if (active) error.value = e.response?.data?.error || '처리하지 못했습니다. 잠시 후 다시 시도해 주세요.'; }
  finally { if (active) busy.value = false; }
}
function choose(thread) {
  selected.value = thread; messages.value = []; text.value = ''; menu.value = false; retry = null; error.value = ''; notice.value = '';
}
function back() { selected.value = null; messages.value = []; }
const threadFor = async person => person.threadId
  ? { id: person.threadId }
  : (await api.post('/direct', { nickname: person.nickname }, config())).data;
const talk = person => run(async () => {
  const thread = await threadFor(person);
  if (active) choose({ ...thread, nickname: person.nickname, friendship: person.friendship });
});
const request = person => run(async () => {
  const thread = await threadFor(person);
  await api.post(`/direct/${thread.id}/friend`, { action: 'request' }, config());
}, `${person.nickname}님에게 친구 요청을 보냈어요.`);
const friend = (id, action, done) => run(() => api.post(`/direct/${id}/friend`, { action }, config()), done);

function send() {
  const thread = selected.value;
  if (!text.value.trim() || !thread) return;
  const body = retry?.text === text.value.trim() ? retry : { text: text.value.trim(), clientId: crypto.randomUUID() };
  retry = body;
  run(async () => {
    await api.post(`/direct/${thread.id}/messages`, body, config());
    if (!active) return;
    text.value = ''; retry = null;
    const { data } = await api.get(`/direct/${thread.id}/messages`, config());
    if (active) messages.value = data;
  });
}
async function react(message, emoji) {
  const threadId = selected.value.id;
  messages.value = messages.value.map(m => m.id === message.id ? { ...m, reactions: toggled(m.reactions, emoji) } : m);
  try {
    const { data } = await api.post(`/direct/${threadId}/messages/${message.id}/reactions`, { emoji }, config());
    if (active) messages.value = messages.value.map(m => m.id === message.id ? { ...m, reactions: data } : m);
  } catch (e) {
    if (!active) return;
    messages.value = messages.value.map(m => m.id === message.id ? { ...m, reactions: message.reactions } : m);
    error.value = e.response?.data?.error || '반응을 남기지 못했습니다.';
  }
}
function addEmoji(e) {
  text.value = (text.value + e).slice(0, 1000);
  inputRef.value?.focus();
}
function menuAction(action, done) {
  menu.value = false;
  friend(current.value.id, action, done);
}

// 프로필 카드의 1:1 대화 버튼으로 들어오면 그 사람과의 대화를 연다(같은 요청은 한 번만)
let openedFor = null;
watch(() => props.openWith, openWith => {
  if (!openWith?.nickname || openedFor === openWith || !account() || openWith.nickname === account()?.nickname) return;
  openedFor = openWith;
  talk({ nickname: openWith.nickname });
}, { immediate: true });

const current = computed(() => (selected.value ? threads.value.find(t => t.id === selected.value.id) || selected.value : null));
const currentOnline = computed(() => !!current.value && onlineNames.value.has(current.value.nickname));
const rows = computed(() => layout(messages.value, m => (m.mine ? 'me' : 'peer')));
const actions = computed(() => ACTIONS[current.value?.friendship] || []);

const received = computed(() => threads.value.filter(t => t.friendship === 'received'));
const friends = computed(() => threads.value.filter(t => t.friendship === 'friends')
  .sort((a, b) => Number(onlineNames.value.has(b.nickname)) - Number(onlineNames.value.has(a.nickname))));
const others = computed(() => threads.value.filter(t => t.friendship === 'none' || t.friendship === 'sent'));
const onlineFriends = computed(() => friends.value.filter(t => onlineNames.value.has(t.nickname)).length);
const recommend = computed(() => suggested.value.filter(p => p.friendship === 'none' || p.friendship === 'sent'));
// 친구 목록과 다른 대화는 같은 모양의 줄을 쓴다(React 때의 row 함수)
const threadSections = computed(() => [
  { key: 'friends', rows: friends.value },
  ...(others.value.length > 0 ? [{ key: 'others', rows: others.value }] : []),
]);
</script>

<template>
  <div v-if="!loggedIn" class="direct-panel direct-login">
    <span class="direct-login-icon" aria-hidden="true">👥</span>
    <strong>친구와 1:1 대화</strong>
    <p>친구 목록과 1:1 대화는 계정에 저장됩니다. 로그인하면 친구를 찾고 요청을 보낼 수 있어요.</p>
    <RouterLink to="/account" class="direct-primary">로그인하고 이용하기</RouterLink>
  </div>

  <div v-else-if="current" class="direct-panel direct-conversation">
    <div class="direct-heading">
      <button type="button" class="chat-icon-btn" :disabled="busy" aria-label="목록으로" @click="back">←</button>
      <Avatar :name="current.nickname" :look="looks[current.nickname]" :online="currentOnline" />
      <div class="direct-peer">
        <strong>{{ current.nickname }}</strong>
        <span>{{ currentOnline ? '접속 중' : '오프라인' }}{{ STATE_LABEL[current.friendship] ? `, ${STATE_LABEL[current.friendship]}` : '' }}</span>
      </div>
      <span class="direct-menu">
        <button type="button" class="chat-icon-btn" aria-label="친구 관리" :aria-expanded="menu" @click="menu = !menu">⋯</button>
        <div v-if="menu" class="direct-menu-list" role="menu">
          <button v-for="[label, action, done] in actions" :key="label" type="button" role="menuitem" :disabled="busy"
            :class="action === 'remove' ? 'danger' : ''" @click="menuAction(action, done)">{{ label }}</button>
        </div>
      </span>
    </div>
    <div v-if="current.friendship === 'received'" class="direct-banner">
      <span><b>{{ current.nickname }}</b>님이 친구 요청을 보냈어요.</span>
      <button type="button" class="direct-primary" :disabled="busy" @click="friend(current.id, 'accept', '이제 친구예요!')">수락</button>
      <button type="button" :disabled="busy" @click="friend(current.id, 'remove', '친구 요청을 거절했어요.')">거절</button>
    </div>
    <p v-if="error" role="alert" class="lounge-error">{{ error }}</p>
    <p v-if="notice" role="status" class="direct-notice">{{ notice }}</p>
    <div ref="list" class="direct-messages lounge-list">
      <div v-if="!messages.length" class="direct-first">
        <Avatar :name="current.nickname" :look="looks[current.nickname]" :online="currentOnline" />
        <strong>{{ current.nickname }}</strong>
        <p>두 사람만 볼 수 있는 대화예요. 첫 메시지를 보내 보세요.</p>
      </div>
      <div v-for="{ m, day, first, last } in rows" :key="m.id" class="lounge-row-wrap">
        <DayDivider v-if="day" :at="m.at" />
        <div :class="`lounge-msg${m.mine ? ' mine' : ''}${first ? ' first' : ''}${last ? ' last' : ''}`">
          <template v-if="!m.mine">
            <Avatar v-if="first" :name="current.nickname" :look="looks[current.nickname]" />
            <span v-else class="chat-avatar-gap" />
          </template>
          <div class="lounge-msg-body">
            <div class="lounge-line">
              <span class="lounge-bubble">{{ m.text }}</span>
              <time v-if="last" class="lounge-time" :datetime="m.at">{{ clock(m.at) }}</time>
              <ReactionPicker @pick="emoji => react(m, emoji)" />
            </div>
            <ReactionChips :items="m.reactions" @toggle="emoji => react(m, emoji)" />
          </div>
        </div>
      </div>
    </div>
    <!-- v-model 대신 :value + @input: 한글을 조합하는 중에도 글과 보내기 버튼이 바로 따라오게 한다 -->
    <form class="lounge-form" @submit.prevent="send">
      <EmojiButton :disabled="busy" @pick="addEmoji" />
      <input ref="inputRef" aria-label="1:1 메시지" :placeholder="`${current.nickname}님에게 메시지`" maxlength="1000" :value="text" :disabled="busy" @input="text = $event.target.value">
      <button type="submit" class="chat-send" :disabled="busy || !text.trim()" aria-label="보내기"><SendIcon /></button>
    </form>
  </div>

  <div v-else class="direct-panel">
    <form class="direct-search" role="search" @submit.prevent>
      <span aria-hidden="true">🔍</span>
      <input aria-label="친구 찾기" placeholder="닉네임으로 친구 찾기" :value="query" maxlength="20" @input="query = $event.target.value">
      <button v-if="query" type="button" class="chat-icon-btn" aria-label="검색어 지우기" @click="query = ''">×</button>
    </form>
    <p v-if="error" role="alert" class="lounge-error">{{ error }}</p>
    <p v-if="notice" role="status" class="direct-notice">{{ notice }}</p>

    <section v-if="results" class="direct-section">
      <h3>검색 결과</h3>
      <p v-if="!results.length" class="direct-empty">'{{ query.trim() }}'(으)로 찾은 계정이 없어요. 닉네임을 다시 확인해 주세요.</p>
      <div v-for="p in results" :key="p.nickname" class="direct-person">
        <Avatar :name="p.nickname" :look="looks[p.nickname]" :online="onlineNames.has(p.nickname)" />
        <span class="direct-person-name"><strong>{{ p.nickname }}</strong><span>{{ onlineNames.has(p.nickname) ? '지금 접속 중' : '계정 사용자' }}</span></span>
        <button type="button" :disabled="busy" @click="talk(p)">메시지</button>
        <button v-if="p.friendship === 'none'" type="button" class="direct-primary" :disabled="busy" @click="request(p)">친구 요청</button>
        <button v-else-if="p.friendship === 'sent'" type="button" disabled>요청됨</button>
        <button v-else-if="p.friendship === 'received'" type="button" class="direct-primary" :disabled="busy" @click="friend(p.threadId, 'accept', '이제 친구예요!')">수락</button>
        <span v-else-if="p.friendship === 'friends'" class="direct-tag">친구</span>
      </div>
    </section>
    <template v-else>
      <section v-if="received.length > 0" class="direct-section">
        <h3>받은 친구 요청 <em>{{ received.length }}</em></h3>
        <div v-for="t in received" :key="t.id" class="direct-request">
          <Avatar :name="t.nickname" :look="looks[t.nickname]" :online="onlineNames.has(t.nickname)" />
          <span class="direct-person-name"><strong>{{ t.nickname }}</strong><span>친구가 되고 싶어 해요</span></span>
          <button type="button" class="direct-primary" :disabled="busy" @click="friend(t.id, 'accept', `${t.nickname}님과 친구가 됐어요!`)">수락</button>
          <button type="button" :disabled="busy" @click="friend(t.id, 'remove', '친구 요청을 거절했어요.')">거절</button>
        </div>
      </section>

      <section v-if="recommend.length > 0" class="direct-section">
        <h3>지금 접속 중인 사람</h3>
        <div class="direct-suggest">
          <div v-for="p in recommend" :key="p.nickname" class="direct-suggest-card">
            <Avatar :name="p.nickname" :look="looks[p.nickname]" online />
            <strong :title="p.nickname">{{ p.nickname }}</strong>
            <button v-if="p.friendship === 'sent'" type="button" disabled>요청됨</button>
            <button v-else type="button" class="direct-primary" :disabled="busy" @click="request(p)">+ 친구</button>
          </div>
        </div>
      </section>

      <section v-for="section in threadSections" :key="section.key" class="direct-section">
        <template v-if="section.key === 'friends'">
          <h3>친구 <em>{{ friends.length }}</em><span v-if="friends.length > 0" class="direct-sub">· 접속 중 {{ onlineFriends }}</span></h3>
          <p v-if="!loaded" class="direct-empty">목록을 불러오는 중…</p>
          <p v-if="loaded && !friends.length" class="direct-empty">아직 친구가 없어요. 위에서 닉네임을 찾아 친구 요청을 보내 보세요.</p>
        </template>
        <h3 v-else>다른 대화</h3>
        <button v-for="t in section.rows" :key="t.id" type="button" :class="`direct-row${t.unread > 0 ? ' unread' : ''}`" :disabled="busy" @click="choose(t)">
          <Avatar :name="t.nickname" :look="looks[t.nickname]" :online="onlineNames.has(t.nickname)" />
          <span class="direct-row-main">
            <span class="direct-row-top">
              <strong>{{ t.nickname }}</strong>
              <span v-if="STATE_LABEL[t.friendship] && t.friendship !== 'friends'" class="direct-tag">{{ STATE_LABEL[t.friendship] }}</span>
              <time>{{ shortWhen(t.lastAt) }}</time>
            </span>
            <span class="direct-row-sub">
              <span>{{ t.lastText ? `${t.lastMine ? '나: ' : ''}${t.lastText}` : (onlineNames.has(t.nickname) ? '지금 접속 중' : '아직 대화가 없어요') }}</span>
              <b v-if="t.unread > 0" class="direct-unread" :aria-label="`새 메시지 ${t.unread}개`">{{ t.unread > 99 ? '99+' : t.unread }}</b>
            </span>
          </span>
        </button>
      </section>
    </template>
  </div>
</template>
