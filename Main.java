import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        ArrayList<Transaction> list = new ArrayList<>();
        ArrayList<String> rejected = new ArrayList<>();

        list.add(new Transaction("TX101", 2500, "SUCCESS", 0, "KNOWN"));
        list.add(new Transaction("TX102", 15000, "FAILED", 4, "NEW"));
        list.add(new Transaction("TX103", 12000, "SUCCESS", 0, "NEW"));
        list.add(new Transaction("TX104", 800, "FAILED", 3, "KNOWN"));
        list.add(new Transaction("TX105", 10000, "SUCCESS", 3, "KNOWN"));
        list.add(new Transaction("TX106", 500, "PENDING", 0, "NEW"));
        list.add(new Transaction("TX107", 7500, "SUCCESS", 1, "KNOWN"));
        list.add(new Transaction("TX108", 20000, "FAILED", 3, "KNOWN"));

        printTable(list);
        printQueue(list);
        printSummary(list);

        System.out.println();
        search(list, "TX103");
        search(list, "TX999");

        System.out.println();
        System.out.println("LOGIC TESTS:");
        int s1 = Transaction.getScore(10000, 3, "KNOWN");
        System.out.println("Boundary (10000, 3 failed logins, KNOWN): Score " + s1
                + ", " + Transaction.getRisk(s1));
        int s2 = Transaction.getScore(9999, 2, "NEW");
        System.out.println("New record (9999, 2 failed logins, NEW): Score " + s2
                + ", " + Transaction.getRisk(s2));

        String[][] testRows = {
            {"TX101", "9000", "SUCCESS", "1", "NEW"},      
            {"TX201", "-500", "SUCCESS", "0", "KNOWN"},    
            {"", "3000", "SUCCESS", "0", "KNOWN"},         
            {"TX202", "abc", "FAILED", "1", "NEW"},        
            {"TX203", "4000", "DONE", "0", "KNOWN"},      
            {"TX204", "4000", "SUCCESS", "-1", "KNOWN"},   
            {"TX205", "4000", "SUCCESS", "1.5", "KNOWN"},  
            {"TX206", "4000", "SUCCESS", "1", "MOBILE"},   
            {"KJHG", "4000", "SUCCESS", "1", "KNOWN"}      
        };

        for (String[] row : testRows) {
            String id = row[0].trim().toUpperCase();
            String status = row[2].trim().toUpperCase();
            String device = row[4].trim().toUpperCase();

            String error = checkData(id, row[1].trim(), status, row[3].trim(), device, list);

            if (error != null) {
                String shownId = id.isEmpty() ? "(empty)" : id;
                rejected.add(shownId + ", " + row[1] + ", " + row[2] + ", "
                        + row[3] + ", " + row[4] + "  ->  " + error);
            } else {
                list.add(new Transaction(id, Integer.parseInt(row[1].trim()), status,
                        Integer.parseInt(row[3].trim()), device));
            }
        }

        System.out.println();
        System.out.println("REJECTED ROWS (" + rejected.size() + "):");
        for (String r : rejected) {
            System.out.println(r);
        }

        System.out.println();
        System.out.println("SUMMARY AFTER BAD ROWS (valid unique records only, same as before):");
        printSummary(list);
    }

    static void printTable(ArrayList<Transaction> list) {
        System.out.printf("%-8s %-8s %-10s %-6s %s%n", "ID", "Amount", "Status", "Score", "Risk");
        for (Transaction t : list) {
            System.out.printf("%-8s %-8d %-10s %-6d %s%n", t.id, t.amount, t.status, t.score, t.risk);
        }
    }

    static void printQueue(ArrayList<Transaction> list) {
        ArrayList<Transaction> queue = new ArrayList<>();
        for (Transaction t : list) {
            if (t.risk.equals("HIGH")) {
                queue.add(t);
            }
        }

        queue.sort((a, b) -> {
            if (a.score != b.score) {
                return b.score - a.score;      
            }
            return a.id.compareTo(b.id);       
        });

        System.out.println();
        System.out.println("High-risk review queue:");
        for (Transaction t : queue) {
            System.out.println(t.id + " (score " + t.score + ")");
        }
    }

    static void printSummary(ArrayList<Transaction> list) {
        int success = 0, failed = 0, pending = 0;
        int low = 0, medium = 0, high = 0;
        int successValue = 0;

        for (Transaction t : list) {
            if (t.status.equals("SUCCESS")) {
                success++;
                successValue += t.amount;
            } else if (t.status.equals("FAILED")) {
                failed++;
            } else if (t.status.equals("PENDING")) {
                pending++;
            }

            if (t.risk.equals("LOW")) low++;
            else if (t.risk.equals("MEDIUM")) medium++;
            else high++;
        }

        int total = list.size();
        double successRate = success * 100.0 / total;

        Transaction top = list.get(0);
        for (Transaction t : list) {
            if (t.amount > top.amount ||
                (t.amount == top.amount && t.id.compareTo(top.id) < 0)) {
                top = t;
            }
        }

        System.out.println();
        System.out.println("BUSINESS SUMMARY");
        System.out.println("Valid transactions: " + total + " | Successful: " + success
                + " | Failed: " + failed + " | Pending: " + pending);
        System.out.println("Successful payment value: INR " + String.format("%,d", successValue)
        + " | Success rate: " + Math.round(successRate) + "%");
        System.out.println("Low: " + low + " | Medium: " + medium + " | High: " + high);
        System.out.println("Highest-value transaction: " + top.id + " (INR " + String.format("%,d", top.amount) + ")");
    }

    static void search(ArrayList<Transaction> list, String id) {
        for (Transaction t : list) {
            if (t.id.equalsIgnoreCase(id)) {
                System.out.println("Search " + id + ": Score " + t.score + ", " + t.risk);
                return;
            }
        }
        System.out.println("Search " + id + ": Not found");
    }


    static String checkData(String id, String amountText, String status,
                            String loginsText, String device, ArrayList<Transaction> list) {

        if (id.isEmpty()) return "Missing ID";

        if (!id.matches("TX\\d+")) return "Invalid ID format (use TX followed by numbers)";

        for (Transaction t : list) {
            if (t.id.equals(id)) return "Duplicate ID";
        }

        int amount;
        try {
            amount = Integer.parseInt(amountText);
        } catch (NumberFormatException e) {
            return "Amount is not a number";
        }
        if (amount < 0) return "Negative amount";

        int logins;
        try {
            logins = Integer.parseInt(loginsText);
        } catch (NumberFormatException e) {
            return "Failed logins is not a whole number";
        }
        if (logins < 0) return "Negative failed logins";

        if (!status.equals("SUCCESS") && !status.equals("FAILED") && !status.equals("PENDING"))
            return "Unknown payment status";

        if (!device.equals("KNOWN") && !device.equals("NEW"))
            return "Unknown device";

        return null;   
    }
}