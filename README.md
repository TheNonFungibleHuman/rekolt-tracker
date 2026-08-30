# REKOLT Planters' Cooperative Produce Tracker

 An automated agricultural intake, quality grading, payment calculation, member settlement aggregation, and audit reporting system.



## 1. Quick Start (Clean Clone Build & Run)

This project can be compiled and executed in any standard Java 17+ environment using either standard Java tools or Apache Maven.

### Option A: Standard Java (Zero External Dependencies)
```bash
git clone https://github.com/TheNonFungibleHuman/rekolt-tracker.git
cd rekolt-tracker
javac src/*.java
java -cp src RekoltTracker
```

### Option B: Apache Maven Build
```bash
git clone https://github.com/TheNonFungibleHuman/rekolt-tracker.git
cd rekolt-tracker
mvn clean compile
mvn exec:java
```

---

## 2. Project Architecture & Directory Layout

The repository is structured strictly in accordance with **Section 6** of the assessment specification:

```text
rekolt-tracker/
├── README.md                           # How to build and run from a clean clone
├── .gitignore                          # Excludes build output, class files, and IDE caches
├── pom.xml                             # Maven build descriptor (Java 17, Apache POI)
├── docs/
│   ├── setup/                          # Objective 1: JDK, IDE and environment setup evidence
│   │   ├── rekolt-shot.png             # JDK 17 environment verification
│   │   └── rekolt-shot2.png            # IntelliJ IDEA project configuration
│   ├── collections-rationale.md        # Objective 3: Defense of Map, Set, and Array structures
│   ├── oop-design.md                   # Objective 5: Defense of Inheritance and Interfaces
│   └── design/
│       ├── design-v1.pdf               # Objective 4: Initial on-paper design specification
│       ├── design-v2.pdf               # Objective 5: Final as-built system design specification
│       ├── change-log.md               # Objective 5: Log of architectural refinements from v1.0
│       ├── REKOLT-As-Built-UML-Class-Diagram.tldraw # Native tldraw vector UML Class Diagram
│       └── REKOLT-Report-Generation-Sequence-Diagram.tldraw # Native tldraw vector Sequence Diagram
├── git/                                # Objective 2: Git version control and branch commit graphs
│   ├── git log.png                     # Visual git log history
│   ├── git log graph.png               # Git branching and merge topology graph
│   └── git-log graph 1.png             # Feature branch workflow commit evidence
├── output/
│   ├── run-log.txt                     # Objective 6: Timestamped execution audit trail
│   └── season-report.docx              # Objective 6: Multi-page Word settlement report
└── src/
    ├── Produce.java                    # Abstract base model holding code, name, base price
    ├── CerealProduce.java              # Subclass for Maize & Beans (multiplier: 1.00)
    ├── PerishableProduce.java          # Subclass for Potatoes (multiplier: 0.90)
    ├── CashCropProduce.java            # Subclass for Tea (multiplier: 1.10)
    ├── ProduceFactory.java             # Polymorphic crop factory (Open-Closed Principle)
    ├── Payable.java                    # Interface contract declaring financial settlements
    ├── Member.java                     # Domain model aggregating List<Delivery> slips
    ├── Delivery.java                   # Domain transaction model implementing Payable
    ├── WordReportGenerator.java        # OpenXML document generator and run logger
    ├── RekoltTracker.java              # Controller & CLI interactive menu shell
    ├── PaymentCalculator.java          # Objective 1 stand-alone 5-step calculator
    └── Main.java                       # Polymorphic smoke test harness
```

---

## 3. Core Business Logic & 5-Step Payment Engine

The cooperative processes four crops with distinct base prices and category multipliers:

| Crop Code | Crop Name | Produce Category | Base Price (MUR/kg) | Category Multiplier |
|:---:|:---|:---|:---:|:---:|
| `MZE` | Maize | Cereal | 30.00 | $\times 1.00$ |
| `BNS` | Beans | Cereal | 90.00 | $\times 1.00$ |
| `POT` | Potatoes | Perishable | 45.00 | $\times 0.90$ |
| `TEA` | Tea | Cash Crop | 25.00 | $\times 1.10$ |

### Quality Grade Multipliers:
* **Grade A** (Score 85–100): $\times 1.15$
* **Grade B** (Score 70–84): $\times 1.00$
* **Grade C** (Score 50–69): $\times 0.85$
* **REJECT** (Score 0–49): $\times 0.00$ (*Zero-Deduction Rule applies: 0.00 gross, 0.00 commission, 0.00 transport levy, 0.00 net payable*).

### The Five Calculation Steps:
1. $\text{Step 1 (Base Value)} = \text{Mass (kg)} \times \text{Base Price}$
2. $\text{Step 2 (Grade Adjustment)} = \text{Step 1} \times \text{Grade Multiplier}$
3. $\text{Step 3 (Category Adjustment)} = \text{Step 2} \times \text{Category Multiplier}$
4. $\text{Deductions} = (\text{Step 3} \times 0.05\text{ Commission}) + (\text{Mass} \times 2.00\text{ MUR/kg Transport Levy})$
5. $\text{Net Payable} = \text{Step 3} - \text{Commission} - \text{Transport Levy}$

