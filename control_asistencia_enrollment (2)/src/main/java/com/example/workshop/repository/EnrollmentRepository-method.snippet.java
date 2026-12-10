// Agregar dentro de tu EnrollmentRepository.
// Se asume que Enrollment tiene campos/relaciones llamados workshop y user.

Optional<Enrollment> findByWorkshopIdAndUserId(Long workshopId, Long userId);
