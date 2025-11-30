package ma.ensaf.todo.controller;

import ma.ensaf.todo.entity.Todo;
import ma.ensaf.todo.entity.User;
import ma.ensaf.todo.repository.TodoRepository;
import ma.ensaf.todo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final UserRepository userRepo;
    private final TodoRepository todoRepo;
    public DataLoader(UserRepository userRepo, TodoRepository todoRepo) {
        this.userRepo = userRepo;
        this.todoRepo = todoRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepo.count() == 0) {
            User admin = userRepo.save(new User("admin", "ADMIN"));
            User u1 = userRepo.save(new User("alice", "USER"));
            User u2 = userRepo.save(new User("bob", "USER"));

            todoRepo.save(new Todo("Acheter du lait"));
            todoRepo.save(new Todo("Mettre à jour README"));
            Todo t3 = new Todo("Faire les devoirs");
            t3.setAssignedUser(u1);
            todoRepo.save(t3);
        }
    }
}
