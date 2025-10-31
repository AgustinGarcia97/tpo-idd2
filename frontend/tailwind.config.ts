import type { Config } from 'tailwindcss'

export default {
  content: [
    './index.html',
    './src/**/*.{ts,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          primary: 'var(--brand-primary, #0ea5e9)',
          foreground: 'var(--brand-foreground, #ffffff)'
        },
        surface: 'var(--surface, #0b1220)',
        card: 'var(--card, #111827)'
      },
      boxShadow: {
        card: '0 8px 24px rgba(0,0,0,0.12)'
      },
      borderRadius: {
        xl: '16px'
      }
    }
  },
  plugins: [],
} satisfies Config


