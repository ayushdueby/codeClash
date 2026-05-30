/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        mono: ['JetBrains Mono', 'Fira Code', 'Consolas', 'monospace'],
      },
      colors: {
        // VSCode-dark palette
        bg:      '#1e1e1e',
        surface: '#252526',
        panel:   '#2d2d30',
        border:  '#3e3e42',
        accent:  '#0078d4',
        green:   '#4ec9b0',
        yellow:  '#dcdcaa',
        red:     '#f44747',
        muted:   '#858585',
      },
    },
  },
  plugins: [],
}
