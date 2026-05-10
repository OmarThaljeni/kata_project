/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{html,ts}",
  ],
  theme: {
    extend: {
      // C'est ICI qu'on définit 'primary'
      colors: {
        primary: '#2563EB', // Un bleu standard (Blue 600)
        secondary: '#64748B',
        accent: '#F59E0B',
        danger: '#EF4444',
        success: '#10B981',
      }
    },
  },
  plugins: [],
}