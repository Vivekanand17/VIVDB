package nl2sql.nl2sql;

import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.model.Role;
import nl2sql.nl2sql.security.AppUserDetails;
import nl2sql.nl2sql.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.*;

class Phase5SecurityTests {
    @Test
    void roleAuthoritiesAreMappedForRbac() {
        AppUser admin = new AppUser();
        admin.setRole(Role.ADMIN);
        assertTrue(new AppUserDetails(admin).getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        AppUser viewer = new AppUser();
        viewer.setRole(Role.VIEWER);
        assertTrue(new AppUserDetails(viewer).getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_VIEWER")));
    }

    @Test
    void notificationSubscriptionIsCreatedAndUnknownUsersAreIgnored() {
        NotificationService notifications = new NotificationService();
        SseEmitter emitter = notifications.subscribe(42L);
        assertNotNull(emitter);
        assertDoesNotThrow(() -> notifications.publish(null, "activity", "ignored"));
        emitter.complete();
    }
}
