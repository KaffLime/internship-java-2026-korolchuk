package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.dto.EmployeeCreationDto;
import com.example.internshipjava2026korolchuk.dto.EmployeeResponseDto;
import com.example.internshipjava2026korolchuk.dto.EmployeeUpdatingDto;
import com.example.internshipjava2026korolchuk.entity.Department;
import com.example.internshipjava2026korolchuk.entity.Employee;
import com.example.internshipjava2026korolchuk.exception.CannotDeleteEntityException;
import com.example.internshipjava2026korolchuk.exception.NotValidDtoException;
import com.example.internshipjava2026korolchuk.mapper.EmployeeMapper;
import com.example.internshipjava2026korolchuk.repository.DepartmentRepository;
import com.example.internshipjava2026korolchuk.repository.EmployeeRepository;
import com.example.internshipjava2026korolchuk.specification.EmployeeFilter;
import com.example.starter.logging.Logginable;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final TravelRequestService travelRequestService;

    @Transactional(readOnly = true)
    @Logginable
    public Page<EmployeeResponseDto> getAllEmployees(EmployeeFilter filter, Pageable pageable) {
        Specification<Employee> spec = EmployeeFilter.byFilter(filter);
        Page<Employee> page = employeeRepository.findAll(spec, pageable);

        return page.map(employeeMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Logginable
    public EmployeeResponseDto getEmployeeById(Long id) {
        return employeeMapper.toDto(employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id '" + id + "' не найден")));
    }

    @Transactional
    @Logginable
    public EmployeeResponseDto createEmployee(EmployeeCreationDto dto) {
        if (dto.departmentId() == null) {
            throw new NotValidDtoException("Сотрудник не может существовать без отдела");
        }

        if (employeeRepository.existsByEmail(dto.email())) {
            throw new NotValidDtoException("Попробуйте использовать другой email");
        }

        Employee emp = employeeRepository.save(employeeMapper.toEntity(dto));
        fillEmployeeConnections(emp);

        return employeeMapper.toDto(emp);
    }

    @Transactional
    @Logginable
    public EmployeeResponseDto updateEmployee(Long id, EmployeeUpdatingDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id '" + id + "' не найден"));

        if (dto.email() != null && employeeRepository.existsByEmail(dto.email())) {
            throw new NotValidDtoException("Попробуйте использовать другой email");
        }

        employeeMapper.updateEmployeeFromDto(dto, employee);

        Employee emp = employeeRepository.save(employee);
        fillEmployeeConnections(emp);

        return employeeMapper.toDto(emp);
    }

    @Transactional
    @Logginable
    public void deleteEmployee(Long id) {
        employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id '" + id + "' не найден"));

        if (travelRequestService.countByEmployee(id) > 0) {
            throw new CannotDeleteEntityException("Удалить сотрудника с id '"
                    + id + "' невозможно, у него имеются заявки");
        }

        employeeRepository.deleteById(id);
    }

    @Transactional
    @Logginable
    public long countInDepartment(Long id) {
        return employeeRepository.countByDepartmentId(id);
    }

    private void fillEmployeeConnections(Employee emp) {
        Long depId = emp.getDepartment().getId();

        Department dep = departmentRepository.findById(depId)
                .orElseThrow(() -> new EntityNotFoundException("Отдел с id '" + depId + "' не найден"));

        emp.setDepartment(dep);
    }
}
