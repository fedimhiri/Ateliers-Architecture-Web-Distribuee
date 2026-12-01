package feignvlient;



import esprit.canditature.dto.JobResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="JOB")
public interface jobclient {
    @GetMapping("/api/jobs/{id}")
    JobResponse findByID(@PathVariable("id") long id);

}
