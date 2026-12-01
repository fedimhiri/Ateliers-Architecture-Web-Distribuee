package esprit.candidature.DTO;

import org.springframework.ws.soap.addressing.server.annotation.Address;

public record Candidate(Long id, String firstName, String lastName, String email, Address address) {

}
