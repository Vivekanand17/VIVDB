package nl2sql.nl2sql.controller;

import jakarta.validation.Valid;
import nl2sql.nl2sql.dto.connection.DatabaseConnectionRequest;
import nl2sql.nl2sql.dto.connection.DatabaseConnectionResponse;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.security.AppUserDetails;
import nl2sql.nl2sql.service.ConnectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/connections")
public class ConnectionController {
    private final ConnectionService service;
    public ConnectionController(ConnectionService service) { this.service = service; }
    private AppUser user(Authentication authentication) { return ((AppUserDetails) authentication.getPrincipal()).getUser(); }
    @GetMapping public ResponseEntity<?> list(Authentication auth) { return ResponseEntity.ok(service.list(user(auth))); }
    @PostMapping("/test") public ResponseEntity<?> test(@Valid @RequestBody DatabaseConnectionRequest request) throws Exception { service.test(request); return ResponseEntity.ok(java.util.Map.of("success", true, "message", "Connection successful")); }
    @PostMapping public ResponseEntity<DatabaseConnectionResponse> save(Authentication auth, @Valid @RequestBody DatabaseConnectionRequest request) { return ResponseEntity.ok(service.save(user(auth), request)); }
    @PutMapping("/{id}") public ResponseEntity<DatabaseConnectionResponse> update(Authentication auth, @PathVariable Long id, @Valid @RequestBody DatabaseConnectionRequest request) { return ResponseEntity.ok(service.update(user(auth), id, request)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) { service.delete(user(auth), id); return ResponseEntity.noContent().build(); }
    @GetMapping("/{id}/schema") public ResponseEntity<?> schema(Authentication auth, @PathVariable Long id) throws Exception { return ResponseEntity.ok(service.schema(user(auth), id)); }
}
