# Price Watchdog (Frontend)

A React app for tracking products you want to buy and the price you're willing to pay for them.

## Features
- Add products with a name, current price, optional target price, and product URL
- Remove tracked products
- Cards are highlighted when the current price is at or below your target price

Products currently come from `src/data/mockData.js` and live in component state, so changes reset on refresh until the backend is in place.

## Tech Stack
- React 19 + Vite
- React Router

## Getting Started
```bash
npm install
npm run dev      # start dev server
npm run build    # production build
npm run lint     # run ESLint
```

## Project Structure
```
src/
  components/   # Navbar, Footer, Home, About, Dashboard, ProductList, ProductCard
  data/         # mock product data
  styling/      # per-component CSS
```
