package esprit.candidature.DTO;

public record Adress(Long id, String street,
                     String houseNumber, String zipCode, Long candidateId) {
}
