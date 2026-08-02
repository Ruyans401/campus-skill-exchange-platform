/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#eef4ff',
          100: '#dbe6fe',
          200: '#bdd0fe',
          300: '#8fb0fd',
          400: '#5a86fa',
          500: '#3563f5',
          600: '#2444ea',
          700: '#1d33d6',
          800: '#1e2bad',
          900: '#1e2a89',
        },
      },
      fontFamily: {
        sans: ['Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
