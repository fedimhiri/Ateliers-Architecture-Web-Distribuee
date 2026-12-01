package esprit.canditature.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name ="CANDITATURE")
public interface candidatClient {
    @GetMapping("/api/candidates/{id}")
    candidatClient findById(@PathVariable("id") int id );
}
