package ma.ensaf.todo.service;

import java.util.List;

import ma.ensaf.todo.entity.User;
import ma.ensaf.todo.repository.UserRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.todo.entity.Todo;
import ma.ensaf.todo.repository.TodoRepository;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;

    private final UserRepository userRepo;

    public List<Todo> findAll() {
        return todoRepository.findAll();
    }

    public Todo create(Todo todo) {
        return todoRepository.save(todo);
    }

    public Todo update(Long id, Todo todo) {
        todo.setId(id);
        return todoRepository.save(todo);
    }

    public List<Todo> findUnassigned() { return todoRepository.findByAssignedUserIsNull(); }

    public void delete(Long id) {
        todoRepository.deleteById(id);
    }

    public Todo findById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
    }

    public Todo assignTask(Long taskId, Long userId) {
        Todo todo = todoRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        todo.setAssignedUser(user);
        return todoRepository.save(todo);
    }

    public Todo unassignTask(Long taskId) {
        Todo todo = todoRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
        todo.setAssignedUser(null);
        return todoRepository.save(todo);
    }

    public List<Todo> findByAssignedUser(User user) {
        return todoRepository.findByAssignedUser(user);
    }
}
