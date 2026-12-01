package esprit.canditature.feignClient;

import esprit.canditature.RemoteResourceNotFound;
import feign.codec.DecodeException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class JobFallbackFactory implements FallbackFactory<jobClient> {
    @Override
    public jobClient create(Throwable cause) {
        return id -> {
            if (cause instanceof RemoteResourceNotFound notFound) {
                throw notFound;
            }
            if (cause instanceof DecodeException invalidResponse) {
                throw invalidResponse;
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service JOB indisponible. Réessayez plus tard.", cause);
        };
    }
}
