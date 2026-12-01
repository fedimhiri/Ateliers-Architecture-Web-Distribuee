package esprit.canditature;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RemoteErrorHandler {
    @ExceptionHandler(RemoteResourceNotFound.class)
    public ProblemDetail remoteNotFound(RemoteResourceNotFound exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail notFound() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Candidat ou offre introuvable");
    }

    @ExceptionHandler(DecodeException.class)
    public ProblemDetail invalidResponse() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Réponse du service distant illisible");
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail unavailable() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible");
    }
}
