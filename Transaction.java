
public class Transaction {
    String id;
    int amount;
    String status;
    int failedLogins;
    String device;
    int score;
    String risk;

    Transaction(String id, int amount, String status, int failedLogins, String device) {
        this.id = id;
        this.amount = amount;
        this.status = status;
        this.failedLogins = failedLogins;
        this.device = device;
        this.score = getScore(amount, failedLogins, device);
        this.risk = getRisk(this.score);
    }

   
    static int getScore(int amount, int failedLogins, String device) {
        int score = 0;
        if (amount >= 10000) score += 2;
        if (failedLogins >= 3) score += 2;
        if (device.equals("NEW")) score += 1;
        return score;
    }

    static String getRisk(int score) {
        if (score <= 1) return "LOW";
        else if (score <= 3) return "MEDIUM";
        else return "HIGH";
    }
}