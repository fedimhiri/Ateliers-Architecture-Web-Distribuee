package esprit.canditature.feignClient;

import esprit.canditature.RemoteResourceNotFound;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public class RemoteFeignErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaults = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        Exception cause = defaults.decode(methodKey, response);
        if (response.status() == 404) {
            return new RemoteResourceNotFound(cause);
        }
        return cause;
    }
}
