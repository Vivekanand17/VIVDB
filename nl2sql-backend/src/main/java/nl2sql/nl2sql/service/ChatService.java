package nl2sql.nl2sql.service;
import nl2sql.nl2sql.dto.chat.*; import nl2sql.nl2sql.model.*; import nl2sql.nl2sql.repository.*; import org.springframework.stereotype.Service; import java.util.*;
@Service public class ChatService {
 private final ChatRepository chats; private final ChatMessageRepository messages; private final ProjectRepository projects; private final ActivityLogService activity;
 public ChatService(ChatRepository chats, ChatMessageRepository messages, ProjectRepository projects, ActivityLogService activity) { this.chats=chats; this.messages=messages; this.projects=projects; this.activity=activity; }
 public List<ChatResponse> list(AppUser user) { return chats.findAllByUserIdOrderByUpdatedAtDesc(user.getId()).stream().map(c -> ChatResponse.from(c, List.of())).toList(); }
 public ChatResponse get(AppUser user, Long id) { Chat c = owned(user,id); return ChatResponse.from(c, messages.findAllByChatIdOrderByCreatedAtAsc(id).stream().map(ChatResponse.MessageResponse::from).toList()); }
 public ChatResponse create(AppUser user, ChatRequest request) { Chat c=new Chat(); c.setUser(user); c.setTitle(request.title().trim()); if(request.projectId()!=null)c.setProject(projects.findById(request.projectId()).filter(p->p.getOwner().getId().equals(user.getId())).orElseThrow(()->new IllegalArgumentException("Project not found"))); Chat saved=chats.save(c); activity.record(user,"CHAT_CREATED","SUCCESS",saved.getTitle()); return get(user,saved.getId()); }
 public ChatResponse addMessage(AppUser user, Long id, MessageRequest request) { Chat c=owned(user,id); ChatMessage m=new ChatMessage(); m.setChat(c); m.setRole(request.role().trim().toLowerCase()); m.setContent(request.content()); messages.save(m); chats.save(c); activity.record(user,"CHAT_MESSAGE_ADDED","SUCCESS",null); return get(user,id); }
 public void delete(AppUser user, Long id) { chats.delete(owned(user,id)); activity.record(user,"CHAT_DELETED","SUCCESS",String.valueOf(id)); }
 private Chat owned(AppUser u,Long id){return chats.findByIdAndUserId(id,u.getId()).orElseThrow(()->new IllegalArgumentException("Chat not found"));}
}
