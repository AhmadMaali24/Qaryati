package ps.qaryati.api;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice(basePackages = "ps.qaryati")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (ex instanceof MethodArgumentTypeMismatchException argument
                && (argument.getRequiredType() == int.class || argument.getRequiredType() == long.class)) {
            String detail = "Parameter '" + argument.getName() + "' must be an integer.";
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
            return handleExceptionInternal(ex, problem, headers, status, request);
        }
        return super.handleTypeMismatch(ex, headers, status, request);
    }
}
