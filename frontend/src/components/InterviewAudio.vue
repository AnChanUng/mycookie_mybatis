<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
import api from '../api';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import { InterviewRecorder, toWav } from '../interviewAudio';

// saveRecording(questionId, recording)은 원본처럼 함수 prop으로 받는다. onBusyChange는 @busy-change 이벤트로 바꿨다
const props = defineProps({
  questionId: { type: [String, Number], default: undefined },
  recording: { type: Object, default: undefined },
  saveRecording: { type: Function, required: true },
  gradingDisabled: { type: Boolean, default: false },
  gradingHint: { type: String, default: '' },
  studio: { type: Boolean, default: false },
});
const emit = defineEmits(['busy-change']);

const phase = ref('idle');
const seconds = ref(0);
const error = ref('');
const availability = ref('checking');
const url = ref('');
// 로그인 여부. 로그인, 로그아웃을 따라간다
const token = useAccountToken();
let recorder = null;
let controller = null;
let live = true;
const statusController = new AbortController();

const busy = computed(() => phase.value !== 'idle');
watch(busy, value => emit('busy-change', value), { immediate: true });

onMounted(() => {
  api.get('/interview-ai/status', { timeout: 90000, signal: statusController.signal })
    .then(({ data }) => { availability.value = data.available ? 'ready' : 'unconfigured'; })
    .catch(() => { if (!statusController.signal.aborted) availability.value = 'unreachable'; });
});
// 화면을 떠나면 마이크를 놓고(권한 창이 떠 있는 중이어도) 진행 중인 요청을 끊는다
onUnmounted(() => { live = false; statusController.abort(); recorder?.dispose(); controller?.abort(); });

watch(() => props.recording?.blob, (blob, _old, onCleanup) => {
  if (!blob) return;
  const objectUrl = URL.createObjectURL(blob); url.value = objectUrl;
  onCleanup(() => URL.revokeObjectURL(objectUrl));
}, { immediate: true });

const update = patch => props.saveRecording(props.questionId, { ...props.recording, ...patch });

async function start() {
  if (busy.value) return;
  error.value = ''; seconds.value = 0; phase.value = 'permission';
  const session = new InterviewRecorder({
    onReady: () => { if (live) phase.value = 'recording'; },
    onTime: value => { if (live) seconds.value = value; },
    onComplete: blob => {
      if (!live) return;
      if (blob.size) props.saveRecording(props.questionId, { blob, transcript: '', transcribed: false, result: null });
      else error.value = '녹음 내용이 없습니다. 마이크를 확인해 주세요.';
      phase.value = 'idle';
    },
    onError: e => { if (live) { error.value = e.message; phase.value = 'idle'; } },
  });
  recorder = session;
  try { await session.start(); }
  catch (e) {
    if (live && recorder === session && !session.disposed) {
      error.value = e.name === 'NotAllowedError' ? '마이크 권한이 거부되었습니다. 브라우저 사이트 설정에서 마이크를 허용해 주세요.' : e.name === 'NotFoundError' ? '마이크를 찾지 못했습니다.' : e.message;
      phase.value = 'idle';
    }
  }
}
function cancelPermission() { recorder?.dispose(); phase.value = 'idle'; }
function stop() { phase.value = 'stopping'; recorder?.stop(); }

async function request(mode) {
  if (busy.value || (mode === 'grading' && props.gradingDisabled)) return;
  const user = account();
  if (!user) { error.value = 'AI 음성 인식과 채점은 로그인 후 사용할 수 있습니다.'; return; }
  error.value = ''; phase.value = mode; controller = new AbortController();
  const options = { timeout: 120000, signal: controller.signal, headers: { Authorization: `Bearer ${user.token}` } };
  try {
    if (mode === 'transcribing') {
      const wav = await toWav(props.recording.blob);
      if (!live) return;
      const form = new FormData(); form.append('audio', wav, 'answer.wav');
      const { data } = await api.post('/interview-ai/transcribe', form, options);
      if (live) update({ transcript: data.transcript, transcribed: true, result: null });
    } else {
      const { data } = await api.post('/interview-ai/grade', { questionId: props.questionId, transcript: props.recording.transcript }, options);
      if (live) update({ result: data });
    }
  } catch (e) {
    if (live) error.value = e.response?.data?.error || (e.response?.status === 404 ? 'AI 기능의 서버 배포를 기다리고 있습니다. 녹음은 내려받아 보관할 수 있습니다.' : e.message === 'Network Error' ? '서버에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요.' : e.message);
  } finally { if (live) phase.value = 'idle'; }
}

