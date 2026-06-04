# Supermarket Checkout System

> **CentraleSupélec — Software Engineering Project 2026**
> **Author: Jennifer Farah**

A Java 17 command-line application that simulates a complete supermarket checkout system: item billing, quantity-based pricing, per-category discounts, customer subscription plans, bank-card POS/TAS transactions, home delivery with time slots, real-time inventory management, and low-stock observer notifications.

---

## Quick start

```bash
# Prerequisites: Java 17+ and Maven 3.x
java -version
mvn -version

# Build and launch
mvn exec:java
```

At launch, `my_supermarket.ini` is loaded silently. It calls `setup` (which creates the default catalogue, manager, cashier, and customer), then extends the catalogue with Bakery, DryGoods, and extra Meat/Dairy/Fruit items.

Default accounts after startup:

| Role     | Username    | Password    | Test card           | PIN    |
|----------|-------------|-------------|---------------------|--------|
| Manager  | `ceo`       | `123456789` | —                   | —      |
| Cashier  | `cashier1`  | `pass`      | —                   | —      |
| Customer | `customer1` | `pass`      | `4000000000000001`  | `0000` |

---

## Run the test suite

```bash
mvn clean test
```

**306 JUnit 5 tests** — 16 test classes, 0 failures. Each class carries a `@DisplayName` identifying the author and concern tested.

After the run, open the JaCoCo coverage report:

```bash
open target/site/jacoco/index.html
```

Coverage: **89 % instructions — 72 % branches** (89/72 % is strong for a project of this scale; the gaps are explained in the report).

---

## Run the scenario files

Start the application, then type any of these at the `>>` prompt (no login required):

```
runTest testScenario1.txt
runTest testScenario2.txt
runTest testScenario3.txt
runTest testScenario4.txt
runTest testScenario5.txt
runTest testScenario6.txt
```

| Scenario file         | Customers used                          | Main focus |
|-----------------------|-----------------------------------------|------------|
| `testScenario1.txt`   | Sophie Marchand, Hugo Garnier           | Full checkout lifecycle; Prime and Platinum plans; delivery; failed-payment retry |
| `testScenario2.txt`   | Maxime Leroy, Camille Bernard, Noah Petit | R10 delivery slots; peak +20%; eco −10%; vehicle-capacity booking |
| `testScenario3.txt`   | customer1 (default)                     | R9 Observer alerts; configurable thresholds; perishable vs non-perishable distinction |
| `testScenario4.txt`   | customer1 (default)                     | R3 bulk pricing stacking with category discounts; R6b dynamic "Spices" category |
| `testScenario5.txt`   | customer1, Emma Rousseau                | POS/TAS card flows; wrong PIN; foreign card; real insufficient funds; receipt preference |
| `testScenario6.txt`   | Antoine Moreau                          | R5b custom "silver" plan; defensive validation; all invalid inputs rejected cleanly |

---

## CLI command reference

### Available to all users (no login required)

| Command | Description |
|---------|-------------|
| `help` | List all commands |
| `runTest <file>` | Execute a scenario file line by line; `#` lines are comments |
| `listDeliverySlots` | Show available 2-hour delivery windows and remaining vehicle capacity |

### Authentication

| Command | Description |
|---------|-------------|
| `login <username> <password>` | Log in as any registered user |
| `logout` | Log out the current user |

### Manager commands

| Command | Description |
|---------|-------------|
| `setup` | Reset and reload the default configuration |
| `registerCashier <firstName> <lastName> <username> <password>` | Add a cashier |
| `registerCustomer <firstName> <lastName> <username> <address> <password>` | Add a customer; auto-generates a test bank card |
| `addItem <name> <category> <price> <weight> <stock>` | Add an item; unknown categories are created on the fly (R6b) |
| `restock <itemName> <quantity>` | Replenish stock |
| `setCategoryDiscount <category> <pct>` | Apply a category-level pricing policy (R6) |
| `setLowStockThreshold <itemName> <threshold>` | Configure perishable alert threshold (R9) |
| `definePlan <name> <fee> <itemPct> <minBill> <deliveryPct>` | Create or replace a discount plan without changing code (R5b) |
| `setTestCardBalance <cardNumber> <amount>` | Set a card balance for reproducible insufficient-funds tests |
| `showInventory` | Display stock levels and `[LOW]` markers |
| `showRevenue` | Display total revenue (sales + subscription fees) |

### Customer commands

| Command | Description |
|---------|-------------|
| `subscribeToPlan <planName>` | Subscribe to `prime`, `platinum`, or any custom plan; annual fee charged immediately |
| `setReceiptPreference <yes\|no>` | Choose whether the POS prints a transaction receipt |
| `requestDelivery <address>` | Register a delivery address for the next checkout |
| `selectDeliverySlot <slotId>` | Pick a 2-hour delivery window (use `listDeliverySlots` to see IDs) |

### Cashier commands

| Command | Description |
|---------|-------------|
| `startCheckout <customerUsername>` | Open a checkout session for a customer |
| `scanItem <itemName> <quantity>` | Add an item to the cart after stock validation |
| `computeBill` | Display the itemised bill with all discounts and delivery fee |
| `pay <cardNumber> <pin>` | Execute POS/TAS payment: read card → verify PIN → authorise → debit/credit |
| `simulatePayment <outcome>` | Force the next `pay` outcome: `SUCCESS`, `INSUFFICIENT_FUNDS`, `PIN_WRONG`, `AUTH_DENIED` |

