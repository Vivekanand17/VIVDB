package nl2sql.nl2sql.controller;

import jakarta.validation.Valid;
import nl2sql.nl2sql.dto.project.ProjectRequest;
import nl2sql.nl2sql.dto.project.ProjectResponse;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.model.Project;
import nl2sql.nl2sql.repository.AppUserRepository;
import nl2sql.nl2sql.repository.ProjectRepository;
import nl2sql.nl2sql.security.AppUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import nl2sql.nl2sql.service.ActivityLogService;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectRepository projects;
    private final AppUserRepository users;
    private final ActivityLogService activity;

    public ProjectController(ProjectRepository projects, AppUserRepository users, ActivityLogService activity) {
        this.projects = projects;
        this.users = users;
        this.activity = activity;
    }

    @GetMapping
    public List<ProjectResponse> list(Authentication authentication) {
        AppUser user = currentUser(authentication);
        return projects.findAllByOwnerIdOrderByUpdatedAtDesc(user.getId()).stream().map(ProjectResponse::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(Authentication authentication, @Valid @RequestBody ProjectRequest request) {
        Project project = new Project();
        project.setOwner(currentUser(authentication));
        project.setName(request.name().trim());
        project.setDescription(request.description());
        Project saved = projects.save(project); activity.record(project.getOwner(), "PROJECT_CREATED", "SUCCESS", saved.getName()); return ProjectResponse.from(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public ProjectResponse update(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        Project project = owned(authentication, id); project.setName(request.name().trim()); project.setDescription(request.description());
        Project saved = projects.save(project); activity.record(project.getOwner(), "PROJECT_UPDATED", "SUCCESS", saved.getName()); return ProjectResponse.from(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        Project project = projects.findById(id).orElseThrow(() -> new IllegalArgumentException("Project not found"));
        if (!project.getOwner().getId().equals(currentUser(authentication).getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Project does not belong to the current user");
        }
        projects.delete(project);
        activity.record(currentUser(authentication), "PROJECT_DELETED", "SUCCESS", String.valueOf(id));
    }

    private AppUser currentUser(Authentication authentication) {
        String email = ((AppUserDetails) authentication.getPrincipal()).getUsername();
        return users.findByEmailIgnoreCase(email).orElseThrow();
    }

    private Project owned(Authentication authentication, Long id) {
        Project project = projects.findById(id).orElseThrow(() -> new IllegalArgumentException("Project not found"));
        if (!project.getOwner().getId().equals(currentUser(authentication).getId())) throw new org.springframework.security.access.AccessDeniedException("Project does not belong to the current user");
        return project;
    }
}
