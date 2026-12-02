package esprit.canditature;

import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.service.ICandidatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
@Tag(name = "Candidatures", description = "Gestion des candidatures avec OpenFeign et Eureka")
public class CandidatureRestApi {

    private final ICandidatureService candidatureService;
    private final CandidatClient candidatClient;

    public CandidatureRestApi(ICandidatureService candidatureService,
                              CandidatClient candidatClient) {
        this.candidatureService = candidatureService;
        this.candidatClient = candidatClient;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    @GetMapping("/candidat/{id}")
    @Operation(summary = "Récupérer un candidat via OpenFeign (démonstration)")
    @ApiResponse(responseCode = "200", description = "Candidat trouvé")
    @ApiResponse(responseCode = "404", description = "Candidat introuvable")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/applications")
    @Operation(summary = "Lister les candidatures (filtres optionnels candidateId et jobId)")
    @ApiResponse(responseCode = "200", description = "Liste des candidatures")
    public List<CandidatureResponse> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return candidatureService.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    @Operation(summary = "Récupérer une candidature enrichie avec le candidat et le job")
    @ApiResponse(responseCode = "200", description = "Candidature trouvée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable")
    public CandidatureResponse findById(@PathVariable("id") Long id) {
        return candidatureService.findById(id);
    }

    @PostMapping("/applications")
    @Operation(summary = "Postuler à un job")
    @ApiResponse(responseCode = "201", description = "Candidature créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou date dans le futur")
    @ApiResponse(responseCode = "404", description = "Candidat ou job introuvable")
    @ApiResponse(responseCode = "409", description = "Job indisponible ou candidature déjà existante")
    public ResponseEntity<CandidatureResponse> create(@RequestBody CandidatureRequest request) {
        CandidatureResponse created = candidatureService.add(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/applications/{id}")
    @Operation(summary = "Modifier la motivation ou la date d'une candidature")
    @ApiResponse(responseCode = "200", description = "Candidature mise à jour")
    @ApiResponse(responseCode = "400", description = "Date dans le futur")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable")
    public CandidatureResponse update(@PathVariable("id") Long id,
                                      @RequestBody CandidatureRequest request) {
        return candidatureService.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    @Operation(summary = "Retirer une candidature")
    @ApiResponse(responseCode = "204", description = "Candidature supprimée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        candidatureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
