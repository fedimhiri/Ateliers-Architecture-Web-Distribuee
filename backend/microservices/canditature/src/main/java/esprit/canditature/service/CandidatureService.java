package esprit.canditature.service;

import esprit.canditature.feignClient.candidatClient;
import esprit.canditature.feignClient.jobClient;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidatureService implements ICandidatureServices {

    private final CandidatureRepository candidatureRepository;
    private final candidatClient candidatClient;
    private final jobClient jobClient;

    public CandidatureService(
            CandidatureRepository candidatureRepository,
            candidatClient candidatClient,
            jobClient jobClient) {

        this.candidatureRepository = candidatureRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }
}