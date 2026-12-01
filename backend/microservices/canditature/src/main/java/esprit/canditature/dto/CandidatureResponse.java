package esprit.canditature.dto;

import com.awd.candidat.entity.Candidate;

import java.time.LocalDate;

public record CandidatureResponse(Long id, String motivation, LocalDate applicationDate,
                                  Candidate candidate, JobResponse job) {
}
