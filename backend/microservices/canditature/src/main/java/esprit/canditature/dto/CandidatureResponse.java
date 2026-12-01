package esprit.canditature.dto;

import java.time.LocalDate;

public record CandidatureResponse(Long id, String motivation, LocalDate applicationDate,
                                  candidat candidate, JobResponse job) {
}
