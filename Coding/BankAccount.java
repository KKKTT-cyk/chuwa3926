class BankAccount {

    private final String accountNumber;
    private double balance;

    public BankAccount(String accountNumber) {
        this.accountNumber = accountNumber;
        this.balance = 0.0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            return true;
        }
        return false;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public static void main(String[] args) {

        BankAccount account = new BankAccount("123456");

        System.out.println(account.getAccountNumber());
        System.out.println(account.getBalance());

        System.out.println(account.deposit(500));
        System.out.println(account.getBalance());

        System.out.println(account.withdraw(200));
        System.out.println(account.getBalance());

        System.out.println(account.withdraw(1000));
        System.out.println(account.getBalance());
    }
}