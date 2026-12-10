package com.example.workshop.service;

import com.example.workshop.dto.AttendanceRequest;
import com.example.workshop.dto.EnrollmentResponse;
import com.example.workshop.entity.Enrollment;
import com.example.workshop.enums.WorkshopStatus;
import com.example.workshop.exception.BusinessRuleException;
import com.example.workshop.exception.ResourceNotFoundException;
import com.example.workshop.mapper.EnrollmentMapper;
import com.example.workshop.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentAttendanceService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;

    public EnrollmentAttendanceService(
            EnrollmentRepository enrollmentRepository,
            EnrollmentMapper enrollmentMapper) {
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentMapper = enrollmentMapper;
    }

    @Transactional
    public EnrollmentResponse updateAttendance(
            Long workshopId,
            Long userId,
            AttendanceRequest request) {

        Enrollment enrollment = enrollmentRepository
                .findByWorkshopIdAndUserId(workshopId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una inscripción para el usuario en este taller"
                ));

        WorkshopStatus status = enrollment.getWorkshop().getStatus();

        if (status != WorkshopStatus.EN_CURSO
                && status != WorkshopStatus.FINALIZADO) {
            throw new BusinessRuleException(
                    "La asistencia solo puede registrarse cuando el taller está EN_CURSO o FINALIZADO"
            );
        }

        enrollment.setAttended(request.attended());

        // Con @Transactional y una entidad administrada, save() no es estrictamente
        // necesario; se conserva para hacer explícita la persistencia.
        Enrollment updated = enrollmentRepository.save(enrollment);

        return enrollmentMapper.toResponse(updated);
    }
}
