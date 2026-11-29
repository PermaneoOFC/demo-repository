package permaneo.backEnd.exception;

import java.util.Map;
import java.time.format.DateTimeParseException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.*;
import org.springframework.dao.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<Map<String,Object>> erro(HttpStatus status,String mensagem) {
        return ResponseEntity.status(status).body(Map.of("status",status.value(),"erro",status.getReasonPhrase(),"mensagem",mensagem));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> status(ResponseStatusException e) {
        return erro(HttpStatus.valueOf(e.getStatusCode().value()),e.getReason()==null?"Falha na operação.":e.getReason());
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> argumento(IllegalArgumentException e) { return erro(HttpStatus.BAD_REQUEST,e.getMessage()==null?"Dados inválidos.":e.getMessage()); }
    @ExceptionHandler({MethodArgumentNotValidException.class,HandlerMethodValidationException.class,HttpMessageNotReadableException.class,
        DateTimeParseException.class,MethodArgumentTypeMismatchException.class,jakarta.validation.ConstraintViolationException.class,
        org.springframework.web.bind.MissingServletRequestParameterException.class})
    public ResponseEntity<?> entrada(Exception e) { return erro(HttpStatus.BAD_REQUEST,"Verifique os campos obrigatórios, formatos e limites."); }
    @ExceptionHandler({DataIntegrityViolationException.class,ConcurrencyFailureException.class})
    public ResponseEntity<?> conflito(Exception e) { return erro(HttpStatus.CONFLICT,"Registro duplicado, em uso ou modificado simultaneamente."); }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> proibido() { return erro(HttpStatus.FORBIDDEN,"Operação não autorizada."); }
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> banco(DataAccessException e) { return erro(HttpStatus.INTERNAL_SERVER_ERROR,"Não foi possível concluir a operação no banco."); }
}
