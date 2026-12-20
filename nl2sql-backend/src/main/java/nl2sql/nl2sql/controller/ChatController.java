package nl2sql.nl2sql.controller;
import jakarta.validation.Valid; import nl2sql.nl2sql.dto.chat.*; import nl2sql.nl2sql.model.AppUser; import nl2sql.nl2sql.repository.AppUserRepository; import nl2sql.nl2sql.security.AppUserDetails; import nl2sql.nl2sql.service.ChatService; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/chats") public class ChatController {
 private final ChatService service; private final AppUserRepository users; public ChatController(ChatService service,AppUserRepository users){this.service=service;this.users=users;}
 private AppUser user(Authentication a){return users.findByEmailIgnoreCase(((AppUserDetails)a.getPrincipal()).getUsername()).orElseThrow();}
 @GetMapping public java.util.List<ChatResponse> list(Authentication a){return service.list(user(a));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ChatResponse create(Authentication a,@Valid @RequestBody ChatRequest r){return service.create(user(a),r);}
 @GetMapping("/{id}") public ChatResponse get(Authentication a,@PathVariable Long id){return service.get(user(a),id);}
 @PostMapping("/{id}/messages") public ChatResponse message(Authentication a,@PathVariable Long id,@Valid @RequestBody MessageRequest r){return service.addMessage(user(a),id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable Long id){service.delete(user(a),id);}
}
