package esprit.candidature.DTO;
import java.time.LocalDate;

public record CategoryResponse(Long id, String name, String description, Boolean available,
                               LocalDate date, CategoryResponse category) {
}
