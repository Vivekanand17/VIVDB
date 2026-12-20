package nl2sql.nl2sql.controller;
import nl2sql.nl2sql.dto.history.*; import nl2sql.nl2sql.model.AppUser; import nl2sql.nl2sql.repository.AppUserRepository; import nl2sql.nl2sql.security.AppUserDetails; import nl2sql.nl2sql.service.QueryHistoryService; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/query-history") public class QueryHistoryController {
 private final QueryHistoryService service; private final AppUserRepository users; public QueryHistoryController(QueryHistoryService service,AppUserRepository users){this.service=service;this.users=users;}
 private AppUser user(Authentication a){return users.findByEmailIgnoreCase(((AppUserDetails)a.getPrincipal()).getUsername()).orElseThrow();}
 @GetMapping public java.util.List<QueryHistoryResponse> list(Authentication a,@RequestParam(required=false) String search,@RequestParam(defaultValue="false") boolean bookmarked){return service.list(user(a),search,bookmarked);}
 @PatchMapping("/{id}/bookmark") public QueryHistoryResponse bookmark(Authentication a,@PathVariable Long id,@RequestParam boolean value){return service.bookmark(user(a),id,value);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable Long id){service.delete(user(a),id);}
}
