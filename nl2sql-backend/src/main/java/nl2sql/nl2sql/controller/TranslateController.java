package nl2sql.nl2sql.controller;

import jakarta.validation.Valid;
import nl2sql.nl2sql.dto.TranslateRequest;
import nl2sql.nl2sql.dto.TranslateResponse;
import nl2sql.nl2sql.service.TranslateService;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/translate")
public class TranslateController {

    private final TranslateService translateService;

    public TranslateController(TranslateService translateService) {
        this.translateService = translateService;
    }

    @PostMapping
    public ResponseEntity<TranslateResponse> translate(@Valid @RequestBody TranslateRequest request, Authentication authentication) {
        AppUser user = authentication != null && authentication.getPrincipal() instanceof AppUserDetails details ? details.getUser() : null;
        TranslateResponse response = translateService.translate(request, user);
        return ResponseEntity.ok(response);
    }


    // ✅ Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }
}
