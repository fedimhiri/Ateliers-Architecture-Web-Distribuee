package esprit.canditature.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "JOB")
public interface jobClient {
    @GetMapping("/api/jobs/{id}")
    jobClient findById(@PathVariable("id") Long id);

}
