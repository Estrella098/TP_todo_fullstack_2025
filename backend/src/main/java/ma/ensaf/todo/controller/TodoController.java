package ma.ensaf.todo.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ma.ensaf.todo.entity.User;
import ma.ensaf.todo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaf.todo.entity.Todo;
import ma.ensaf.todo.service.TodoService;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService service;
    private final UserService userservice;

    public static class TaskDTO {
        public Long id;
        public String title;
        public boolean completed;
        public Long assignedUserId;
        public String assignedUsername;
    }

    private TaskDTO toDTO(Todo t) {
        TaskDTO d = new TaskDTO();
        d.id = t.getId();
        d.title = t.getTitle();
        d.completed = t.isCompleted();
        if (t.getAssignedUser() != null) {
            d.assignedUserId = t.getAssignedUser().getId();
            d.assignedUsername = t.getAssignedUser().getUsername();
        }
        return d;
    }

    @GetMapping
    public List<Todo> findAll() {
        return service.findAll();
    }

    @GetMapping("/unassigned")
    public List<TaskDTO> getUnassignedTasks() {
        return service.findUnassigned().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo create(@Valid @RequestBody Todo todo) {
        return service.create(todo);
    }

    @PutMapping("/{id}")
    public Todo update(@PathVariable Long id, @Valid @RequestBody Todo todo) {
        return service.update(id, todo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @PutMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<TaskDTO> assignTask(@PathVariable Long taskId, @PathVariable Long userId) {
        try {
            Todo t = service.assignTask(taskId, userId);
            return ResponseEntity.ok(toDTO(t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{taskId}/unassign")
    public ResponseEntity<TaskDTO> unassignTask(@PathVariable Long taskId) {
        try {
            Todo t = service.unassignTask(taskId);
            return ResponseEntity.ok(toDTO(t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/users")
    public List<Map<String,Object>> getUsersWithTasks() {
        List<User> users = userservice.findAll();
        List<Map<String,Object>> out = new ArrayList<>();
        for (User u : users) {
            Map<String,Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("role", u.getRole());
            List<TaskDTO> tasks = service.findByAssignedUser(u).stream().map(this::toDTO).collect(Collectors.toList());
            m.put("tasks", tasks);
            out.add(m);
        }
        return out;
    }
}
