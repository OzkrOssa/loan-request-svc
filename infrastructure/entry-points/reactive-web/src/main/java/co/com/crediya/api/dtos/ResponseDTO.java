package co.com.crediya.api.dtos;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ResponseDTO<T> {
    private boolean success;
    private String message;
    private T data;
    private List<String> errors;
}