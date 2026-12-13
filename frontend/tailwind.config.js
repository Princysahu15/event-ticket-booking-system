/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        ink: "#101827",
        muted: "#64748b",
        brand: "#6757e8",
        canvas: "#f5f6fb"
      },
      boxShadow: {
        soft: "0 16px 45px rgba(16, 24, 39, .08)"
      }
    }
  },
  plugins: []
};