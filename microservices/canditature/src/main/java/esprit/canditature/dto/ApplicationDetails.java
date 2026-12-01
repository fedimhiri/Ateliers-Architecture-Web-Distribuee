package esprit.canditature.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
public record ApplicationDetails(Long id, Long candidateId, Long jobId, String motivation, LocalDate applicationDate, Candidate candidate, JobDto job) {}
