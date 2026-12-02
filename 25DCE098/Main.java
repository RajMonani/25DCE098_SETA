interface Freezable {
    int MAX_FREEZE_DAYS = 30;

    void freeze(int days) throws FreezeLimitException;

    int getFrozenDays();
}
class InvalidDurationException extends RuntimeException {
    public InvalidDurationException(String message) {
        super(message);
    }
}
class FreezeLimitException extends Exception {
    public FreezeLimitException(String message) {
        super(message);
    }
}
abstract class Membership {

    private final String id;
    private final String name;
    private final int months;

    private static int counter = 1;

    public Membership(String name, int months) {

        if (months < 1 || months > 24) {
            throw new InvalidDurationException(
                "Invalid duration: " + months +
                " (allowed 1 to 24)"
            );
        }
        this.name = name;
        this.months = months;

        id = String.format("FC%03d", counter);
        counter++;
    }
    public Membership(String name) {
        this(name, 1);
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getMonths() {
        return months;
    }
    public abstract String type();

    protected abstract double monthlyFee();

    public double totalFee() {
        return monthlyFee() * months;
    }
    public String receipt() {
        return id + " " + name + " " + type() +
               " " + months + " month(s) Rs. " +
               String.format(java.util.Locale.US, "%.2f", totalFee());
    }
    public static int getCreated() {
        return counter - 1;
    }
}
class BasicMembership extends Membership {
    public BasicMembership(String name, int months) {
        super(name, months);
    }
    public BasicMembership(String name) {
        super(name);
    }
    public String type() {
        return "BASIC";
    }
    protected double monthlyFee() {
        return 1000;
    }
}
class PremiumMembership extends Membership implements Freezable {

    private int frozenDays = 0;

    public PremiumMembership(String name, int months) {
        super(name, months);
    }
    public PremiumMembership(String name) {
        super(name);
    }
    public String type() {
        return "PREMIUM";
    }
    protected double monthlyFee() {
        return 2500;
    }
    public double totalFee() {

        double total = super.totalFee();

        if (getMonths() >= 6) {
            total = total - (total * 10 / 100);
        }
        return total;
    }
    public void freeze(int days) throws FreezeLimitException {

        int daysLeft = MAX_FREEZE_DAYS - frozenDays;

        if (days <= 0 || days > daysLeft) {
            throw new FreezeLimitException(
                "Freeze limit exceeded: only " +
                daysLeft + " day(s) left"
            );
        }
        frozenDays = frozenDays + days;
    }
    public int getFrozenDays() {
        return frozenDays;
    }
}
public class Main {

    public static void handleFreeze(Membership member, int days) {

        if (member instanceof Freezable) {
            Freezable f = (Freezable) member;
            try {
                f.freeze(days);
                System.out.println(
                    member.getName() + ": frozen " +
                    days + " day(s)"
                );
            } catch (FreezeLimitException e) {
                System.out.println(
                    member.getName() + ": " + e.getMessage()
                );
            }
        } else {
            System.out.println(
                member.getName() +
                ": freezing not available for " +
                member.type()
            );
        }
    }
    public static void main(String[] args) {

        Membership[] members = new Membership[4];

        members[0] = new BasicMembership("Asha", 3);
        members[1] = new BasicMembership("Ravi");
        members[2] = new PremiumMembership("Meera", 6);
        members[3] = new PremiumMembership("Karan", 12);

        for (Membership m : members) {
            System.out.println("Created: " + m.receipt());
        }
        try {
            BasicMembership tina =
                new BasicMembership("Tina", 0);

        } catch (InvalidDurationException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        handleFreeze(members[2], 20);
        handleFreeze(members[2], 15);
        handleFreeze(members[3], 30);
        handleFreeze(members[0], 10);

        double total = 0;
        for (Membership m : members) {
            total = total + m.totalFee();
        }
        System.out.println(
            "Memberships created: " + Membership.getCreated()
        );
        System.out.println(
            "Total fees: Rs. " +
            String.format(java.util.Locale.US, "%.2f", total)
        );
    }
}