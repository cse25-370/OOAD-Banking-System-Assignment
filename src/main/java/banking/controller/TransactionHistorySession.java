
package banking.controller;

import banking.Account;

public final class TransactionHistorySession {

    private static Account selectedAccount;

    private TransactionHistorySession() {
    }

    public static void setSelectedAccount(Account account) {
        selectedAccount = account;
    }

    public static Account getSelectedAccount() {
        return selectedAccount;
    }

    public static void clear() {
        selectedAccount = null;
    }
}
