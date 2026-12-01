package esprit.candidature.service;

import esprit.candidature.DTO.Candidate;
import esprit.candidature.DTO.CandidatureRequest;
import esprit.candidature.DTO.CandidatureResponse;
import esprit.candidature.DTO.JobResponse;
import esprit.candidature.Entity.Candidature;
import esprit.candidature.feignClients.CandidatClient;
import esprit.candidature.feignClients.JobClient;
import esprit.candidature.Repository.CandidatureRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CandidatureService implements ICandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository candidatureRepository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.candidatureRepository = candidatureRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    // ---------- POST : règles 1 à 5 ----------
    @Override
    public CandidatureResponse add(CandidatureRequest request) {

        // Règle 5 : date pas dans le futur -> 400
        LocalDate date = request.applicationDate() != null
                ? request.applicationDate()
                : LocalDate.now();
        checkDateNotFuture(date);

        // Règle 1 : candidat existant (sinon FeignException.NotFound -> 404)
        Candidate candidate = candidatClient.findById(request.candidateId());

        // Règle 2 : job existant (sinon FeignException.NotFound -> 404)
        JobResponse job = jobClient.findById(request.jobId());

        // Règle 3 : job disponible -> sinon 409
        if (!job.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce job n'est plus disponible");
        }

        // Règle 4 : pas de doublon -> sinon 409
        if (candidatureRepository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à ce job");
        }

        Candidature candidature = new Candidature();
        candidature.setCandidateId(request.candidateId());
        candidature.setJobId(request.jobId());
        candidature.setMotivation(request.motivation());
        candidature.setApplicationDate(date);

        try {
            candidature = candidatureRepository.save(candidature);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à ce job");
        }

        return toResponse(candidature, candidate, job);
    }

    // ---------- GET liste (filtres optionnels) ----------
    @Override
    public List<CandidatureResponse> findAll(Long candidateId, Long jobId) {

        List<Candidature> list;
        if (candidateId != null) {
            list = candidatureRepository.findByCandidateId(candidateId);
        } else if (jobId != null) {
            list = candidatureRepository.findByJobId(jobId);
        } else {
            list = candidatureRepository.findAll();
        }

        // Si les deux filtres sont fournis, on applique le second en mémoire
        if (candidateId != null && jobId != null) {
            list = list.stream().filter(c -> c.getJobId().equals(jobId)).toList();
        }

        // Caches locaux : un même candidat ou job n'est demandé qu'une fois par requête
        Map<Long, Candidate> candidates = new HashMap<>();
        Map<Long, JobResponse> jobs = new HashMap<>();

        return list.stream()
                .map(c -> toResponse(
                        c,
                        candidates.computeIfAbsent(c.getCandidateId(), candidatClient::findById),
                        jobs.computeIfAbsent(c.getJobId(), jobClient::findById)))
                .toList();
    }

    // ---------- GET par id : 2 appels Feign ----------
    @Override
    public CandidatureResponse findById(Long id) {
        Candidature candidature = getOrThrow(id);
        return enrich(candidature);
    }

    // ---------- PUT : motivation et/ou date ----------
    @Override
    public CandidatureResponse update(Long id, CandidatureRequest request) {
        Candidature candidature = getOrThrow(id);

        if (request.motivation() != null && !request.motivation().isBlank()) {
            candidature.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            checkDateNotFuture(request.applicationDate());
            candidature.setApplicationDate(request.applicationDate());
        }

        candidature = candidatureRepository.save(candidature);
        return enrich(candidature);
    }

    // ---------- DELETE ----------
    @Override
    public void delete(Long id) {
        Candidature candidature = getOrThrow(id);
        candidatureRepository.delete(candidature);
    }

    // ---------- Méthodes privées ----------
    private Candidature getOrThrow(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Candidature introuvable : " + id));
    }

    private void checkDateNotFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de candidature ne peut pas être dans le futur");
        }
    }

    private CandidatureResponse enrich(Candidature c) {
        Candidate candidate = candidatClient.findById(c.getCandidateId());
        JobResponse job = jobClient.findById(c.getJobId());
        return toResponse(c, candidate, job);
    }

    private CandidatureResponse toResponse(Candidature c, Candidate candidate, JobResponse job) {
        return new CandidatureResponse(
                c.getId(),
                c.getMotivation(),
                c.getApplicationDate(),
                candidate,
                job);
    }
}