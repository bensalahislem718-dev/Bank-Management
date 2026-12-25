package service;

import java.util.*;
import bank.account;

public class AccountService {
    private final Map<String, account> accounts = new HashMap<>();

    public void add(account a) {
        if (accounts.containsKey(a.getAccountnumber()))
            throw new IllegalArgumentException("Account already exists.");
        accounts.put(a.getAccountnumber(), a);
    }

    public account find(String number) { return accounts.get(number); }

    public int count() { return accounts.size(); }

    public void deposit(account a, double amount) {
        if (!(amount > 0))
            throw new IllegalArgumentException("Invalid amount!");
        a.setBalance(a.getBalance() + amount);
    }

    public void withdraw(account a, double amount) {
        if (!(amount > 0))
            throw new IllegalArgumentException("Invalid amount!");
        if (amount > a.getBalance())
            throw new IllegalArgumentException("Insufficient balance!");
        a.setBalance(a.getBalance() - amount);
    }
    public boolean hasAccounts(String clientId) {
        for (account a : accounts.values()) {
            if (a.getOwner().getId().equals(clientId)) return true;
        }
        return false;
    }
    public void remove(String number) {
        accounts.remove(number);
    }

    public int nextId() {
        int max = 0;
        for (account a : accounts.values()) max = Math.max(max, a.getAccountId());
        return max + 1;
    }
}