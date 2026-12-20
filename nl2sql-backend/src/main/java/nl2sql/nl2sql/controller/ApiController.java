package nl2sql.nl2sql.controller;

import nl2sql.nl2sql.dto.*;
import nl2sql.nl2sql.service.*;
import nl2sql.nl2sql.model.DatabaseType;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private DatabaseService dbConnectionService;

    @Autowired
    private TranslateService translateService;

    @Autowired
    private ExecuteService executeService;

    // ✅ 1. Test connection
    @PostMapping("/connect")
    public ApiResponse connect(@Valid @RequestBody DatabaseConnectionRequest req) {
        boolean ok = dbConnectionService.testConnection(
                DatabaseType.from(req.dbType()), req.host(), req.port(), req.database(), req.username(), req.password()
        );
        return new ApiResponse(ok, ok ? "Connected successfully" : "Connection failed", null, null);
    }

    // ✅ 2. Translate natural language → SQL
//    @PostMapping("/translate")
//    public TranslateResponse translate(@RequestBody TranslateRequest req) {
//        return translateService.translate(req);
//    }

    // ✅ 3. Execute SQL on database
    @PostMapping("/execute")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public ExecuteResponse execute(@Valid @RequestBody ExecuteRequest req, Authentication authentication) {
        AppUser user = authentication != null && authentication.getPrincipal() instanceof AppUserDetails details ? details.getUser() : null;
        return executeService.executeQuery(req, user);
    }
}
