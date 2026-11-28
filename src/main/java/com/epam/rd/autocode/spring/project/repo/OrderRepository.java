package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, QuerydslPredicateExecutor<Order> {
    @Query(value = "SELECT o FROM Order o WHERE o.client.email = :client_email")
    List<Order> getAllOrdersByClient(@Param(value = "client_email") String email);

    @Query(value = "SELECT o FROM Order o WHERE o.employee.email = :employee_email")
    List<Order> getAllOrdersByEmployee(@Param(value = "employee_email") String email);

    List<Order> findAllByEmployee(Employee employee);
}
