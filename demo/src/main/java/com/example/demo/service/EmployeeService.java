package com.example.demo.service;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Mono<EmployeeDto> findById(Long id) {
        return repository.findById(id)
                .map(this::toDto);
    }

    public Flux<EmployeeDto> searchByNameOrRole(String query, int limit) {
        String q = query == null ? "" : query;
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRoleContainingIgnoreCase(q, q, q)
                .map(this::toDto)
                .take(limit);
    }

    public Mono<Long> count() {
        return repository.count();
    }

    public Mono<Employee> save(Employee e) {
        return repository.save(e);
    }

    public Mono<Void> deleteAll() {
        return repository.deleteAll();
    }

    public Mono<Integer> seedDatabase(int sampleCount) {
        // sampleCount ignored: our data.sql already seeds on startup; provide idempotent fallback
        List<Employee> samples = List.of(
                new Employee(null, "Demo", "User", "demo.user@example.com", "Engineer", "Platform", LocalDate.now().minusYears(1), true)
        );
        return repository.saveAll(samples).collectList().map(List::size).then(Mono.just(samples.size()));
    }

    // Blocking helpers used by tool methods (tools cannot use reactive return types)
    public EmployeeDto findByIdBlocking(Long id) {
        return findById(id).block();
    }

    public List<EmployeeDto> searchBlocking(String query, int limit) {
        return searchByNameOrRole(query, limit).collectList().block();
    }

    public int seedBlocking(int sampleCount) {
        return seedDatabase(sampleCount).blockOptional().orElse(0);
    }

    private EmployeeDto toDto(Employee e) {
        String fullName = (e.getFirstName() == null ? "" : e.getFirstName()) + " " + (e.getLastName() == null ? "" : e.getLastName());
        return new EmployeeDto(e.getId(), fullName.trim(), e.getRole());
    }
}
