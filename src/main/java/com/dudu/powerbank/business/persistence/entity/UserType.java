package com.dudu.powerbank.business.persistence.entity;

public enum UserType {

    NEW, // totalRentals = 0
    REGULAR, // totalRentals > 0
    /* No es un tipo asignable a un usuario, sino que es para saber qué
       promoción son las que aplican para todos los usuarios*/
    ALL;
}
