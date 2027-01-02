package com.trafficinspector.customer;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class CustomerRepository {
    private final JdbcClient jdbcClient;

    CustomerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    CustomerResponse save(String name, String email, String passwordHash) {
        return jdbcClient.sql("""
            insert into customers(name, email, password_hash)
            values (:name, :email, :password_hash)
            returning id, name, email, created_at
            """)
            .param("name", name)
            .param("email", email)
            .param("password_hash", passwordHash)
            .query(CustomerResponse.class)
            .single();
    }
}
