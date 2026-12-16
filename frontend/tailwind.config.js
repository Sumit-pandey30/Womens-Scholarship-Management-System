/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#faf5fc',
          100: '#f1e7f6',
          200: '#e5d2ee',
          300: '#d3b1e1',
          400: '#b983ce',
          500: '#9e5ab4',
          600: '#854495',
          700: '#713f8e',
          800: '#5d3474',
          900: '#4d2d5e'
        },
        rose: { 50: '#fff5f7', 100: '#ffe4eb', 500: '#e46c91', 600: '#d44d78' }
      },
      boxShadow: {
        soft: '0 12px 35px rgba(67, 31, 83, .08)',
        card: '0 5px 20px rgba(67, 31, 83, .06)'
      }
    }
  },
  plugins: []
}
