package vn.iotstar.vd3;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
class SessionExpiry {
    private final SessionRegistry registry;

    SessionExpiry(SessionRegistry registry) {
        this.registry = registry;
    }

    void afterCommit(String username) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (Object principal : registry.getAllPrincipals()) {
                    if (principal instanceof UserDetails user && user.getUsername().equals(username)) {
                        registry.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
                    }
                }
            }
        });
    }
}
