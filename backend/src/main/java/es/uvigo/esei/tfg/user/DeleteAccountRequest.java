package es.uvigo.esei.tfg.user;

import java.io.Serializable;

public class DeleteAccountRequest implements Serializable {

    private String currentPassword;

    public DeleteAccountRequest() {}

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

}