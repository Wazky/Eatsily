package es.uvigo.esei.tfg.common.exceptions;

/**
 * Thrown when a requested resource does not exist or the requester is not allowed to know it
 * exists (e.g. another user's private library). Resources map it to 404 Not Found.
 */
public class NotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }

}
