package esprit.canditature.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record JobDto(Long id, String name, String description, Boolean available, LocalDate date) {}
