package com.example.demo.todo;

import com.example.demo.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    // 1) POST /api/todos - Todo 하나 생성 (201, 400, 500)
    @PostMapping
    public ResponseEntity<ApiResponse<Todo>> createTodo(@RequestBody TodoRequest request) {
        Todo created = todoService.createTodo(request);
        ApiResponse<Todo> body = ApiResponse.success(created, "Todo created");
        return ResponseEntity.status(HttpStatus.CREATED).body(body); // 201
    }

    // 2) POST /api/todos/bulk - 여러 개 생성 (201, 400, 503)
    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<Todo>>> createTodosBulk(@RequestBody List<TodoRequest> requests) {
        List<Todo> created = todoService.createTodosBulk(requests);
        ApiResponse<List<Todo>> body = ApiResponse.success(created, "Todos created in bulk");
        return ResponseEntity.status(HttpStatus.CREATED).body(body); // 201
    }

    // 3) GET /api/todos - 전체 조회 (200, 500 쿼리파라미터로 강제 에러)
    @GetMapping
    public ResponseEntity<ApiResponse<List<Todo>>> getAllTodos(
            @RequestParam(value = "causeError", required = false, defaultValue = "false") boolean causeError
    ) {
        if (causeError) {
            // 일부러 500 에러를 발생시켜 보는 용도
            throw new RuntimeException("Simulated server error from GET /api/todos");
        }

        List<Todo> todos = todoService.getAllTodos();
        ApiResponse<List<Todo>> body = ApiResponse.success(todos, "Todo list");
        return ResponseEntity.ok(body); // 200
    }

    // 4) GET /api/todos/{id} - 상세 조회 (200, 404)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Todo>> getTodoById(@PathVariable Long id) {
        Todo todo = todoService.getTodoById(id);
        ApiResponse<Todo> body = ApiResponse.success(todo, "Todo detail");
        return ResponseEntity.ok(body); // 200
    }

    // 5) PUT /api/todos/{id} - 전체 수정 (200, 400, 404)
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Todo>> updateTodo(@PathVariable Long id,
                                                        @RequestBody TodoRequest request) {
        Todo updated = todoService.updateTodo(id, request);
        ApiResponse<Todo> body = ApiResponse.success(updated, "Todo updated");
        return ResponseEntity.ok(body); // 200
    }

    // 6) PUT /api/todos/{id}/complete - 완료 처리 (200, 400, 404)
    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Todo>> completeTodo(@PathVariable Long id) {
        Todo completed = todoService.completeTodo(id);
        ApiResponse<Todo> body = ApiResponse.success(completed, "Todo completed");
        return ResponseEntity.ok(body); // 200
    }

    // 7) DELETE /api/todos/{id} - 하나 삭제 (200, 404)
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        ApiResponse<Void> body = ApiResponse.success(null, "Todo deleted");
        return ResponseEntity.ok(body); // 200
    }

    // 8) DELETE /api/todos - 전체 삭제 (200, 500 쿼리파라미터로 강제 에러)
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteAllTodos(
            @RequestParam(value = "causeError", required = false, defaultValue = "false") boolean causeError
    ) {
        if (causeError) {
            throw new RuntimeException("Simulated server error from DELETE /api/todos");
        }

        todoService.deleteAll();
        ApiResponse<Void> body = ApiResponse.success(null, "All todos deleted");
        return ResponseEntity.ok(body); // 200
    }
}
