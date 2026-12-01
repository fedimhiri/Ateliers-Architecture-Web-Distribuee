package esprit.canditature.exception;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail missing(FeignException ex){return problem(HttpStatus.NOT_FOUND,"Candidate or job not found");}
    @ExceptionHandler(DecodeException.class)
    public ProblemDetail decode(DecodeException ex){return problem(HttpStatus.BAD_GATEWAY,"Invalid upstream JSON response");}
    @ExceptionHandler(RetryableException.class)
    public ProblemDetail retry(RetryableException ex){return problem(HttpStatus.SERVICE_UNAVAILABLE,"Remote service unavailable");}
    @ExceptionHandler(FeignException.class)
    public ProblemDetail remote(FeignException ex){return ex.status()==503 || ex.status()<0 ? problem(HttpStatus.SERVICE_UNAVAILABLE,"Remote service unavailable") : problem(HttpStatus.BAD_GATEWAY,"Remote service returned an unexpected response");}
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail business(ResponseStatusException ex){return ex.getBody();}
    @ExceptionHandler({MethodArgumentNotValidException.class,HandlerMethodValidationException.class,HttpMessageNotReadableException.class})
    public ProblemDetail invalid(Exception ex){return problem(HttpStatus.BAD_REQUEST,"Invalid request data");}
    private ProblemDetail problem(HttpStatus status,String detail){return ProblemDetail.forStatusAndDetail(status,detail);}
}
