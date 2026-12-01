package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.candidature;
import esprit.canditature.feignClient.candidatClient;
import esprit.canditature.feignClient.jobClient;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class CandidatureService implements ICandidatureServices {
    private final CandidatureRepository repository;
    private final candidatClient candidateClient;
    private final jobClient jobs;

    public CandidatureService(CandidatureRepository repository, candidatClient candidateClient, jobClient jobs) {
        this.repository = repository;
        this.candidateClient = candidateClient;
        this.jobs = jobs;
    }

    public candidat candidate(long id) {
        candidat candidate = candidateClient.findById(id);
        if (candidate == null || candidate.id() == null) {
            throw invalidResponse();
        }
        return candidate;
    }

    public List<candidature> list(Long candidateId, Long jobId) {
        return repository.findMatching(candidateId, jobId);
    }

    public CandidatureResponse details(long id) {
        candidature application = find(id);
        return new CandidatureResponse(application.getId(), application.getMotivation(),
                application.getApplicationDate(), candidate(application.getCandidateId()),
                job(application.getJobId()));
    }

    public candidature create(CandidatureRequest request) {
        if (request.candidateId() == null || request.candidateId() <= 0
                || request.jobId() == null || request.jobId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "candidateId et jobId positifs requis");
        }
        validateMotivation(request.motivation());
        LocalDate date = request.applicationDate() == null ? LocalDate.now() : request.applicationDate();
        validateDate(date);
        candidate(request.candidateId());
        JobResponse job = job(request.jobId());
        if (!job.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Offre indisponible");
        }
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw duplicate();
        }

        candidature application = new candidature();
        application.setCandidateId(request.candidateId());
        application.setJobId(request.jobId());
        application.setMotivation(request.motivation());
        application.setApplicationDate(date);
        try {
            return repository.saveAndFlush(application);
        } catch (DataIntegrityViolationException exception) {
            if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
                throw duplicate();
            }
            throw exception;
        }
    }

    @Transactional
    public candidature update(long id, CandidatureUpdate request) {
        candidature application = find(id);
        if (request.motivation() != null) {
            validateMotivation(request.motivation());
            application.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            validateDate(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }
        return application;
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private JobResponse job(long id) {
        JobResponse job = jobs.findById(id);
        if (job == null || job.id() == null || job.available() == null) {
            throw invalidResponse();
        }
        return job;
    }

    private static ResponseStatusException invalidResponse() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Réponse du service distant incomplète");
    }

    private candidature find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private static void validateMotivation(String motivation) {
        if (motivation == null || motivation.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Motivation obligatoire");
        }
    }

    private static void validateDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de candidature ne peut pas être future");
        }
    }

    private static ResponseStatusException duplicate() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Ce candidat a déjà postulé à cette offre");
    }
}
