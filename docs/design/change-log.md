# Architectural Change Log & Design Evolution

This document tracks and justifies all architectural refinements and implementation deviations made between the initial paper design ([`design-v1.pdf`](file:///C:/Users/User/rekolt-tracker/docs/design/design-v1.pdf)) and the final production release ([`design-v2.pdf`](file:///C:/Users/User/rekolt-tracker/docs/design/design-v2.pdf)).

---

## 1. Summary of Architectural Changes

| ID | Component | Initial Design (v1.0) | Final Implementation (v2.0) | Engineering Rationale |
|:---|:---|:---|:---|:---|
| **CHG-01** | `ProduceFactory` | `RekoltTracker` instantiated concrete subclasses via switch statements. | Created `ProduceFactory.getProduce(code)` to centralize polymorphic instantiation. | Adheres to the **Open-Closed Principle (OCP)**; adding new crops requires updating only the factory without altering payment or controller logic. |
| **CHG-02** | `Delivery` Model | Stored `private String produceCode;`. | Encapsulates `private Produce produce;` object reference. | Promotes clean **Object Aggregation**; allows polymorphic access to base price and category multiplier directly from the entity. |
| **CHG-03** | `Delivery` Getters | Only provided basic field accessors. | Added `getGrossValue()`, `getCommission()`, `getTransportLevy()`, and `getGradeLetter()`. | Encapsulates financial calculations within the transaction domain model, preventing code duplication in reporting services. |
| **CHG-04** | `Member` Entity | Member tracking performed solely with parallel `HashMap` collections. | Created domain model `Member.java` implementing `Payable`, aggregating `List<Delivery>`. | Establishes a true domain entity; allows individual slips and whole farmer accounts to be processed polymorphically via `Payable`. |
| **CHG-05** | `WordReportGenerator` | Report writing planned as static helper methods inside `RekoltTracker`. | Extracted dedicated `WordReportGenerator.java` service. | Enforces the **Single Responsibility Principle (SRP)**; isolates OpenXML zip packaging, page layout, and I/O error handling from CLI shell logic. |
| **CHG-06** | Maven Build File | Plain IDE classpath execution. | Added standard [`pom.xml`](file:///C:/Users/User/rekolt-tracker/pom.xml) declaring `org.apache.poi:poi-ooxml:5.2.5` and Java 17 toolchain. | Ensures portable, standard clean-clone compilation across any IDE, CI/CD pipeline, or grading environment. |

---

## 2. Detailed Change Justifications

### CHG-01: Centralized ProduceFactory
* **Context:** In `design-v1`, crop lookup relied on static parallel arrays and inline switch logic.
* **Refinement:** Created `src/ProduceFactory.java` returning concrete instances of `CerealProduce`, `PerishableProduce`, and `CashCropProduce`.
* **Impact:** Decoupled `RekoltTracker` and `Delivery` from concrete crop constructors, allowing clean polymorphic dispatch.

### CHG-02 & CHG-03: Domain Model Encapsulation in Delivery
* **Context:** In `design-v1`, `Delivery` acted as a passive data transfer object.
* **Refinement:** Refactored `Delivery` to implement `Payable`, aggregate `Produce`, and compute its own gross value, 5% commission, and transport levies.
* **Impact:** Reduced calculation duplication and guaranteed that reporting services extract verified arithmetic without recalculating formulas.

### CHG-04: Member Domain Model & Payable Contract
* **Context:** In `design-v1`, member delivery grouping was handled strictly with `HashMap<String, Double>`.
* **Refinement:** Created `src/Member.java` implementing `Payable` with `getNetPayable()` and `getPaymentSummary()`, holding `List<Delivery>`.
* **Impact:** Satisfied the Objective 5 requirement for an interface with $\ge 2$ distinct implementations, enabling multi-page per-member Word report generation.

### CHG-05: Dedicated WordReportGenerator Service
* **Context:** Document writing in `design-v1` was specified as an inline method.
* **Refinement:** Extracted `src/WordReportGenerator.java` utilizing standard Java `ZipOutputStream` to generate valid OpenXML `.docx` files natively.
* **Impact:** Cleanly separated document XML styling, multi-page breaks, and dual signature lines from console interaction, while adding timestamped execution logging in `output/run-log.txt`.

---