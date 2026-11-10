package com.patronhubdevs.calendar.domain.holidays

/**
 * Holiday vocabulary shared with the Room schema. These are definitions only: Phase 1-2 ships
 * no holiday data. Records arrive in the holiday phase from a verified, traceable dataset.
 */
enum class HolidayCategory { REGULAR, SPECIAL_NON_WORKING, SPECIAL_WORKING, ADDITIONAL_SPECIAL_NON_WORKING }

enum class VerificationStatus { OFFICIAL, PENDING_VERIFICATION, CORRECTED, CANCELLED }

enum class GeographicScope { NATIONAL, REGIONAL, PROVINCIAL, CITY, MUNICIPALITY, BARANGAY }
