package esprit.canditature.dto;

public record address(Long id, String street,
                      String houseNumber, String zipCode, Long candidateId) {
}
