package bank;

import java.time.LocalDateTime;

public class transaction {
    private final String type, source, destination;
    private final double amount;
    private final LocalDateTime date;

    public transaction(String type, double amount, String source, String destination) {
        this(type, amount, source, destination, LocalDateTime.now());
    }

    public transaction(String type, double amount, String source, String destination, LocalDateTime date) {
        this.type = type;
        this.amount = amount;
        this.source = source;
        this.destination = destination;
        this.date = date;
    }

    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public LocalDateTime getDate() { return date; }

    @Override
    public String toString() {
        return date + " | " + type + " | " + amount + " | " + source + " -> " + destination;
    }
}