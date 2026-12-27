package nl2sql.nl2sql.controller;

import jakarta.validation.Valid;
import nl2sql.nl2sql.dto.TranslateRequest;
import nl2sql.nl2sql.dto.TranslateResponse;
import nl2sql.nl2sql.service.QueryHistoryService;
import nl2sql.nl2sql.service.TranslateService;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.security.AppUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/translate")
public class TranslateController {

    private static final Logger log = LoggerFactory.getLogger(TranslateController.class);

    private final TranslateService translateService;
    private final QueryHistoryService queryHistoryService;

    public TranslateController(TranslateService translateService, QueryHistoryService queryHistoryService) {
        this.translateService = translateService;
        this.queryHistoryService = queryHistoryService;
    }

    @PostMapping
    public ResponseEntity<TranslateResponse> translate(@Valid @RequestBody TranslateRequest request, Authentication authentication) {
        AppUser user = authentication != null && authentication.getPrincipal() instanceof AppUserDetails details ? details.getUser() : null;
        TranslateResponse response = translateService.translate(request, user);
        // With a saved connection the client executes the SQL next, and that execution is what gets recorded.
        if (user != null && request.connectionId() == null) recordGenerated(user, request, response);
        return ResponseEntity.ok(response);
    }

    private void recordGenerated(AppUser user, TranslateRequest request, TranslateResponse response) {
        if (response.warning() != null && !response.warning().isBlank()) return; // sql holds an error message, not SQL
        String sql = response.sql() == null || response.sql().isBlank() ? response.optimizedSql() : response.sql();
        if (sql == null || sql.isBlank()) return;
        try {
            queryHistoryService.save(user, null, request.text(), sql, QueryHistoryService.GENERATED, response.latencyMs(), 0);
        } catch (RuntimeException e) {
            log.error("Could not save query history", e);
        }
    }


    // ✅ Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }
}