const aiDisabled = computed(() => busy.value || !token.value || availability.value === 'unconfigured');
const result = computed(() => props.recording?.result);
const extension = computed(() => {
  const type = props.recording?.blob?.type;
  return type?.includes('mp4') ? 'm4a' : type?.includes('ogg') ? 'ogg' : 'webm';
});
const clock = computed(() => `${String(Math.floor(seconds.value / 60)).padStart(2, '0')}:${String(seconds.value % 60).padStart(2, '0')}`);
const phaseText = computed(() => ({
  recording: `녹음 중 ${seconds.value}초 / 180초`,
  permission: '마이크 권한 확인 중…',
  stopping: '녹음 정리 중…',
  transcribing: '음성 인식 중…',
  grading: '채점 중…',
})[phase.value] || '');
const RESULT_PARTS = [['점수 근거', 'feedback'], ['잘한 점', 'strengths'], ['보완할 점', 'improvements'], ['개선 답변 예시', 'example']];
</script>

<template>
  <section :class="['interview-audio', { 'audio-studio': studio }]" :data-phase="phase" aria-label="음성 답변 연습">
    <div v-if="studio" class="audio-studio-heading">
      <div>
        <span class="audio-studio-label">음성 연습</span>
        <h3>{{ phase === 'recording' ? '편하게 말씀해 주세요' : recording?.blob ? '내 답변을 다시 들어 보세요' : '내 목소리로 답해 보세요' }}</h3>
        <p>{{ phase === 'recording' ? '결론을 먼저, 경험과 근거를 이어서 말씀해 주세요.' : '생각이 정리되면 녹음을 시작하세요. 최대 3분까지 담을 수 있어요.' }}</p>
      </div>
      <div class="audio-studio-clock" :aria-label="`녹음 시간 ${seconds}초`"><span class="audio-state-dot" /><span>{{ clock }}</span><small>/ 03:00</small></div>
    </div>
    <div class="practice-actions">
      <button v-if="!studio || phase !== 'recording'" type="button" :class="studio ? 'exam-btn audio-record-start' : 'exam-btn sm'" :disabled="busy" data-usage-action="record_start" @click="start">
        <svg v-if="studio" aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="9" y="2" width="6" height="12" rx="3" /><path d="M5 10v2a7 7 0 0 0 14 0v-2M12 19v3M8 22h8" /></svg>{{ recording?.blob ? '다시 녹음' : '녹음 시작' }}
      </button>
      <button v-if="phase === 'permission'" type="button" class="exam-btn sm" @click="cancelPermission">요청 취소</button>
      <button v-if="phase === 'recording'" type="button" :class="studio ? 'exam-btn audio-record-stop' : 'exam-btn sm'" data-usage-action="record_stop" @click="stop">녹음 종료</button>
      <span aria-live="polite">{{ phaseText }}</span>
    </div>
    <div v-if="recording?.blob && url" class="audio-playback"><audio controls :src="url" aria-label="내 답변 다시 듣기" /><a :href="url" :download="`${questionId}.${extension}`">녹음 다운로드</a></div>
    <p v-if="!token" class="audio-hint">녹음과 재생은 바로 이용할 수 있습니다. {{ gradingDisabled ? 'AI 음성 인식은' : 'AI 인식, 채점은' }} 로그인해 주세요.</p>
    <p v-if="availability === 'unreachable'" class="audio-hint">AI 서버 상태를 확인하지 못했습니다. 녹음 후 다시 요청할 수 있습니다.</p>
    <button v-if="recording?.blob" type="button" class="exam-btn sm" :disabled="aiDisabled" @click="request('transcribing')">녹음 내용 인식</button>
    <template v-if="recording?.transcribed">
      <label class="practice-label" for="audio-transcript">{{ studio && gradingDisabled ? '인식된 답변, 잘못 들린 부분을 수정해 보세요' : '인식된 답변, 잘못 들린 부분을 수정한 뒤 채점하세요' }}</label>
      <textarea id="audio-transcript" rows="5" maxlength="12000" :disabled="busy" :value="recording.transcript" @input="update({ transcript: $event.target.value, result: null })" />
      <button v-if="!(studio && gradingDisabled)" type="button" class="exam-btn sm" :disabled="aiDisabled || gradingDisabled || !recording.transcript.trim()" @click="request('grading')">확인한 답변으로 채점</button>
    </template>
    <p v-if="gradingDisabled && gradingHint" class="audio-hint">{{ gradingHint }}</p>
    <p v-if="gradingDisabled && !gradingHint && !studio" class="audio-hint">저장된 버전에서는 녹음, 재생, 음성 인식을 사용할 수 있습니다. AI 채점은 최신 답변 기준이므로 최신 버전에서 이용하세요.</p>
    <p v-if="error" role="alert" class="audio-error">{{ error }}</p>
    <section v-if="result" class="audio-result" aria-label="음성 답변 채점 결과">
      <h3>연습 점수 {{ result.total }} / 100</h3>
      <ul><li>핵심 내용 {{ result.relevance }}/40</li><li>정확성 {{ result.accuracy }}/30</li><li>구성 {{ result.structure }}/20</li><li>명료성 {{ result.clarity }}/10</li></ul>
      <div v-for="[label, key] in RESULT_PARTS" :key="key"><h4>{{ label }}</h4><p>{{ result[key] }}</p></div>
    </section>
  </section>
</template>
