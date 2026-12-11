<script setup>
import './HomeFieldArt.css';
// 첫 화면 "분야별로 골라 풀기" 카드 그림. 보자마자 어떤 분야인지 알 수 있게 분야마다 장면 하나를 그린다
// (웹 개발은 브라우저 창, 전공필기는 OMR 답안지, 면접은 화상 면접 화면처럼).
// 색은 카드의 --tone 값과 테마 변수만 쓰므로 어두운 테마에서도 그대로 어울린다(Main.css의 .fa-*)
// Vue: 원본은 장면마다 작은 컴포넌트(Web, Exam …)였지만, 여기서는 svg 하나 안에서 name으로 장면을 고른다
defineProps({ name: { type: String, default: '' } });

const W = 160, H = 112;
const NAMES = ['web', 'exam', 'interview', 'ai', 'aptitude', 'cert', 'news'];

// 전공필기: 줄마다 칠한 답
const EXAM_ROWS = [1, 3, 0, 2, 1];

// AI: 층마다 x 좌표와 점들의 y 좌표
const AI_LAYERS = [[30, [28, 56, 84]], [80, [18, 42, 66, 90]], [130, [40, 72]]];
const AI_LINES = [];
for (let l = 0; l < AI_LAYERS.length - 1; l++) {
  const [x1, ys1] = AI_LAYERS[l], [x2, ys2] = AI_LAYERS[l + 1];
  ys1.forEach(y1 => ys2.forEach(y2 => AI_LINES.push({ key: `${l}-${y1}-${y2}`, x1, y1, x2, y2 })));
}
const AI_DOTS = AI_LAYERS.flatMap(([x, ys]) => ys.map(y => ({
  key: `${x}-${y}`, x, y, on: (x === 30 && y === 56) || (x === 80 && y === 42) || (x === 130 && y === 40),
})));

// 인적성: 수열 카드
const APT_CARDS = ['2', '4', '8', '?'];
</script>

