package com.curechain.service;

/**
 * Tracks consecutive failed login attempts per email address.
 * On 5 failures the account is locked for a configurable duration.
 */
public interface LoginAttemptService {

    /** Record a failed login — increments counter and locks if threshold reached */
    void loginFailed(String email);

    /** Reset the counter and clear any lock on successful login */
    void loginSucceeded(String email);

    /** True if the account is currently locked (lock has not yet expired) */
    boolean isLocked(String email);
}
