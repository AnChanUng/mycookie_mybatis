// Vite는 './foo' 같은 확장자 없는 상대 경로를 알아서 찾아 주지만 Node는 그러지 않는다.
// 검색용 HTML과 사이트맵 스크립트가 src의 데이터 모듈을 그대로 읽을 수 있도록 '.js'를 붙여 다시 시도한다.
//   node --import ./scripts/extensionless-loader.mjs scripts/prerender-seo.mjs
import { register } from 'node:module';

export async function resolve(specifier, context, nextResolve) {
  try {
    return await nextResolve(specifier, context);
  } catch (err) {
    const relative = specifier.startsWith('./') || specifier.startsWith('../');
    if (!relative || /\.(js|mjs|json)$/.test(specifier)) throw err;
    return nextResolve(`${specifier}.js`, context);
  }
}

if (!process.env.EXTENSIONLESS_LOADER_REGISTERED) {
  process.env.EXTENSIONLESS_LOADER_REGISTERED = '1';
  register(import.meta.url, import.meta.url);
}
