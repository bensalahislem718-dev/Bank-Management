package service;
import java.util.*;
import bank.account;
import bank.transaction;
public class BankService {
    private final AccountService accountService = new AccountService();
    private final List<transaction> history = new ArrayList<>();

    public void deposit(account a, double amount) {
        accountService.deposit(a, amount);
        history.add(new transaction("DEPOT", amount, "-", a.getAccountnumber()));
    }

    public void withdraw(account a, double amount) {
        accountService.withdraw(a, amount);
        history.add(new transaction("RETRAIT", amount, a.getAccountnumber(), "-"));
    }

    public void transfer(account from, account to, double amount) {
        if (from == null || to == null || from == to)
            throw new IllegalArgumentException("Comptes invalides !");
        accountService.withdraw(from, amount);
        accountService.deposit(to, amount);
        history.add(new transaction("VIREMENT", amount, from.getAccountnumber(), to.getAccountnumber()));
    }

    public List<transaction> getHistory() { return history; }
}