Quoted arguments are supported for multi-word values:

```
registerCustomer Léa Fontaine lea_f "12 Rue des Fleurs Marseille" passL
requestDelivery "12 Rue des Fleurs Marseille"
```

Category name aliases are normalised automatically: `FruitVegetables`, `fruit-and-vegetables`, `fruit`, and `vegetables` all resolve to the same category.

---

## Discount plans

| Plan       | Annual fee | Item discount | Minimum total | Delivery discount |
|------------|-----------|---------------|---------------|-------------------|
| `normal`   | €0        | 0 %           | —             | 0 %               |
| `prime`    | €50       | 20 %          | ≥ €50         | 50 %              |
| `platinum` | €200      | 30 %          | none          | 100 % (free)      |
| Custom     | any       | any           | any           | any               |

Custom plans are created at runtime:

```
definePlan silver 100 15 30 50
# silver: €100/year, 15% off when total >= €30, delivery at 50%
```

---

## Delivery logistics (R7, R8, R10)

Delivery cost depends on cart weight and estimated distance:

| Weight              | Strategy       | Base cost             |
|---------------------|----------------|-----------------------|
| < 10 kg and < 30 km | LightDelivery  | €15.00 fixed          |
| ≥ 10 kg or ≥ 30 km  | MediumDelivery | €20.00 + 5 % of total |
| > 50 kg             | Refused        | —                     |

Slot modifiers (R10):

| Slot type      | Modifier          |
|----------------|-------------------|
| Peak hour      | +20 %             |
| Eco-friendly   | −10 % (address must match vicinity keyword) |

Plan delivery discounts (R8b): prime → 50 %; platinum → free.

---

## POS / TAS payment flow (§2.5, §2.6)

```
Cashier: pay <card> <pin>
  → CashRegister: computeBill()
  → CashRegister: stockStillAvailable()
  → CashRegister: card belongs to current customer?
  → POS: readRegisteredCard()        [rejects unknown cards]
  → POS: verifyPIN()                 [rejects wrong PIN]
  → POS: openConnection(TAS)         [secure channel]
  → TAS: authorise()                 [checks balance, debits card, credits shop]
  → POS: closeConnection(TAS)
  → Inventory: decrement()           [triggers Observer if threshold crossed]
  → DeliverySlot: book()             [reduces available capacity]
  → Supermarket: addRevenue()
  → print receipt
```

A failed payment at **any** step leaves the cart open and does not touch stock, revenue, or slot capacity.

---

## Inventory alerts — Observer pattern (R9)

```
Inventory (Observable)
    ↓  notifyObservers(item)  — only on threshold crossing, only for Meat/Dairy
Manager (Observer)   →  "[Manager ceo] ALERT: Low stock on perishable item …"
Supplier (Observer)  →  "[Supplier FreshSupply] Low stock alert: …"
```

- FruitVegetables and DryGoods items show `[LOW]` in `showInventory` but do **not** trigger observer notifications (not perishable per the specification).
- Thresholds are configurable per item: `setLowStockThreshold Salmon 6`

---

## Design patterns

| Pattern   | Classes                                      | Purpose |
|-----------|----------------------------------------------|---------|
| Singleton | `Supermarket`                                | One shared system instance; `resetInstance()` enables clean test isolation |
| Strategy  | `PricingStrategy` → Normal/Prime/Platinum/Configurable | Swappable discount formulas; R5b satisfied without modifying any existing class |
| Strategy  | `DeliveryStrategy` → Light/Medium/Heavy      | Swappable delivery cost formulas; R8 tier selection via `Delivery.create()` factory |
| Visitor   | `ShoppingCartVisitor` → `CategoryDiscountVisitor` | Per-category price reductions applied without coupling `Item` subclasses to discount logic; R6b handled via `GenericItem` |
| Observer  | `Inventory` / `Manager` / `Supplier`         | Perishable low-stock notifications; new targets added by registering an `Observer` — no change to `Inventory` |

---

## Project layout

```
cash-register-app/
├── pom.xml                       Maven build (Java 17, JUnit 5, JaCoCo 0.8.13)
├── my_supermarket.ini            Auto-loaded startup configuration
├── testScenario1.txt … 6.txt    Reproducible end-to-end test scenarios
├── src/jacoco/theme.css          Custom CSS theme injected into JaCoCo report
├── Report.tex                    LaTeX project report (compile with pdflatex)
├── REQUIREMENTS_TRACEABILITY.md  Requirement → code → test mapping
└── src/
    ├── main/java/supermarket/
    │   ├── cli/            CLI.java  Main.java
    │   ├── model/delivery/ Delivery, strategies, DeliverySlot, DistanceCalculator
    │   ├── model/inventory/Inventory, InventoryEntry
    │   ├── model/item/     Item hierarchy, Cart, CartLine
    │   ├── model/observer/ Observable, Observer, Supplier
    │   ├── model/payment/  CardPayment, CashPayment, PaymentOutcome
    │   ├── model/pricing/  NormalPlan, PrimePlan, PlatinumPlan, ConfigurablePlan
    │   ├── model/register/ CashRegister, POS, TAS
    │   ├── model/system/   Supermarket (Singleton)
    │   ├── model/user/     User, Manager, Cashier, Customer
    │   └── model/visitor/  ShoppingCartVisitor, CategoryDiscountVisitor
    └── test/java/supermarket/
        16 JUnit 5 test classes — 306 test methods
```
