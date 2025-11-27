package com.example.demo.todo;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.exception.ServiceUnavailableException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TodoService {

    private final Map<Long, Todo> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public Todo createTodo(TodoRequest request) {
        validateTitle(request.getTitle());

        // 제목이 "error"면 강제로 500 에러 발생 (5xx 예시용)
        if ("error".equalsIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Simulated server error by title 'error'");
        }

        long id = idGenerator.incrementAndGet();
        Todo todo = new Todo(
                id,
                request.getTitle(),
                request.getDescription(),
                false,
                LocalDateTime.now()
        );
        store.put(id, todo);
        return todo;
    }

    public List<Todo> createTodosBulk(List<TodoRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("Todo list must not be empty");
        }

        // 5개 초과 시 503 에러 (ServiceUnavailable) 예시
        if (requests.size() > 5) {
            throw new ServiceUnavailableException("Too many todos in one request");
        }

        List<Todo> result = new ArrayList<>();
        for (TodoRequest request : requests) {
            result.add(createTodo(request));
        }
        return result;
    }

    public List<Todo> getAllTodos() {
        return new ArrayList<>(store.values());
    }

    public Todo getTodoById(Long id) {
        Todo todo = store.get(id);
        if (todo == null) {
            throw new NotFoundException("Todo not found with id: " + id);
        }
        return todo;
    }

    public Todo updateTodo(Long id, TodoRequest request) {
        Todo todo = getTodoById(id); // 없으면 NotFoundException

        validateTitle(request.getTitle());

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        return todo;
    }

    public Todo completeTodo(Long id) {
        Todo todo = getTodoById(id);

        if (todo.isCompleted()) {
            throw new BadRequestException("Todo is already completed");
        }

        todo.setCompleted(true);
        return todo;
    }

    public void deleteTodo(Long id) {
        Todo removed = store.remove(id);
        if (removed == null) {
            throw new NotFoundException("Todo not found with id: " + id);
        }
    }

    public void deleteAll() {
        store.clear();
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Title must not be empty");
        }
    }
}
