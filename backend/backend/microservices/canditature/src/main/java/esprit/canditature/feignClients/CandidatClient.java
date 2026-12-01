package esprit.candidature.feignClients;

import esprit.candidature.DTO.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CANDIDAT")
public interface CandidatClient {

    @GetMapping("/mic1/candidates/{id}")
    Candidate findById(@PathVariable("id") Long id);



}
