<script setup>
import { computed, nextTick, onUnmounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { visitorId } from '../track';
import { NICKNAME_MAX, cleanNickname, isAutoNickname, myNickname, rerollNickname, saveNickname, savedNickname } from '../nickname';
import { account, changeNickname, onAccountChange } from '../sync';
import { membershipHeaders } from '../membership';
import DirectChat from './DirectChat.vue';
import Avatar from './Avatar.vue';
import DayDivider from './DayDivider.vue';
import DeleteMessageButton from './DeleteMessageButton.vue';
import EmojiButton from './EmojiButton.vue';
import ReactionChips from './ReactionChips.vue';
import ReactionPicker from './ReactionPicker.vue';
import SendIcon from './SendIcon.vue';
import ChatText from './ChatText.vue';
import { clock, layout } from './chatFormat';
import './Chat.css';
import { usePublicLooks } from '../profileStore';
import ProfileName from './ProfileName.vue';

const accountSnapshot = () => `${account()?.token || ''}:${account()?.nickname || ''}`;

const POLL_OPEN = 3000;
const POLL_CLOSED = 30000;
const TEXT_MAX = 200;
// 대화 기록은 2026년 11월 22일(한국 시간) 0시부터 계속 보여 준다. 날이 바뀌어도 지우지 않는다
const HISTORY_START = Date.parse('2026-11-22T00:00:00+09:00');
const inHistory = m => new Date(m.at).getTime() >= HISTORY_START;
const KEEP = 200;
const SEEN_KEY = 'lounge:seen';

// 서버는 반응을 이모지 → 누른 사람(방문자 ID 앞 8자) 목록으로 보낸다
const reactionList = (m, me) => Object.entries(m.reactions || {})
  .map(([emoji, who]) => ({ emoji, count: who.length, mine: who.includes(me) }));

const readSeen = () => { try { return Number(localStorage.getItem(SEEN_KEY)) || 0; } catch { return 0; } };
const writeSeen = (id) => { try { localStorage.setItem(SEEN_KEY, String(id)); } catch { /* storage unavailable */ } };

// 접속해 있는 사람들이 함께 쓰는 채팅 창. 닫혀 있을 때도 가끔 새 글을 확인해 헤더에 알림 점을 띄운다
const props = defineProps({
  open: { type: Boolean, default: false },
  online: { type: Number, default: 0 },
  directUnread: { type: Number, default: 0 },
  directTarget: { type: Object, default: null },
});
// 닫기, 접속자 수, 안 읽은 글 수를 부모에 알린다
const emit = defineEmits(['close', 'online', 'unread']);

// 로그인, 로그아웃, 닉네임 변경을 따라간다
const identity = ref(accountSnapshot());
const offAccount = onAccountChange(() => { identity.value = accountSnapshot(); });
onUnmounted(offAccount);

const messages = shallowRef([]);
const ready = ref(false);
const text = ref('');
const error = ref('');
const sending = ref(false);
const pending = shallowRef([]);
// 관리 권한(ADMIN) 계정에만 글마다 삭제 단추를 보여 준다. 실제 권한은 서버가 다시 확인한다
const canModerate = ref(false);
const removing = ref(0);
watch([() => props.open, identity], ([isOpen], _old, onCleanup) => {
  const token = account()?.token;
  if (!isOpen || !token) { canModerate.value = false; return; }
  let alive = true;
  api.get('/auth/me', { headers: { Authorization: `Bearer ${token}` }, timeout: 15000 })
    .then(({ data }) => { if (alive) canModerate.value = Array.isArray(data?.roles) && data.roles.includes('ADMIN'); })
    .catch(() => { if (alive) canModerate.value = false; });
  onCleanup(() => { alive = false; });
}, { immediate: true });
const streaming = ref(false);
const nickname = ref(savedNickname());
// 자동 이름이 겹쳐 새로 지은 횟수(한 화면에서 끝없이 바꾸지 않게 세 번까지)
let rerolls = 0;
const naming = ref(false);
const draftName = ref('');
const participants = shallowRef([]);
// 내 접속자 번호
const selfId = ref('');
const challenging = ref(false);
const room = ref(null);
const tab = ref('public');
// 프로필 카드에서 1:1 대화를 누르면 친구 · 1:1 대화 탭으로 넘어간다
watch(() => props.directTarget, target => { if (target) tab.value = 'direct'; }, { immediate: true });
const unseen = ref(0);
const inputRef = useTemplateRef('inputRef');
const nameInput = useTemplateRef('nameInput');
const displayName = computed(() => {
  void identity.value; // 계정이 바뀌면 다시 읽는다
  return account()?.nickname || nickname.value;
});

let lastId = 0;
let epoch = null;
const listRef = useTemplateRef('listRef');
let stick = true;
let inFlight = false;
let polling = false;
let streamVersion = 0;
const acknowledged = new Set();
const me = (visitorId() || '').slice(0, 8);

// 받은 글을 목록에 합친다. replace면 처음부터 다시 받은 것이다
function take(rows, replace, advance = true) {
  const newest = rows.length ? rows[rows.length - 1].id : (replace ? 0 : lastId);
  if (advance) lastId = replace ? newest : Math.max(lastId, newest);
  const confirmed = new Set(rows.map(m => m.clientId).filter(Boolean));
  for (const id of confirmed) acknowledged.add(id);
  while (acknowledged.size > KEEP) acknowledged.delete(acknowledged.values().next().value);
  pending.value = pending.value.filter(m => !confirmed.has(m.clientId));
  const prev = messages.value;
  const have = new Set(replace ? [] : prev.map(m => m.id));
  messages.value = [...(replace ? [] : prev), ...rows.filter(m => !have.has(m.id))]
    .filter(inHistory).sort((a, b) => a.id - b.id).slice(-KEEP);
  if (props.open) {
    writeSeen(lastId);
    emit('unread', false);
  } else {
    // 처음 온 사람에게는 예전 대화를 새 글로 치지 않는다
    let seen = readSeen();
    if (!seen) { seen = lastId; writeSeen(seen); }
    emit('unread', lastId > seen);
  }
}

async function poll() {
  if (document.hidden || polling) return;
  polling = true;
  const version = streamVersion;
  try {
    const first = epoch === null;
    let { data } = await api.get('/lounge/messages', { params: first ? {} : { after: lastId } });
    // 관리자가 글을 지웠으면 목록을 통째로 다시 받는다
    const reset = !first && data.epoch !== epoch;
    if (reset) ({ data } = await api.get('/lounge/messages'));
    if (version !== streamVersion) return;
    epoch = data.epoch;
    take(data.messages, first || reset);
    emit('online', data.online);
    if (Array.isArray(data.participants)) participants.value = data.participants;
    ready.value = true;
  } catch {
    /* 서버가 잠들어 있거나 끊겼다. 다음 차례에 다시 물어본다 */
  } finally { polling = false; }
}

// 열려 있고 실시간 연결이 없으면 3초마다, 아니면 30초마다 조회한다. 조건이 바뀌거나 사라지면 타이머를 지운다
watch([() => props.open, streaming], ([open, live], _, onCleanup) => {
  const first = setTimeout(poll, 0);
  const timer = setInterval(poll, open && !live ? POLL_OPEN : POLL_CLOSED);
  document.addEventListener('visibilitychange', poll);
  onCleanup(() => { clearTimeout(first); clearInterval(timer); document.removeEventListener('visibilitychange', poll); });
}, { immediate: true });

// 창이 열려 있는 동안만 실시간 연결(SSE)을 쓴다. 닫히거나 사라지면 연결을 끊는다
watch(() => props.open, (open, _, onCleanup) => {
  if (!open || typeof EventSource === 'undefined') return;
  const source = new EventSource(`${api.defaults.baseURL}/lounge/stream`);
  source.addEventListener('messages', event => {
    try {
      const data = JSON.parse(event.data);
      streamVersion++;
      epoch = data.epoch;
      take(data.messages, true);
      emit('online', data.online);
      if (Array.isArray(data.participants)) participants.value = data.participants;
      ready.value = true;
      streaming.value = true;
    } catch { streaming.value = false; }
  });
  // 새 글은 그 글 하나만 온다. 목록 번호(epoch)가 바뀌었으면 지워진 글이 있으니 처음부터 다시 받는다
  source.addEventListener('message', event => {
    try {
      const data = JSON.parse(event.data);
      if (epoch !== null && data.epoch !== epoch) { epoch = null; poll(); return; }
      if (data.message) take([data.message], false);
    } catch { /* 다음 조회가 메운다 */ }
  });
  // 입장과 퇴장은 참여자 목록만 온다
  source.addEventListener('presence', event => {
    try {
      const data = JSON.parse(event.data);
      emit('online', data.online);
      if (Array.isArray(data.participants)) participants.value = data.participants;
    } catch { /* 무시 */ }
  });
  // 실시간 연결이 가득 찼다: 다시 붙으려 하지 않고 몇 초마다 조회로 바꾼다
  source.addEventListener('full', () => { source.close(); streaming.value = false; });
  source.onerror = () => { streaming.value = false; }; // EventSource reconnects; polling covers the gap.
  onCleanup(() => { source.close(); streaming.value = false; });
}, { immediate: true });

// Site presence stays active while the chat panel is closed.
watch([nickname, identity], (_, __, onCleanup) => {
  let active = true;
  const id = visitorId();
  const beat = () => {
    if (document.hidden) return;
    const sent = account()?.nickname || nickname.value || myNickname();
    api.post('/lounge/presence', { visitorId: id, nickname: sent }, { headers: membershipHeaders(), timeout: 20000 })
      .then(({ data }) => { if (active) { participants.value = data.participants; selfId.value = data.self; } })
      .catch(err => {
        if (!active || err.response?.status !== 409) return;
        // 자동으로 지은 손님 이름이 겹쳤으면 새 이름을 지어 다시 들어간다(같은 이름으로 계속 보내지 않는다)
        if (!account() && isAutoNickname(sent) && rerolls < 3) {
          rerolls += 1;
          nickname.value = rerollNickname();
          return;
        }
        error.value = '닉네임이 중복됩니다. 다른 닉네임을 정해 주세요.';
      });
  };
  beat();
  const timer = setInterval(beat, 30000);
  document.addEventListener('visibilitychange', beat);
  onCleanup(() => {
    active = false; clearInterval(timer); document.removeEventListener('visibilitychange', beat);
    // Expire on the server so closing one tab does not remove another active tab.
  });
}, { immediate: true });

// 맨 아래를 보고 있을 때만 새 글을 따라 내려간다
// 위로 올려 읽는 중에 새 글이 오면 '새 메시지' 버튼에 개수를 띄운다
// flush: 'post' — 새 글이 화면에 그려진 뒤에 높이를 잰다
let seenCount = 0;
watch([messages, pending, () => props.open, ready, tab], () => {
  const list = listRef.value;
  const added = messages.value.length - seenCount;
  seenCount = messages.value.length;
  if (props.open && list && stick) list.scrollTop = list.scrollHeight;
  else if (props.open && added > 0) unseen.value += added;
}, { flush: 'post' });
function toBottom() {
  const list = listRef.value;
  stick = true; unseen.value = 0;
  if (list) list.scrollTop = list.scrollHeight;
}
function onScroll(e) {
  const el = e.currentTarget;
  stick = el.scrollHeight - el.scrollTop - el.clientHeight < 40;
  if (stick) unseen.value = 0;
}

// 반응은 먼저 화면에 그리고, 서버가 돌려준 결과로 맞춘다
async function react(message, emoji) {
  const id = visitorId();
  if (!id) return;
  const had = (message.reactions?.[emoji] || []).includes(me);
  messages.value = messages.value.map(m => {
    if (m.id !== message.id) return m;
    const who = m.reactions?.[emoji] || [];
    const next = had ? who.filter(v => v !== me) : [...who, me];
    const reactions = { ...(m.reactions || {}) };
    if (next.length) reactions[emoji] = next; else delete reactions[emoji];
    return { ...m, reactions };
  });
  try {
    const { data } = await api.post(`/lounge/messages/${message.id}/reactions`, { visitorId: id, emoji }, { timeout: 20000 });
    messages.value = messages.value.map(m => m.id === data.id ? { ...m, reactions: data.reactions } : m);
  } catch (err) {
    messages.value = messages.value.map(m => m.id === message.id ? { ...m, reactions: message.reactions } : m);
    error.value = err.response?.data?.error || '반응을 남기지 못했습니다.';
  }
}
// 관리자가 글을 가린다. 확인을 한 번 받고, 실패하면 알려 준다. 다른 사람 화면은 서버가 보내는 새 목록으로 바뀐다
async function removeMessage(message) {
  const token = account()?.token;
  if (!token || removing.value) return;
  if (!window.confirm(`${message.nickname}님의 메시지를 지울까요? 모든 사람의 화면에서 내용이 가려지고 되돌릴 수 없어요.`)) return;
  removing.value = message.id; error.value = '';
  try {
    const { data } = await api.delete(`/lounge/messages/${message.id}`, { headers: { Authorization: `Bearer ${token}` }, timeout: 20000 });
    messages.value = messages.value.map(m => (m.id === data.id ? { ...m, ...data } : m));
  } catch (err) {
    error.value = err.response?.data?.error || '메시지를 지우지 못했어요. 잠시 후 다시 시도해 주세요.';
  } finally { removing.value = 0; }
}
function addEmoji(e) {
  text.value = (text.value + e).slice(0, TEXT_MAX);
  inputRef.value?.focus();
}

// 닉네임 칸이 그려진 뒤에 초점을 옮긴다
async function openNaming() {
  draftName.value = displayName.value;
  naming.value = true;
  await nextTick();
  nameInput.value?.focus();
}

async function saveName() {
  const name = cleanNickname(draftName.value);
  if (!name) return;
  try {
    if (account()) await changeNickname(name);
    else await api.put('/profile', { visitorId: visitorId(), nickname: name });
    saveNickname(name); nickname.value = name; naming.value = false; error.value = '';
  } catch (err) { error.value = err.response?.data?.error || '닉네임을 변경하지 못했습니다.'; }
}

const setPendingStatus = (clientId, status) => {
  pending.value = pending.value.map(m => m.clientId === clientId ? { ...m, status } : m);
};

async function deliver(message) {
  if (inFlight) return;
  inFlight = true;
  sending.value = true;
  error.value = '';
  setPendingStatus(message.clientId, 'sending');
  try {
    const { data } = await api.post('/lounge/messages', {
      visitorId: message.visitorId, nickname: message.nickname, text: message.text, clientId: message.clientId,
    }, { timeout: 90000, headers: membershipHeaders() });
    stick = true;
    take([data], false, false);
  } catch (err) {
    if (!acknowledged.has(message.clientId)) {
      setPendingStatus(message.clientId, 'failed');
      error.value = err.response?.data?.error || '보내지 못했습니다. 잠시 후 다시 시도해 주세요.';
    }
  } finally {
    inFlight = false;
    sending.value = false;
  }
}

function send() {
  const body = text.value.trim(), id = visitorId();
  if (!body || inFlight || !id) return;
  const name = account()?.nickname || nickname.value || myNickname();
  const message = { clientId: crypto.randomUUID(), visitorId: id, visitor: me, nickname: name,
    text: body, at: new Date().toISOString(), status: 'sending' };
  nickname.value = name;
  stick = true;
  pending.value = [...pending.value, message];
  text.value = '';
  deliver(message);
}

async function challenge(person) {
  if (challenging.value || sending.value) return;
  challenging.value = true; error.value = '';
  try {
    const { TOPICS } = await import('../data/topicBank');
    const pool = [...TOPICS.questions];
    for (let i = pool.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [pool[i], pool[j]] = [pool[j], pool[i]]; }
    const { data } = await api.post('/duels', { questionIds: pool.slice(0, 10).map(q => q.id), open: false, title: '채팅 대결' }, { timeout: 90000 });
    room.value = data.code;
    const name = displayName.value || myNickname();
    const message = { clientId: crypto.randomUUID(), visitorId: visitorId(), visitor: me, nickname: name,
      text: `⚔️ ${person.nickname}님, 10문제 대결 신청합니다! /duel/${data.code}`, at: new Date().toISOString(), status: 'sending' };
    pending.value = [...pending.value, message];
    await deliver(message);
  } catch { error.value = '대결 방을 만들지 못했습니다. 잠시 후 다시 시도해 주세요.'; }
  finally { challenging.value = false; }
}

const looks = usePublicLooks(() => [...messages.value.map(m => m.nickname), ...participants.value.map(p => p.nickname)]);

const mineRows = computed(() => participants.value.filter(p => p.id === selfId.value));
const others = computed(() => participants.value.filter(p => p.id !== selfId.value));
const rows = computed(() => layout(messages.value, m => `${m.visitor}:${m.nickname}`));
</script>

<template>
  <section v-if="open" class="lounge" aria-label="채팅">
    <header class="lounge-head">
      <div class="lounge-title">
        <strong>공부방 채팅</strong>
        <span class="lounge-online"><i aria-hidden="true" />{{ online > 0 ? `${online}명 접속 중` : '접속 인원 확인 중' }}</span>
      </div>
      <button type="button" class="lounge-close" aria-label="채팅 닫기" @click="emit('close')">×</button>
    </header>

    <div class="lounge-tabs" role="tablist">
      <button type="button" role="tab" :aria-pressed="tab === 'public'" :aria-selected="tab === 'public'" @click="tab = 'public'">전체 채팅</button>
      <button type="button" role="tab" :aria-pressed="tab === 'direct'" :aria-selected="tab === 'direct'" @click="tab = 'direct'">
        친구, 1:1 대화<span v-if="directUnread > 0" class="lounge-tab-badge">{{ directUnread > 99 ? '99+' : directUnread }}</span>
      </button>
    </div>
    <DirectChat v-if="tab === 'direct'" :key="identity" :participants="participants" :self="selfId" :open-with="directTarget" />
    <template v-else>
      <div class="lounge-participants" aria-label="사이트 접속자">
        <div class="lounge-participants-head">
          <strong>지금 접속 중 <em>{{ participants.length }}</em></strong>
          <RouterLink v-if="room" :to="`/duel/${room}`" @click="emit('close')">내 대결 방 입장 →</RouterLink>
        </div>
        <div class="lounge-people">
          <span v-if="participants.length === 0" class="lounge-people-empty">접속자를 확인하는 중…</span>
          <div v-for="p in mineRows" :key="p.id" class="lounge-person me">
            <Avatar :name="p.nickname" online small :look="looks[p.nickname]" /><span><ProfileName :nickname="p.nickname" /> (나)</span>
          </div>
          <div v-for="person in others" :key="person.id" class="lounge-person">
            <Avatar :name="person.nickname" online small :look="looks[person.nickname]" />
            <span :title="person.nickname"><ProfileName :nickname="person.nickname" /></span>
            <button type="button" :disabled="!selfId || challenging || sending" @click="challenge(person)">대결 신청</button>
          </div>
        </div>
      </div>

      <div class="lounge-list-wrap">
        <div ref="listRef" class="lounge-list" @scroll="onScroll">
          <p v-if="!ready" class="lounge-empty">불러오는 중... 서버가 잠들어 있으면 1~2분 걸립니다</p>
          <p v-if="ready && messages.length === 0" class="lounge-empty"><span aria-hidden="true">👋</span>아직 대화가 없습니다. 첫 인사를 남겨 보세요</p>
          <div v-for="{ m, day, first, last } in rows" :key="m.id" class="lounge-row-wrap">
            <DayDivider v-if="day" :at="m.at" />
            <div :class="`lounge-msg${m.visitor === me ? ' mine' : ''}${first ? ' first' : ''}${last ? ' last' : ''}`">
              <template v-if="m.visitor !== me">
                <Avatar v-if="first" :name="m.nickname" :look="looks[m.nickname]" />
                <span v-else class="chat-avatar-gap" />
              </template>
              <div class="lounge-msg-body">
                <span v-if="m.visitor !== me && first" class="lounge-meta"><ProfileName :nickname="m.nickname" /></span>
                <div class="lounge-line">
                  <span v-if="m.deleted" class="lounge-bubble deleted">관리자가 지운 메시지예요</span>
                  <span v-else class="lounge-bubble"><ChatText :text="m.text" /></span>
                  <time v-if="last" class="lounge-time" :datetime="m.at">{{ clock(m.at) }}</time>
                  <DeleteMessageButton v-if="!m.deleted && canModerate" :nickname="m.nickname" :busy="removing === m.id" @delete="removeMessage(m)" />
                  <ReactionPicker v-if="!m.deleted" @pick="emoji => react(m, emoji)" />
                </div>
                <ReactionChips v-if="!m.deleted" :items="reactionList(m, me)" @toggle="emoji => react(m, emoji)" />
              </div>
            </div>
          </div>
          <div v-for="m in pending" :key="m.clientId" class="lounge-msg mine last pending">
            <div class="lounge-msg-body">
              <div class="lounge-line">
                <span class="lounge-bubble"><ChatText :text="m.text" /></span>
              </div>
              <span :class="`lounge-status${m.status === 'failed' ? ' failed' : ''}`">{{ m.status === 'failed' ? '전송 실패' : '전송 중…' }}
                <button v-if="m.status === 'failed'" type="button" :disabled="sending" @click="deliver(m)">재시도</button>
              </span>
            </div>
          </div>
        </div>
        <button v-if="unseen > 0" type="button" class="lounge-jump" @click="toBottom">새 메시지 {{ unseen }}개 ↓</button>
      </div>

      <p v-if="error" class="lounge-error" role="alert">{{ error }}</p>
      <!-- v-model 대신 :value + @input: 한글을 조합하는 중에도 글과 보내기 버튼이 바로 따라오게 한다 -->
      <form class="lounge-form" @submit.prevent="send">
        <EmojiButton @pick="addEmoji" />
        <input ref="inputRef" :value="text" :maxlength="TEXT_MAX" placeholder="메시지 보내기" aria-label="메시지" @input="text = $event.target.value">
        <button type="submit" class="chat-send" :disabled="sending || !text.trim()" aria-label="보내기"><SendIcon /></button>
      </form>

      <form v-if="naming" class="lounge-name" @submit.prevent="saveName">
        <input ref="nameInput" :value="draftName" :maxlength="NICKNAME_MAX" placeholder="닉네임" aria-label="닉네임" @input="draftName = $event.target.value">
        <button type="submit">저장</button>
        <button type="button" @click="naming = false">취소</button>
      </form>
      <div v-else class="lounge-name">
        <span><template v-if="displayName">닉네임 <b>{{ displayName }}</b></template><template v-else>닉네임은 처음 보낼 때 자동으로 지어집니다.</template></span>
        <button type="button" @click="openNaming">{{ displayName ? '바꾸기' : '직접 정하기' }}</button>
      </div>
    </template>
  </section>
</template>
