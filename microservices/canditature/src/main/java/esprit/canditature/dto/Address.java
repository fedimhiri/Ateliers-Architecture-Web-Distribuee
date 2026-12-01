package esprit.canditature.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record Address(Long id, String street, String houseNumber, String zipCode, Long candidateId) {}
