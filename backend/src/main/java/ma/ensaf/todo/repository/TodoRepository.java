package ma.ensaf.todo.repository;

import ma.ensaf.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import ma.ensaf.todo.entity.Todo;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByAssignedUserIsNull();
    List<Todo> findByAssignedUser(User user);
}
