package com.example.demo.mcp;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.service.EmployeeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EmployeeTools {

    private final EmployeeService employeeService;

    public EmployeeTools(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Tool(description = "Fetch an employee by their numeric ID. Returns minimal fields (id, fullName, role).")
    public EmployeeDto getEmployeeById(@ToolParam(description = "Employee numeric id") Long id) {
        return employeeService.findByIdBlocking(id);
    }

    @Tool(description = "Search employees by name fragment or role. Returns a list of minimal employee records.")
    public List<EmployeeDto> searchEmployees(@ToolParam(description = "Search query string") String query,
                                             @ToolParam(description = "Maximum number of results", required = false) Integer limit) {
        int l = (limit == null) ? 10 : limit;
        return employeeService.searchBlocking(query, l);
    }

    @Tool(description = "Seed the database with sample employee(s). Dev-only tool.")
    public Map<String, Object> seedDatabase(@ToolParam(description = "Number of sample entries to create", required = false) Integer sampleCount) {
        int count = (sampleCount == null) ? 1 : sampleCount;
        int seeded = employeeService.seedBlocking(count);
        Map<String, Object> result = new HashMap<>();
        result.put("status", "OK");
        result.put("seeded", seeded);
        return result;
    }

}
