package esprit.canditature;

public class RemoteResourceNotFound extends RuntimeException {
    public RemoteResourceNotFound(Throwable cause) {
        super("Candidat ou offre introuvable", cause);
    }
}