<template>
  <svg v-if="NAMES.includes(name)" class="fa" :viewBox="`0 0 ${W} ${H}`" aria-hidden="true" focusable="false">
    <template v-if="name === 'web'">
      <rect class="fa-paper fa-edge" x="6" y="8" width="148" height="96" rx="10" />
      <path class="fa-soft" d="M6 18a10 10 0 0 1 10-10h128a10 10 0 0 1 10 10v8H6z" />
      <circle class="fa-tone" cx="17" cy="17" r="3" /><circle class="fa-mid" cx="27" cy="17" r="3" /><circle class="fa-mid" cx="37" cy="17" r="3" />
      <rect class="fa-paper" x="48" y="12" width="96" height="10" rx="5" />
      <text class="fa-mono fa-dim" x="54" y="20" font-size="7">https://mycookie.dev</text>
      <text class="fa-mono fa-ink" x="16" y="42" font-size="9"><tspan class="fa-tone-text">GET</tspan> /api/users</text>
      <rect class="fa-ok" x="104" y="34" width="38" height="12" rx="6" />
      <text class="fa-mono fa-ok-text" x="110" y="43" font-size="8">200 OK</text>
      <rect class="fa-line-fill" x="16" y="54" width="92" height="5" rx="2.5" />
      <rect class="fa-line-fill" x="16" y="64" width="70" height="5" rx="2.5" />
      <rect class="fa-soft" x="16" y="76" width="56" height="18" rx="5" />
      <text class="fa-mono fa-tone-text" x="22" y="88" font-size="8">&lt;form&gt;</text>
      <rect class="fa-tone" x="80" y="76" width="40" height="18" rx="5" />
      <text class="fa-mono fa-on-tone" x="88" y="88" font-size="8">submit</text>
    </template>

    <template v-else-if="name === 'exam'">
      <rect class="fa-paper fa-edge" x="24" y="6" width="112" height="100" rx="8" />
      <rect class="fa-soft" x="24" y="6" width="112" height="18" rx="8" />
      <rect class="fa-soft" x="24" y="16" width="112" height="8" />
      <text class="fa-mono fa-tone-text" x="34" y="19" font-size="8">OS  NW  DB</text>
      <text class="fa-dim" x="104" y="19" font-size="7">답안지</text>
      <g v-for="(pick, r) in EXAM_ROWS" :key="r">
        <text class="fa-mono fa-dim" x="34" :y="39 + r * 15" font-size="8">{{ r + 1 }}</text>
        <ellipse v-for="c in [0, 1, 2, 3]" :key="c" :class="c === pick ? 'fa-tone' : 'fa-ring'" :cx="56 + c * 18" :cy="36 + r * 15" rx="6" ry="4.5" />
      </g>
    </template>

    <template v-else-if="name === 'interview'">
      <rect class="fa-ink-fill" x="8" y="10" width="112" height="84" rx="10" />
      <circle class="fa-skin" cx="64" cy="46" r="13" />
      <path class="fa-tone" d="M38 94c2-16 12-24 26-24s24 8 26 24z" />
      <circle class="fa-rec" cx="22" cy="23" r="3.5" />
      <text class="fa-mono fa-on-ink" x="29" y="26" font-size="8">REC 01:24</text>
      <rect class="fa-paper fa-edge" x="92" y="60" width="62" height="34" rx="10" />
      <path class="fa-paper" d="M100 92l-6 10 14-8z" />
      <text class="fa-tone-text" x="100" y="75" font-size="8" font-weight="700">Q. 자기소개</text>
      <rect class="fa-line-fill" x="100" y="81" width="44" height="4" rx="2" />
    </template>

    <template v-else-if="name === 'ai'">
      <line v-for="l in AI_LINES" :key="l.key" class="fa-wire" :x1="l.x1" :y1="l.y1" :x2="l.x2" :y2="l.y2" />
      <line class="fa-wire-on" x1="30" y1="56" x2="80" y2="42" /><line class="fa-wire-on" x1="80" y1="42" x2="130" y2="40" />
      <circle v-for="d in AI_DOTS" :key="d.key" :class="d.on ? 'fa-tone' : 'fa-paper fa-edge'" :cx="d.x" :cy="d.y" r="7" />
      <text class="fa-mono fa-tone-text" x="112" y="104" font-size="8">0.97</text>
    </template>

    <template v-else-if="name === 'aptitude'">
      <g v-for="(n, i) in APT_CARDS" :key="i">
        <rect :class="i === 3 ? 'fa-tone' : 'fa-paper fa-edge'" :x="14 + i * 34" y="16" width="28" height="34" rx="7" />
        <text :class="i === 3 ? 'fa-on-tone' : 'fa-ink'" :x="28 + i * 34" y="39" font-size="15" font-weight="800" text-anchor="middle">{{ n }}</text>
      </g>
      <circle class="fa-soft fa-edge-tone" cx="30" cy="80" r="11" />
      <rect class="fa-soft fa-edge-tone" x="54" y="69" width="22" height="22" rx="3" />
      <path class="fa-soft fa-edge-tone" d="M100 69l12 22H88z" />
      <rect class="fa-ring-dash" x="122" y="69" width="24" height="22" rx="5" />
      <text class="fa-tone-text" x="134" y="85" font-size="12" font-weight="800" text-anchor="middle">?</text>
    </template>

    <template v-else-if="name === 'cert'">
      <rect class="fa-paper fa-edge" x="14" y="12" width="118" height="84" rx="6" />
      <rect class="fa-ring" x="20" y="18" width="106" height="72" rx="4" />
      <text class="fa-ink" x="73" y="36" font-size="9" font-weight="800" text-anchor="middle">자격증</text>
      <rect class="fa-line-fill" x="38" y="44" width="70" height="4" rx="2" />
      <rect class="fa-line-fill" x="46" y="53" width="54" height="4" rx="2" />
      <rect class="fa-line-fill" x="30" y="76" width="34" height="3" rx="1.5" />
      <path class="fa-tone" d="M118 78l-6 26 10-6 8 6-2-26z" />
      <circle class="fa-tone" cx="122" cy="74" r="15" />
      <circle class="fa-ring-on" cx="122" cy="74" r="10" />
      <path class="fa-check" d="M116 74l4 4 7-8" />
    </template>

    <template v-else>
      <rect class="fa-paper fa-edge" x="10" y="10" width="140" height="92" rx="10" />
      <rect class="fa-tone" x="20" y="20" width="30" height="12" rx="6" />
      <text class="fa-on-tone" x="27" y="29" font-size="7" font-weight="800">NEW</text>
      <text class="fa-dim" x="56" y="29" font-size="7">기술블로그</text>
      <rect class="fa-ink-fill-soft" x="20" y="40" width="80" height="7" rx="3.5" />
      <rect class="fa-ink-fill-soft" x="20" y="52" width="62" height="7" rx="3.5" />
      <rect class="fa-line-fill" x="20" y="68" width="76" height="4" rx="2" />
      <rect class="fa-line-fill" x="20" y="77" width="68" height="4" rx="2" />
      <rect class="fa-line-fill" x="20" y="86" width="50" height="4" rx="2" />
      <rect class="fa-soft" x="106" y="40" width="34" height="50" rx="6" />
      <path class="fa-mid" d="M110 84l9-14 7 9 4-5 6 10z" />
      <circle class="fa-mid" cx="130" cy="52" r="4" />
    </template>
  </svg>
</template>
