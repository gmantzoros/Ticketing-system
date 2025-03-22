package gr.aueb.userMicroservice.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.ArrayList;
import java.util.Set;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User{

    /**
     * Default constructor of Admin
     */
    public Admin(){}

}