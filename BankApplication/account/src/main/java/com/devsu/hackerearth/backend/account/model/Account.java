package com.devsu.hackerearth.backend.account.model;

import javax.persistence.Column;
import javax.persistence.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Account extends Base {

    @Column(nullable = false, unique = true)
    private String number;
    @Column(nullable = false)
	private String type;
    @Column(nullable = false)
	private double initialAmount;
    @Column(nullable = false)
	private boolean isActive;

    @Column(name = "client_id", nullable = false)
    private Long clientId;
}
