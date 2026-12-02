package es.uvigo.esei.tfg.user;

import java.io.Serializable;

public class UpdateEmailRequest implements Serializable {

    private String email;
    private String currentPassword;

    public UpdateEmailRequest() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

}