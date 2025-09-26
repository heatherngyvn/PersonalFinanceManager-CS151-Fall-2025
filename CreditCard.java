public class CreditCard {
    private String creditCardName;
    private double statementBalance;
    private int closingDate;
    private double cashBack;
    private double creditLimit;
    private double interestRate;
    private int dueDate;
    private double minimumPayment;

    public CreditCard (String creditCardName, double statementBalance, int closingDate, double cashBack, double creditLimit, double interestRate, int dueDate, double minimumPayment){
        this.creditCardName = creditCardName;
        this.statementBalance = statementBalance;
        this.closingDate = closingDate;
        this.cashBack = cashBack;
        this.creditLimit = creditLimit;
        this.interestRate = interestRate;
        this.dueDate = dueDate;
        this.minimumPayment = minimumPayment;
    } 
}
