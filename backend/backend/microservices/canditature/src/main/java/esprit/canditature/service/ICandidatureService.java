package esprit.candidature.service;

import esprit.candidature.DTO.CandidatureRequest;
import esprit.candidature.DTO.CandidatureResponse;

import java.util.List;

public interface ICandidatureService {
    CandidatureResponse add(CandidatureRequest request);
    List<CandidatureResponse> findAll(Long candidateId, Long jobId);
    CandidatureResponse findById(Long id);
    CandidatureResponse update(Long id, CandidatureRequest request);
    void delete(Long id);
}