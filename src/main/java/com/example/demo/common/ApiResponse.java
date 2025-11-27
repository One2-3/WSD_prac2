package com.example.demo.common;

public class ApiResponse<T> {

    private String status;   // "success" or "error"
    private T data;          // 실제 응답 데이터
    private String message;  // 사람이 읽을 설명
    private String errorCode; // 에러일 때 코드 (예: TODO_NOT_FOUND)

    public ApiResponse() {
    }

    public ApiResponse(String status, T data, String message, String errorCode) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.errorCode = errorCode;
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>("success", data, message, null);
    }

    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<>("error", null, message, errorCode);
    }

    // Getter / Setter

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
