package org.learningfromexperience.shopflow.customers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    private String id;

    private String name;

    private String email;

    /** Spending limit of the customer's saved card, used by Buy now. */
    @Column(precision = 12, scale = 2)
    private BigDecimal cardLimit;

    protected Customer() {
    }

    public Customer(String id, String name, String email, BigDecimal cardLimit) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.cardLimit = cardLimit;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getCardLimit() {
        return cardLimit;
    }
}
