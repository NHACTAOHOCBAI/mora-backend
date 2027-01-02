package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
@Slf4j
public class VerificationDelivery {
    private final UserRepository users;
    private final EmailVerification verification;
    private final Executor executor;

    public VerificationDelivery(UserRepository users, EmailVerification verification,
                                @Qualifier("passwordRecoveryExecutor") Executor executor) {
        this.users = users;
        this.verification = verification;
        this.executor = executor;
    }

    public void enqueue(String email) {
        try {
            executor.execute(() -> deliver(email));
        } catch (RejectedExecutionException busy) {
            log.warn("Email verification queue full");
        }
    }

    private void deliver(String email) {
        try {
            users.findByEmailIgnoreCase(email)
                    .filter(user -> user.isActive() && user.getEmailVerifiedAt() == null)
                    .ifPresent(user -> verification.send(user.getId()));
        } catch (AppException error) {
            if (error.getErrorCode() != ErrorCode.RECOVERY_RATE_LIMITED)
                log.warn("Email verification unavailable");
        } catch (RuntimeException error) {
            log.error("Email verification failed ({})", error.getClass().getSimpleName());
        }
    }
}
