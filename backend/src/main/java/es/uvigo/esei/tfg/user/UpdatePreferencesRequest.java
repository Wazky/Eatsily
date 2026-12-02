package es.uvigo.esei.tfg.user;

import java.io.Serializable;

public class UpdatePreferencesRequest implements Serializable {

    private String locale;

    public UpdatePreferencesRequest() {}

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

}