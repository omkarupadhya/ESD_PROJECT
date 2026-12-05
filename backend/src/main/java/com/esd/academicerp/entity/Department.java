package com.esd.academicerp.entity;

import jakarta.persistence.*;

/** Maps table {@code departments}. */
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Integer departmentId;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    public Department() {
    }

    public Department(String name, Integer capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
