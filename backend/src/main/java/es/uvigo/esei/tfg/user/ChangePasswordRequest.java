package es.uvigo.esei.tfg.user;

import java.io.Serializable;

public class ChangePasswordRequest implements Serializable {

    private String currentPassword;
    private String newPassword;

    public ChangePasswordRequest() {}

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

}