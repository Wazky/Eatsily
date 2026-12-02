package es.uvigo.esei.tfg.user;

import java.io.Serializable;

public class UpdatePersonalDataRequest implements Serializable {

    private String name;
    private String surname;

    public UpdatePersonalDataRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

}