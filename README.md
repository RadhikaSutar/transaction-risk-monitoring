# transaction-risk-monitoring

# E-commerce Transaction Risk Monitoring System

Campus to Corporate Industry Readiness Challenge (Unique System Skills).
Technology used: Java

## What it does
- Calculates a risk score and risk level for every transaction
- Shows all transactions with ID, amount, status, score and risk
- Shows the high-risk review queue (highest score first, ties by ID)
- Shows a business summary (status counts, successful value, success rate,
  risk counts, highest-value transaction)
- Searches a transaction by ID and shows "Not found" if it does not exist
- Bonus: rejects invalid rows and duplicate IDs, and shows them in a
  separate rejected list. The summary uses valid unique rows only.

## Risk rules
- Amount 10,000 or more: +2
- Failed logins 3 or more: +2
- NEW device: +1
- Score 0-1 = LOW, 2-3 = MEDIUM, 4-5 = HIGH
- Payment status does not change the score.
- HIGH means manual review, not confirmed fraud.

## Assumption
The challenge did not give an ID format. I added a check that a valid ID is
"TX" followed by numbers (for example TX109).

## How to run
1. Install Java (JDK).
2. Keep Main.java and Transaction.java in the same folder.
3. Run: javac Main.java Transaction.java
4. Run: java Main
(Or open both files in Eclipse and run Main.java.)

The same sample data is written inside Main.java, so no file needs to be read.

## Files
- Main.java: report, summary, search and validation
- Transaction.java: Transaction class with score and risk rules
- valid_data.csv: the 8 valid sample rows (synthetic)
- invalid_data.csv: 9 invalid rows used to test the bonus validation (synthetic)
- output.txt: output of the program for the sample data and the bad rows

All data is synthetic and taken from the challenge PDF.
