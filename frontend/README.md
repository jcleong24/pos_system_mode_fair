# POS frontend

The Next.js frontend calls the Spring Boot API through the `/api` rewrite in `next.config.ts`.

## Structure

- `app/` contains the cashier, menu-management, and receipt routes.
- `components/` contains focused UI components.
- `features/` contains cart, menu, checkout, and receipt state logic.
- `lib/api.ts` is the only HTTP data-access module.
- `lib/types.ts` contains shared API and UI types.

## Run locally

Start PostgreSQL and Spring Boot first. The backend must be available on port `8080`.

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:3000`.

## Manual test

1. Add menu items to the cart.
2. Increase and decrease quantities.
3. Enter enough cash and complete payment.
4. Confirm the receipt shows items, total, cash, and change.
5. Open `/menu` and create, edit, disable, and delete a menu item.
