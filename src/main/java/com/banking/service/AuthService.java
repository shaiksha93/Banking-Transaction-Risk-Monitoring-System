package com.banking.service;

import com.banking.dao.AccountDAO;
import com.banking.entity.Account;
import com.banking.exception.AccountBlockedException;
import com.banking.exception.AuthenticationException;
import com.banking.exception.DatabaseException;
import com.banking.util.PinHasher;

/**
 * Authentication Service
 * Handles user authentication and account access
 */
public class AuthService {
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private AccountDAO accountDAO;

    public AuthService() {
        this.accountDAO = new AccountDAO();
    }

    /**
     * Authenticate user with account number and PIN
     * @param accountNumber Account number
     * @param pin PIN
     * @return Authenticated Account object
     * @throws AuthenticationException if authentication fails
     * @throws AccountBlockedException if account is blocked
     * @throws DatabaseException if database error occurs
     */
    public Account login(String accountNumber, String pin) 
            throws AuthenticationException, AccountBlockedException, DatabaseException {
        // Reset daily transfer limits if needed
        accountDAO.resetDailyTransferLimits();

        Account account = accountDAO.getAccountByAccountNumber(accountNumber);
        
        if (account == null) {
            throw new AuthenticationException("Invalid account number");
        }

        // Check if account is blocked
        if (account.getAccountStatus() == Account.AccountStatus.BLOCKED) {
            throw new AccountBlockedException("Account is blocked. Please contact customer service.");
        }

        // Verify PIN
        if (!PinHasher.verifyPin(pin, account.getPin())) {
            int failedAttempts = account.getFailedLoginAttempts() + 1;
            accountDAO.updateFailedLoginAttempts(accountNumber, failedAttempts);

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                accountDAO.blockAccount(accountNumber);
                throw new AccountBlockedException(
                    "Account blocked due to " + MAX_FAILED_ATTEMPTS + " failed login attempts. " +
                    "Please contact customer service."
                );
            }

            int remainingAttempts = MAX_FAILED_ATTEMPTS - failedAttempts;
            throw new AuthenticationException(
                "Invalid PIN. " + remainingAttempts + " attempt(s) remaining."
            );
        }

        // Successful login - reset failed attempts
        accountDAO.resetFailedLoginAttempts(accountNumber);
        
        // Refresh account data
        account = accountDAO.getAccountByAccountNumber(accountNumber);
        return account;
    }

    /**
     * Get account details
     * @param accountNumber Account number
     * @return Account object
     * @throws DatabaseException if database error occurs
     */
    public Account getAccountDetails(String accountNumber) throws DatabaseException {
        return accountDAO.getAccountByAccountNumber(accountNumber);
    }
}
