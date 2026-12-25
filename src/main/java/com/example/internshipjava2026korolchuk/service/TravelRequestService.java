package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.actuator.RejectedRequestsCounterMetric;
import com.example.internshipjava2026korolchuk.dto.StatusChangedEvent;
import com.example.internshipjava2026korolchuk.dto.TravelRequestCreatedEvent;
import com.example.internshipjava2026korolchuk.dto.TravelRequestCreationDto;
import com.example.internshipjava2026korolchuk.dto.TravelRequestResponseDto;
import com.example.internshipjava2026korolchuk.dto.TravelRequestUpdatingDto;
import com.example.internshipjava2026korolchuk.entity.Department;
import com.example.internshipjava2026korolchuk.entity.Employee;
import com.example.internshipjava2026korolchuk.entity.TravelRequest;
import com.example.internshipjava2026korolchuk.enums.OutboxEventType;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.enums.TravelRequestStatus;
import com.example.internshipjava2026korolchuk.exception.CannotUpdateTravelRequestWithStatusException;
import com.example.internshipjava2026korolchuk.exception.NotValidDtoException;
import com.example.internshipjava2026korolchuk.mapper.TravelRequestMapper;
import com.example.internshipjava2026korolchuk.repository.DepartmentRepository;
import com.example.internshipjava2026korolchuk.repository.EmployeeRepository;
import com.example.internshipjava2026korolchuk.repository.TravelRequestRepository;
import com.example.internshipjava2026korolchuk.security.SecurityUtils;
import com.example.internshipjava2026korolchuk.specification.TravelRequestFilter;
import com.example.starter.logging.Logginable;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TravelRequestService {

    private final TravelRequestRepository travelRequestRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final TravelRequestMapper travelRequestMapper;
    private final RequestHistoryService requestHistoryService;
    private final RejectedRequestsCounterMetric rejectedRequestsCounterMetric;
    private final ApplicationEventPublisher eventPublisher;
    private final UserDataService userDataService;
    private final OutboxService outboxService;

    @PostConstruct
    public void initializeRejectedRequestsCounterMetric() {
        long count = travelRequestRepository.countByStatus(TravelRequestStatus.REJECTED);
        rejectedRequestsCounterMetric.set(count);
    }

    @Transactional(readOnly = true)
    @Logginable
    public Page<TravelRequestResponseDto> getAllTravelRequests(TravelRequestFilter filter, Pageable pageable) {
        Specification<TravelRequest> spec = TravelRequestFilter.byFilter(filter);
        Page<TravelRequest> page = travelRequestRepository.findAll(spec, pageable);

        return page.map(travelRequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Logginable
    public TravelRequestResponseDto getTravelRequestById(Long id) {
        return travelRequestMapper.toDto(travelRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка с id '" + id + "' не найдена")));
    }

    @Transactional
    @Logginable
    public TravelRequestResponseDto createTravelRequest(TravelRequestCreationDto dto, UserDetails userDetails) {
        if (dto.departmentId() == null || dto.employeeId() == null) {
            throw new NotValidDtoException("Заявка не может существовать без отдела или сотрудника");
        }

        Long empId = dto.employeeId();

        if (!SecurityUtils.isCurrentUserAdmin(userDetails) && !userDataService.isCurrentUser(empId, userDetails)) {
            throw new IllegalArgumentException("Только администратор может создать заявку на другого пользователя");
        }

        TravelRequest tr = travelRequestRepository.save(travelRequestMapper.toEntity(dto));
        fillTravelRequestConnections(tr);

        eventPublisher.publishEvent(new TravelRequestCreatedEvent(tr.getStartDate(), tr.getEndDate()));

        return travelRequestMapper.toDto(tr);
    }

    @Transactional
    @Logginable
    public TravelRequestResponseDto updateTravelRequest(Long id, TravelRequestUpdatingDto dto,
                                                        UserDetails userDetails) {
        TravelRequest travelRequest = travelRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка с id '" + id + "' не найдена"));

        TravelRequestStatus status = travelRequest.getStatus();

        if ((status == TravelRequestStatus.APPROVED || status == TravelRequestStatus.REJECTED)) {
            throw new CannotUpdateTravelRequestWithStatusException(
                    "Нельзя обновлять заявку в статусе " + status);
        }

        Long empId = travelRequest.getEmployee().getId();

        if (!SecurityUtils.isCurrentUserAdmin(userDetails) && !userDataService.isCurrentUser(empId, userDetails)) {
            throw new IllegalArgumentException("Только администратор может изменить заявку другого пользователя");
        }

        travelRequestMapper.updateTravelRequestFromDto(dto, travelRequest);

        TravelRequest tr = travelRequestRepository.save(travelRequest);
        fillTravelRequestConnections(tr);

        return travelRequestMapper.toDto(tr);
    }

    @Transactional
    @Logginable
    public TravelRequestResponseDto updateTravelRequestStatus(Long id, TravelRequestStatus newStatus,
                                                              TransferChannel channel) {
        TravelRequest travelRequest = travelRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка с id '" + id + "' не найдена"));

        if (travelRequest.getStatus() == newStatus) {
            throw new CannotUpdateTravelRequestWithStatusException("Заявка уже находится в указанном статусе");
        }

        TravelRequestStatus oldStatus = travelRequest.getStatus();
        travelRequest.setStatus(newStatus);

        TravelRequest savedTravelRequest = travelRequestRepository.save(travelRequest);
        requestHistoryService.createHistoryRecord(travelRequest, oldStatus);

        StatusChangedEvent statusChangedEvent = new StatusChangedEvent(
                travelRequest.getId(),
                oldStatus,
                newStatus,
                LocalDateTime.now(),
                channel
        );

        outboxService.publishOutboxEvent(
                statusChangedEvent,
                channel,
                travelRequest.getId().toString(),
                OutboxEventType.TRAVEL_REQUEST_STATUS_CHANGED
        );

        eventPublisher.publishEvent(statusChangedEvent);

        return travelRequestMapper.toDto(savedTravelRequest);
    }

    @Transactional
    @Logginable
    public void deleteTravelRequest(Long id, UserDetails userDetails) {
        TravelRequest travelRequest = travelRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка с id '" + id + "' не найдена"));

        Long empId = travelRequest.getEmployee().getId();

        if (!SecurityUtils.isCurrentUserAdmin(userDetails)) {
            if (!userDataService.isCurrentUser(empId, userDetails)) {
                throw new IllegalArgumentException("Только администратор может удалить заявку другого пользователя");
            }

            if (travelRequest.getStatus() != TravelRequestStatus.DRAFT) {
                throw new IllegalArgumentException("Нельзя удалить заявку, принятую на рассмотрение");
            }
        }

        travelRequestRepository.deleteById(id);
    }

    @Transactional
    @Logginable
    public long countByEmployee(Long id) {
        return travelRequestRepository.countByEmployeeId(id);
    }

    @Transactional
    @Logginable
    public long countByDepartment(Long id) {
        return travelRequestRepository.countByDepartmentId(id);
    }

    private void fillTravelRequestConnections(TravelRequest tr) {
        Long depId = tr.getDepartment().getId();
        Long empId = tr.getEmployee().getId();

        Department dep = departmentRepository.findById(depId)
                .orElseThrow(() -> new EntityNotFoundException("Отдел с id '" + depId + "' не найден"));
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с id '" + empId + "' не найден"));

        tr.setDepartment(dep);
        tr.setEmployee(emp);
    }
}
