# Requirements Traceability Matrix

This file maps the project requirements to the implementation and reproducible evidence. It is intended to complement the project report.

| Requirement | Implementation evidence | Test or scenario evidence |
|---|---|---|
| R1–R2 Purchases and bought items | `CashRegister`, `Cart`, `CartLine` | `CashRegisterTest`, `CartTest`, scenario 1 |
| R2b Mandatory categories | `FruitVegetables`, `Dairy`, `Meat`, `Supermarket.setup()` | `SupermarketTest`, scenario 1 |
| R3 Quantity-dependent pricing | `Item.setBulkPricing`, `Item.applyBulkDiscount` | `ItemBulkPricingTest`, scenario 4 |
| R4 Bank card payment | `CardPayment`, `POS`, `TAS`, `CashRegister.pay` | `POSTest`, `RobustnessTest`, scenario 5 |
| R5 Prime and Platinum | `PrimePlan`, `PlatinumPlan` | `PricingStrategyTest`, `CashRegisterTest`, scenario 1 |
| R5b New or modified plans | `ConfigurablePlan`, `Supermarket.definePlan`, `definePlan` CLI command | `RobustnessTest`, scenario 6 |
| R6 Category pricing policies | `CategoryDiscountVisitor`, `setCategoryDiscount` | `CategoryDiscountVisitorTest`, scenario 4 |
| R6b New categories and policies | `GenericItem`, category normalization, dynamic `addItem` | `ItemBulkPricingTest`, `SupermarketTest`, scenario 4 |
| R7 Home delivery | `Customer.requestDelivery`, `Delivery` | `DeliveryTest`, scenario 1 |
| R8 Weight/distance delivery pricing and >50 kg refusal | `LightDelivery`, `MediumDelivery`, `HeavyDelivery`, `DistanceCalculator` | `DeliveryTest`, `CashRegisterExtTest` |
| R8b Plan delivery discounts | `PricingStrategy.applyDeliveryDiscount` | `CashRegisterTest`, scenario 2 |
| R9 Live inventory and threshold alerts | `Inventory`, `InventoryEntry`, Observer implementations, `setLowStockThreshold` | `InventoryTest`, `RobustnessTest`, scenario 3 |
| R10 Slots, capacity, peak and eco pricing | `DeliverySlot`, selected slots, capacity booking, eco vicinity | `DeliveryExtTest`, scenario 2 |
| Cash register scenario | `startCheckout`, `scanItem`, `computeBill`, `pay`, receipts | `CashRegisterTest`, scenario 1 |
| POS scenario | Registered card, PIN, authorisation, transaction receipt | `POSTest`, scenario 5 |
| TAS scenario | Registered POS, secure connection, debit and credit | `TAS`, `POSTest`, `RobustnessTest` |
| Required CLI | `CLI.processCommand`, `CLI.help` | `CLITest`, all scenarios |
| Error handling | Domain validation plus CLI exception handling | `RobustnessTest`, scenario 6 |
| JUnit tests | `src/test/java/supermarket` | `mvn clean test` |
| Initial configuration | `my_supermarket.ini`, automatic load in `Main` | `MainTest` |
| Test scenarios | `testScenario1.txt` through `testScenario6.txt` | `runTest <file>` |
