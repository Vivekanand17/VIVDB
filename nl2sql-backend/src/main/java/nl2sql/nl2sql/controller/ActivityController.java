package nl2sql.nl2sql.controller;
import nl2sql.nl2sql.dto.activity.ActivityResponse; import nl2sql.nl2sql.model.AppUser; import nl2sql.nl2sql.repository.AppUserRepository; import nl2sql.nl2sql.security.AppUserDetails; import nl2sql.nl2sql.service.ActivityLogService; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/activity") public class ActivityController {
 private final ActivityLogService service; private final AppUserRepository users; public ActivityController(ActivityLogService service,AppUserRepository users){this.service=service;this.users=users;}
 @GetMapping public java.util.List<ActivityResponse> list(Authentication a){AppUser u=users.findByEmailIgnoreCase(((AppUserDetails)a.getPrincipal()).getUsername()).orElseThrow();return service.list(u).stream().map(ActivityResponse::from).toList();}
}
