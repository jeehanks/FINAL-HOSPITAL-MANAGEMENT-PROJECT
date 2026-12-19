package service;

/**
 * WHAT MEMBER 3 NEEDS FROM MEMBER 4 (pharmacy).
 * Member 4's PharmacyService should "implements MedicationCatalog".
 * Only existence is checked when prescribing; stock is checked later, when dispensing.
 */
public interface MedicationCatalog {

    boolean isKnownMedication(String medicationName);

    /** Names for the auto-complete list in the prescription form. */
    java.util.List<String> medicationNames();
}
