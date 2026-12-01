package esprit.canditature.Service;
import esprit.canditature.dto.*;
import esprit.canditature.Entity.Application;
import esprit.canditature.feignClient.*;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDate;
import java.util.List;
@Service
public class ApplicationService {
    private final ApplicationRepository repo;
    private final CandidatClient candidates;
    private final JobClient jobs;
    public ApplicationService(ApplicationRepository repo,CandidatClient candidates,JobClient jobs){this.repo=repo;this.candidates=candidates;this.jobs=jobs;}
    public Candidate candidate(Long id){
        Candidate value=candidates.findById(id);
        if(value==null || !id.equals(value.id())) throw error(HttpStatus.BAD_GATEWAY,"Invalid candidate response");
        return value;
    }
    private JobDto job(Long id){
        JobDto value=jobs.findById(id);
        if(value==null || !id.equals(value.id()) || value.available()==null) throw error(HttpStatus.BAD_GATEWAY,"Invalid job response");
        return value;
    }
    public ApplicationResponse create(ApplicationRequest request){
        candidate(request.candidateId());
        JobDto job=job(request.jobId());
        if(!job.available()) throw error(HttpStatus.CONFLICT,"Job is closed");
        if(repo.existsByCandidateIdAndJobId(request.candidateId(),request.jobId())) throw error(HttpStatus.CONFLICT,"Application already exists");
        LocalDate date=request.applicationDate()==null?LocalDate.now():request.applicationDate();
        validateDate(date);
        try {
            return response(repo.saveAndFlush(new Application(request.candidateId(),request.jobId(),request.motivation().strip(),date)));
        } catch(DataIntegrityViolationException ex){
            if(repo.existsByCandidateIdAndJobId(request.candidateId(),request.jobId())) throw error(HttpStatus.CONFLICT,"Application already exists");
            throw ex;
        }
    }
    public List<ApplicationResponse> list(Long candidateId,Long jobId){
        List<Application> values;
        if(candidateId!=null && jobId!=null) values=repo.findByCandidateIdAndJobIdOrderByIdDesc(candidateId,jobId);
        else if(candidateId!=null) values=repo.findByCandidateIdOrderByIdDesc(candidateId);
        else if(jobId!=null) values=repo.findByJobIdOrderByIdDesc(jobId);
        else values=repo.findAll(Sort.by(Sort.Direction.DESC,"id"));
        return values.stream().map(ApplicationService::response).toList();
    }
    public ApplicationDetails details(Long id){
        Application a=find(id);
        return new ApplicationDetails(a.getId(),a.getCandidateId(),a.getJobId(),a.getMotivation(),a.getApplicationDate(),candidate(a.getCandidateId()),job(a.getJobId()));
    }
    @Transactional
    public ApplicationResponse update(Long id,ApplicationUpdate request){
        Application a=find(id);
        if(request.motivation()==null && request.applicationDate()==null) throw error(HttpStatus.BAD_REQUEST,"Provide motivation or applicationDate");
        if(request.motivation()!=null){
            if(request.motivation().isBlank()) throw error(HttpStatus.BAD_REQUEST,"Motivation is required");
            a.setMotivation(request.motivation().strip());
        }
        if(request.applicationDate()!=null){validateDate(request.applicationDate());a.setApplicationDate(request.applicationDate());}
        return response(a);
    }
    @Transactional
    public void delete(Long id){repo.delete(find(id));}
    private Application find(Long id){return repo.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Application not found"));}
    private static void validateDate(LocalDate date){if(date.isAfter(LocalDate.now())) throw error(HttpStatus.BAD_REQUEST,"Application date cannot be in the future");}
    private static ApplicationResponse response(Application a){return new ApplicationResponse(a.getId(),a.getCandidateId(),a.getJobId(),a.getMotivation(),a.getApplicationDate());}
    private static ResponseStatusException error(HttpStatus status,String reason){return new ResponseStatusException(status,reason);}
}
