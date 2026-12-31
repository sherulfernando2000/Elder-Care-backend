package com.esu.eldercare.model;

/**
 * Roles available in the system.
 * - SENIOR      : elderly patient (primary end-user)
 * - CAREGIVER   : professional or family caregiver
 * - PHARMACY    : pharmacy staff managing medicine orders
 * - ADMIN       : system administrator
 */
public enum Role {
    SENIOR,
    CAREGIVER,
    PHARMACY,
    ADMIN
}
