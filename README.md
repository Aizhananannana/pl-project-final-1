# Financial Transaction Parser & Budget Tracker (Java)

A console-based **Java** application for automated parsing, categorization, and analysis of personal financial transactions from a text file. The program recognizes income and expense records written either in free-form text or using a structured template, converts multiple currencies into Kyrgyzstani Soms (`KGS`), calculates the overall balance, and generates personalized financial advice.

## Project Links
* **Presentation:** [View Presentation](https://drive.google.com/file/d/161GwQst4g7r6gXvaPw9MSv2XL7wmpae4/view?usp=sharing)
* **Demo Video:** [Watch Video Walkthrough](https://drive.google.com/file/d/1LRPV1EYV2I1aTbBCTNeBynQCbb8BWWcQ/view?usp=drive_link)

---

## Project Overview

### Design & Architecture
The application follows a modular, functional design inside the `Main` class using standard Java libraries (`java.io`, `java.util`) with zero external dependencies.

**Data Processing Pipeline:**
1. **Data Ingestion (`runParser`):** Reads non-empty lines from the input file (`inputFile`) using `Scanner` and checks for the `TEMPLATE:` header to determine the parsing mode.
2. **Attribute Extraction:** Each line passes through dedicated parser methods:
    * `findType` — identifies the transaction type (`INCOME`, `EXPENSE`, or `UNKNOWN`) based on keywords and signs (`+`, `-`, `salary`, `paid`, `bought`, etc.).
    * `findAmount` — performs character-by-character scanning to extract the numeric value (including decimals).
    * `findCurrency` — detects the currency (`USD`, `EUR`, `RUB`, `KGS`) using symbols (`$`, `€`, `₽`) or text codes.
    * `findNote` — filters out stop words (`skipWord`) and numbers to extract a clean transaction description.
3. **Enrichment & Validation (`detectCategory`, `toKGS`, `makeLine`):** Converts amounts into the base currency (`KGS`), assigns a spending/income category (`[Food & Drinks]`, `[Transport]`, `[Work/Salary]`, etc.), and appends diagnostic warnings (`[Warning: ...]`) if data is incomplete.
4. **Analytics & Output (`getFinancialAdvice`):** Computes total income, total expenses, net balance, and savings rate, then writes the formatted report to the output file (`outputFile`).

### Challenges & Solutions
* **Challenge 1: Inconsistent input formats.** Users may log transactions either in natural free-form sentences (e.g., *"Spent 15$ for lunch"*) or in a strict structured layout.  
  *Solution:* Implemented dual-mode parsing in `runParser` — automatic keyword extraction across the full string alongside strict positional parsing when the `TEMPLATE:` directive is present on the first line.
* **Challenge 2: Noise words and numbers leaking into transaction notes.** Action verbs (*paid, bought*), prepositions (*for, from*), and currency labels initially cluttered the extracted descriptions.  
  *Solution:* Created a dedicated stop-word filter `skipWord()` combined with `findAmount(w) < 0` to strip out non-descriptive tokens and keep only meaningful notes.
* **Challenge 3: Incomplete or malformed records.** Missing currency codes or ambiguous transaction types could skew the final balance calculation.  
  *Solution:* Added validation flags (`-1`, `"UNKNOWN"`, `"???"`), a `flagged` record counter, and inline `[Warning: ...]` tags so the program handles errors gracefully without crashing.

### Future Improvements
* **Live Exchange Rates:** Integrate an external API (such as the National Bank of the Kyrgyz Republic) to fetch real-time exchange rates for `USD`, `EUR`, and `RUB` instead of hardcoded constants in `getRate()`.
* **Externalized Rules:** Move category keywords and stop words into an external configuration file (JSON or TXT) so users can customize categories without recompiling the code.
* **Detailed Breakdown & Export:** Add percentage-based expense breakdowns by category and support exporting reports to `.csv` or `.xlsx` formats.

---

## Algorithms & Data Structures

### Data Structures Used
* **Dynamic Lists (`ArrayList<String>`):**
    * `inputLines` and `outputLines` in `runParser` — used to buffer all read lines from the input file and assemble the formatted report in memory before writing to disk.
    * `noteWords` in `findNote` — used to dynamically collect filtered description words before joining them via `String.join(" ", noteWords)`.
* **One-Dimensional Arrays (`String[]`):**
    * Used when tokenizing lines via `line.split(" ")` for $O(1)$ index-based access to template fields (`parts[0]`, `parts[1]`, `parts[2]`).

### Key Algorithms
* **Character-by-Character Lexical Number Parsing (`findAmount`):** A single linear pass over the string in $O(m)$ time (where $m$ is line length) that extracts the first contiguous sequence of digits and decimal points while ignoring attached currency symbols (e.g., parsing `"150.5$"` as `150.5`).
* **Linear Keyword & Pattern Matching (`findType`, `findCurrency`, `detectCategory`):** Single-pass transaction classification running in $O(n \cdot m)$ time across the entire file (where $n$ is the number of lines), determining transaction semantics without heavy regular expressions.
* **Savings Rate Calculation (`getFinancialAdvice`):** Computes $\text{Savings Rate} = \frac{\text{Income} - \text{Expense}}{\text{Income}} \times 100\%$ and applies threshold-based classification (`>= 50%`, `>= 20%`, `< 20%`) to generate actionable budget feedback.

---

## Screenshots


<img width="2940" height="1864" alt="image" src="https://github.com/user-attachments/assets/0fb16f2f-706d-4545-82dd-944fedc3633d" />

<img width="2940" height="1886" alt="image" src="https://github.com/user-attachments/assets/eccafa5d-6537-4999-a82b-c9860976eee8" />


