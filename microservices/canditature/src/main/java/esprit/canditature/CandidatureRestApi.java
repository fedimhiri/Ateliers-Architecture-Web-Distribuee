package esprit.canditature;
import esprit.canditature.dto.*;
import esprit.canditature. Service.ApplicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {
    private final ApplicationService service;
    public CandidatureRestApi(ApplicationService service){this.service=service;}
    @Value("${server.port}") private int port;
    @GetMapping("/hello") public String sayHello(){return "Hello Im microservice 3! Port: "+port;}
    @GetMapping("/candidat/{id}") public Candidate getCandidat(@PathVariable @Positive Long id){return service.candidate(id);}
    @GetMapping("/applications") public List<ApplicationResponse> list(@RequestParam(required=false) @Positive Long candidateId,@RequestParam(required=false) @Positive Long jobId){return service.list(candidateId,jobId);}
    @GetMapping("/applications/{id}") public ApplicationDetails details(@PathVariable @Positive Long id){return service.details(id);}
    @PostMapping("/applications") public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request){
        ApplicationResponse result=service.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(result.id()).toUri()).body(result);
    }
    @PutMapping("/applications/{id}") public ApplicationResponse update(@PathVariable @Positive Long id,@Valid @RequestBody ApplicationUpdate request){return service.update(id,request);}
    @DeleteMapping("/applications/{id}") public ResponseEntity<Void> delete(@PathVariable @Positive Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
