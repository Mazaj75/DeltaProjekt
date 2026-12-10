package interest;

public class InterestCalculation {

    private final double interest;
    private final double tax;
    private final double amountToCredit;

    public InterestCalculation(double interest, double tax, double amountToCredit) {
        this.interest = interest;
        this.tax = tax;
        this.amountToCredit = amountToCredit;
    }

    public double getInterest() {
        return interest;
    }

    public double getTax() {
        return tax;
    }

    public double getAmountToCredit() {
        return amountToCredit;
    }
}
