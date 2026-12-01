package feignvlient;

import esprit.canditature.dto.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "candidate")
public interface candidatclient{
     @GetMapping("mic1/candidates/{id}")
     Candidate findCandidateById(@PathVariable("id") Long id);
}