---

## 4. Type Selection & Arithmetic Precision Decisions

When designing the payment calculation engine and domain models for REKOLT, I made deliberate choices regarding data types and mathematical precision to guarantee that every planter's payout is accurate to the exact cent:

* **Why I chose `double` for mass, prices, and financial amounts:**
  Produce mass is continuous (e.g. `236.0 kg`), crop base prices have decimal values, and multipliers (`1.15`, `0.85`, `0.90`, `1.10`, `0.05`) require floating-point arithmetic. I chose Java's 64-bit `double` because it offers 15–17 significant decimal digits of precision, avoiding premature rounding errors when chaining operations across the 5 steps.

* **Why I chose `int` for quality scores and delivery weeks:**
  Quality scores are given by intake clerks as whole integer ratings from $0$ to $100$, and delivery weeks represent discrete calendar intake periods from Week $1$ to Week $20$. Using `int` naturally enforces these whole-number domain constraints.

* **Why I kept intermediate calculations unrounded:**
  In financial systems, rounding at intermediate steps (Step 1, Step 2, or Step 3) creates accumulating rounding drift. I maintained all intermediate values at full `double` precision during arithmetic, applying 2-decimal rounding (`%.2f`) only at the final presentation layer (terminal output, summaries, and Word tables). This guarantees exact cent-level matching with the specification.

* **Why I chose `String` for identifiers (`memberId`, `deliveryId`, `produceCode`):**
  Member IDs (e.g. `M-0042`) and delivery IDs (e.g. `D-1001`) contain alphabetic prefixes, hyphens, and leading zeros. Numeric types would strip leading zeros (turning `0042` into `42`) and fail on hyphens. `String` paired with regular expressions (`^M-\d{4}$`) ensures format integrity.

---

## 5. Input Validation & Crash Protection

In accordance with Section 4 of the specification, every prompt validates input format and range before proceeding:
* **Member Identifier**: Validates format `^M-\d{4}$` (the letter `M`, a hyphen, and 4 digits, e.g. `M-0042`).
* **Member Name**: Rejects empty or whitespace-only strings.
* **Produce Code**: Accepts `MZE`, `BNS`, `POT`, `TEA` (case-insensitive).
* **Mass (kg)**: Protected against non-numeric entries; enforces $0 < \text{mass} \le 5000$.
* **Quality Score**: Protected against non-numeric entries; enforces $0 \le \text{score} \le 100$.
* **Week**: Protected against non-numeric entries; enforces $1 \le \text{week} \le 20$.

---

## 6. Verification Sample Runs

### Test Delivery 1: Grade A Beans (`BNS`)
* **Input:** Member `M-0042 Devi Ramjaun`, Crop `BNS`, Mass `236.0 kg`, Quality `91`, Week `3`.
* **Calculation:**
  * Base: $236.0 \times 90.00 = 21,240.00\text{ MUR}$
  * Grade A: $21,240.00 \times 1.15 = 24,426.00\text{ MUR}$
  * Cereal: $24,426.00 \times 1.00 = 24,426.00\text{ MUR}$
  * Commission (5%): $1,221.30\text{ MUR}$
  * Transport: $236.0 \times 2.00 = 472.00\text{ MUR}$
  * **Net Payable:** $\mathbf{22,732.70\text{ MUR}}$ (Exact match to worked example).

### Test Delivery 2: Grade C Potatoes (`POT` - Perishable)
* **Input:** Member `M-0088 Anisha Beeharry`, Crop `POT`, Mass `150.0 kg`, Quality `62`, Week `2`.
* **Calculation:**
  * Base: $150.0 \times 45.00 = 6,750.00\text{ MUR}$
  * Grade C: $6,750.00 \times 0.85 = 5,737.50\text{ MUR}$
  * Perishable: $5,737.50 \times 0.90 = 5,163.75\text{ MUR}$
  * Commission (5%): $258.19\text{ MUR}$
  * Transport: $150.0 \times 2.00 = 300.00\text{ MUR}$
  * **Net Payable:** $\mathbf{4,605.56\text{ MUR}}$.

---

## 7. Official Word Settlement Report (`output/season-report.docx`)

When selecting menu **Option 3**, the system generates an audit-grade Word document containing:
1. **Executive Cover Banner & Summary Table**: High-level season KPIs (total farmers, volume, payouts).
2. **Dedicated Member Statements with Page Breaks**: Each delivering farmer starts on a brand-new page with a 10-column financial decomposition table, subtotal row, and dual physical signature lines.
3. **Closing Season Reconciliation**: Grand financial reconciliation table reconciling to the cent with all member accounts, followed by the Top 5 Deliveries Table and the complete 20-Week Volume Matrix.
4. **Execution Audit Trail**: Every generation attempt is timestamped and recorded in `output/run-log.txt`.
