# Smart Dining: Campus Dining Order Management

A Java desktop prototype that connects the three sides of a campus dining order (customer ordering, kitchen processing and a pickup status board) through one central order manager, so every screen updates the moment an order changes.

*Team project for a Mission College course, Spring 2026. My role: wrote all of the code, including the GUIs and the application logic (ordering, payments, order management and status updates).*

![Menu and cart](docs/screenshots/menu.png)

## Features

- **Customer ordering flow:** choose student or guest, browse the menu by category (burgers, tacos, drinks), adjust quantities, review the cart and get a receipt.
- **Meal-plan and card payments:** students pay from a meal-plan balance. If the balance is short, the app deducts what's available and charges the remainder to a credit card.
- **Kitchen order queue:** back-of-house view of active orders with order time and estimated ready time; staff mark orders ready and picked up.
- **Live pickup status board:** a dining-hall display that moves order numbers from *Preparing* to *Ready for Pickup* in real time.
- **Event-driven updates:** an observer-style `OrderManager` notifies all three windows whenever an order is added or its status changes.

| Kitchen order queue | Live pickup status board |
|---|---|
| ![Kitchen queue](docs/screenshots/kitchen-queue.png) | ![Live status](docs/screenshots/live-status.png) |

*Screenshots use sample orders.*

## Design

The project focuses on object-oriented design:

- `MenuItem` (abstract) → `FoodItem`, `DrinkItem`
- `Payment` (abstract) → `MealPlanPayment`, `CreditCardPayment`
- `Order` holds cart items, status, pickup number, payment split and receipt generation
- `OrderManager` is the single source of truth for active orders and notifies registered listeners
- Swing GUIs: `CartGUI` (customer), `KitchenGUI` (kitchen), `LiveStatusScreen` (status board), plus reusable `RoundedButton` / `RoundedPanel` components

## Tech stack

Java 17 · Swing · Maven project layout

## Run locally

This is a desktop application, so there is no online demo. You need JDK 17 or newer.

```bash
git clone https://github.com/chiungyun-chang/smartDining.git
cd smartDining

javac -d out src/main/java/smartDining/*.java
java -cp out smartDining.MainApp
```

Run the commands from the repository root so the app can find the `images/` folder. Three windows open: the customer ordering screen, the kitchen queue and the live status board.
