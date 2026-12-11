import MarkdownIt from 'markdown-it';
import createDOMPurify from 'dompurify';

// 마크다운 글을 안전한 HTML 문자열로 바꾼다(components/Markdown.vue가 쓴다).
// React 때의 react-markdown + remark-gfm + rehype-raw + rehype-sanitize 조합과 같은 결과를 내도록 맞췄다:
// - 줄바꿈 하나는 <br>로 바꾸지 않는다(문단 사이는 빈 줄)
// - gfm: 표, 취소선(~~글~~), http(s):// 로 시작하는 주소 자동 링크
// - 글 안의 HTML 태그는 그대로 살리되, 허용 목록(깃허브 수준)에 없는 태그와 속성(style, class, on* 등)은 지운다
// - 링크는 원본처럼 같은 탭에서 연다(target을 붙이지 않는다)

function build({ gfm, skipHtml }) {
  const md = new MarkdownIt({ html: true, breaks: false, linkify: gfm, typographer: false });
  if (gfm) md.linkify.set({ fuzzyLink: false, fuzzyEmail: false, fuzzyIP: false });
  else md.disable(['table', 'strikethrough']);
  // skipHtml: 글 안의 HTML 태그를 글자로 보여 주지 않고 버린다(react-markdown의 skipHtml)
  if (skipHtml) {
    md.renderer.rules.html_block = () => '';
    md.renderer.rules.html_inline = () => '';
  }
  return md;
}

const parsers = new Map();
function parser(gfm, skipHtml) {
  const key = `${gfm}:${skipHtml}`;
  if (!parsers.has(key)) parsers.set(key, build({ gfm, skipHtml }));
  return parsers.get(key);
}

const ALLOWED_TAGS = [
  'a', 'b', 'blockquote', 'br', 'code', 'dd', 'del', 'details', 'div', 'dl', 'dt', 'em',
  'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'hr', 'i', 'img', 'input', 'ins', 'kbd', 'li', 'ol', 'p', 'picture', 'pre',
  'q', 'rp', 'rt', 'ruby', 's', 'samp', 'section', 'source', 'span', 'strike', 'strong', 'sub', 'summary', 'sup',
  'table', 'tbody', 'td', 'tfoot', 'th', 'thead', 'tr', 'tt', 'ul', 'var',
];
const ALLOWED_ATTR = [
  'href', 'src', 'srcset', 'alt', 'title', 'align', 'width', 'height', 'colspan', 'rowspan', 'open', 'start',
  'type', 'checked', 'disabled', 'class', 'lang', 'dir', 'cite', 'datetime',
];

// 다른 곳에서 쓰는 DOMPurify에 영향을 주지 않게 전용 인스턴스를 만든다(브라우저가 아니면 만들지 않는다)
let purifier = null;
function sanitizer() {
  if (purifier || typeof window === 'undefined') return purifier;
  purifier = createDOMPurify(window);
  purifier.addHook('uponSanitizeAttribute', (node, data) => {
    // class는 코드 블록의 언어 표시(language-java)만 남긴다
    if (data.attrName === 'class') {
      const kept = node.nodeName === 'CODE' ? data.attrValue.split(/\s+/).filter(name => /^language-[\w+#.-]+$/.test(name)) : [];
      if (kept.length) data.attrValue = kept.join(' '); else data.keepAttr = false;
    }
    // 글 안에 직접 쓴 <input>은 체크 상자만 허용한다
    if (data.attrName === 'type' && node.nodeName === 'INPUT' && data.attrValue !== 'checkbox') data.keepAttr = false;
  });
  purifier.addHook('afterSanitizeAttributes', node => {
    if (node.nodeName === 'INPUT') {
      if (node.getAttribute('type') !== 'checkbox') node.remove();
      else node.setAttribute('disabled', '');
    }
  });
  return purifier;
}

// markdown-it은 표의 정렬을 style="text-align:…"로 쓴다. style은 지우므로 align 속성으로 바꿔 둔다
const alignToAttr = html => html.replace(/<(t[dh]) style="text-align:(left|center|right)"/g, '<$1 align="$2"');

/**
 * 마크다운 → 안전한 HTML 문자열.
 * @param {string} source 마크다운 글
 * @param {{ inline?: boolean, gfm?: boolean, skipHtml?: boolean }} [options]
 *   inline: 문단(<p>)으로 감싸지 않고 굵게, 코드, 링크 같은 글자 꾸밈만 바꾼다
 *   gfm: 표, 취소선, 주소 자동 링크(기본 켬). skipHtml: 글 안의 HTML 태그를 버린다(기본 끔)
 */
export function renderMarkdown(source, { inline = false, gfm = true, skipHtml = false } = {}) {
  const text = source == null ? '' : String(source);
  const md = parser(gfm, skipHtml);
  const html = alignToAttr(inline ? md.renderInline(text) : md.render(text));
  const clean = sanitizer();
  // 브라우저 밖(검사 스크립트)에서는 정리할 수 없으므로 빈 글을 돌려준다. 정리하지 않은 HTML은 내보내지 않는다
  return clean ? clean.sanitize(html, { ALLOWED_TAGS, ALLOWED_ATTR, ALLOW_DATA_ATTR: false, ALLOW_ARIA_ATTR: false }) : '';
}
