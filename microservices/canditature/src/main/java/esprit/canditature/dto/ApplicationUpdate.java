package esprit.canditature.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
public record ApplicationUpdate(@Size(max=4000) String motivation, @PastOrPresent LocalDate applicationDate) {}
