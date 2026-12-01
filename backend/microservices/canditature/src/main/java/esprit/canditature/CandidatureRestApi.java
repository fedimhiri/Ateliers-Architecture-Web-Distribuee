package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.entity.candidature;
import esprit.canditature.service.CandidatureService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {
    private final CandidatureService service;

    public CandidatureRestApi(CandidatureService service) {
        this.service = service;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    @GetMapping("/candidat/{id}")
    public candidat getCandidat(@PathVariable long id) {
        return service.candidate(id);
    }

    @GetMapping("/applications")
    public List<candidature> list(@RequestParam(required = false) Long candidateId,
                                  @RequestParam(required = false) Long jobId) {
        return service.list(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse details(@PathVariable long id) {
        return service.details(id);
    }

    @PostMapping("/applications")
    @ApiResponse(responseCode = "201", description = "Candidature créée",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = candidature.class)))
    @ApiResponse(responseCode = "400", description = "Données de candidature invalides", content = @Content)
    @ApiResponse(responseCode = "404", description = "Candidat ou offre introuvable", content = @Content)
    @ApiResponse(responseCode = "409", description = "Offre indisponible ou candidature en double", content = @Content)
    @ApiResponse(responseCode = "502", description = "Réponse distante illisible", content = @Content)
    @ApiResponse(responseCode = "503", description = "Service distant indisponible", content = @Content)
    public ResponseEntity<candidature> create(@RequestBody CandidatureRequest request) {
        candidature application = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(application.getId()).toUri();
        return ResponseEntity.created(location).body(application);
    }

    @PutMapping("/applications/{id}")
    public candidature update(@PathVariable long id, @RequestBody CandidatureUpdate request) {
        return service.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
