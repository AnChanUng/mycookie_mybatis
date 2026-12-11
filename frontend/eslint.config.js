import js from '@eslint/js'
import globals from 'globals'
import pluginVue from 'eslint-plugin-vue'
import { defineConfig, globalIgnores } from 'eslint/config'

export default defineConfig([
  globalIgnores(['dist']),
  js.configs.recommended,
  ...pluginVue.configs['flat/essential'],
  {
    files: ['**/*.{js,mjs,vue}'],
    languageOptions: {
      ecmaVersion: 'latest',
      sourceType: 'module',
      globals: globals.browser,
    },
    rules: {
      'no-unused-vars': ['error', { varsIgnorePattern: '^[A-Z_]' }],
      'vue/multi-word-component-names': 'off',
    },
  },
  {
    // 빌드 설정과 검사 스크립트는 Node에서 돈다
    files: ['*.config.js', 'scripts/**/*.mjs', 'generate-data.js'],
    languageOptions: { globals: globals.node },
  },
])
