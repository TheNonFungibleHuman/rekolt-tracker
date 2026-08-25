# OOP Design & Abstraction Rationale — REKOLT Tracker

## 1. Abstract Class Hierarchy: Produce
- **Hierarchy:** `Produce` (abstract) $\rightarrow$ `CerealProduce`, `PerishableProduce`, `CashCropProduce`.
- **Justification:** Cereal, Perishable, and Cash Crop share identical attributes (`code`, `name`, `basePrice`) but possess distinct business multipliers (`1.00`, `0.90`, `1.10`). An abstract class enforces method implementation while preventing instantiation of generic crops.
- **Rejected Alternative:** A single concrete `Produce` class with integer category flags was rejected because it requires error-prone `switch` statements and violates the Open-Closed Principle.

## 2. Interface Contract: Payable
- **Contract:** `public interface Payable { double getNetPayable(); String getPaymentSummary(); }`.
- **Implementations:** Implemented by both `Delivery` (individual slip) and `Member` (farmer account).
- **Justification:** `Delivery` and `Member` are fundamentally distinct domain concepts that do not share an 'is-a' relationship. The `Payable` interface establishes a polymorphic contract allowing batch financial processing without unnatural inheritance.
- **Rejected Alternative:** A common `FinancialEntity` base class was rejected because a physical transaction slip and a human participant cannot logically share a parent class.

## 3. Aggregation: Member to Delivery
- **Relationship:** `Member 1 ─── 0..* Delivery` (Aggregation / Whole-Part).
- **Justification:** A farmer owns multiple delivery slips across the 20-week season. If rejected slips are purged using an Iterator, the Member account remains intact.
- **Rejected Alternative:** Composition (hard lifecycle binding) was rejected because removing a delivery record should never delete the farmer's cooperative membership.