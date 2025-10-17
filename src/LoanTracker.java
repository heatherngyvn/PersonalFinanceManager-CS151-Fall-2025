class LoanTracker {
    private String loan;
    private double amount;
    private double payment;
    private double totalPayments;
    private double interestRate;

    public LoanTracker(String loan, double amount, double totalPayments, double interestRate) {
        this.loan = loan;
        this.amount = amount;
        this.payment = payment;
        this.totalPayments = totalPayments;
        this.interestRate = interestRate;
    }

    public String getLoan() {
        return loan;
    }

    public double getAmount() {
        return amount;
    }

    public double payment() {
        return payment;
    }

    public double getTotalPayments() {
        return totalPayments;
    }

    public void setLoan() {
        this.loan = loan;
    }

    public void setAmount() {
        this.amount = amount;
    }

    public void setPayment() {
        this.payment = payment;
    }

    public void setTotalPayments() {
        this.totalPayments = totalPayments;
    }

    public void projection(double amount, double payment, double totalPayments, double interestRate) {
        double monthlyInterestRate = (interestRate / 12 / 100);
        if (payment < amount * monthlyInterestRate) {
            System.out.println("Your payment is less than the monthly interest. The loan will never be paid off.");
            return;
        }
        else {
            double n = -Math.log(1.0 - (monthlyInterestRate * amount / payment)) / Math.log(1.0 + monthlyInterestRate);
            int months = (int) Math.ceil(n);
            System.out.println("You have " + months + " monthly payments remaining.");
            }
    }

    @Override
    public String toString() {
        return "Loan Name: " + loan + "\n" + "Loan Amount: $" + String.format("%.2f", amount) + "\n" + "Payment Amount: $" + String.format("%.2f", payment) + "\n" + "Total Payments: " + String.format("%.2f", totalPayments) + "\n";
    }


}