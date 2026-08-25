/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#122033',
        brand: {
          50: '#eff7ff',
          100: '#dceeff',
          200: '#b9ddff',
          300: '#86c4ff',
          400: '#4da3ff',
          500: '#247fe8',
          600: '#1764c2',
          700: '#16509a',
          800: '#17447d',
          900: '#183b68'
        },
        coral: '#ef8354'
      },
      boxShadow: {
        soft: '0 14px 40px rgba(18, 32, 51, 0.08)',
      },
    },
  },
  plugins: [],
}
