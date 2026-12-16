package vn.io.vutiendat3601.snipbin.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class DefaultExceptionHandler {
  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<?> handleConflictException(ConflictException e) {
    log.error("Handled ConflictException: {}", e.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT).build();
  }

  @ExceptionHandler({PasteNotFoundException.class})
  public ResponseEntity<?> handleNotFoundException(RuntimeException e) {
    log.error("Handled [NotFoundException]: {}", e.getMessage());
    return ResponseEntity.notFound().build();
  }
}
