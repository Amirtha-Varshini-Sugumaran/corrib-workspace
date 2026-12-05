def can_view(user: dict, appt: dict) -> bool:
    """LL-53: deny by default.

    receptionist / clinic_admin -> own clinic only
    patient -> own patient_id only
    support -> clinics listed in user["granted"]
    """
    return False
