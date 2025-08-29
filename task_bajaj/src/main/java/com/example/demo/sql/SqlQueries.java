// src/main/java/com/example/app/sql/SqlQueries.java
package com.example.demo.sql;

public final class SqlQueries {
    private SqlQueries() {}

    // PostgreSQL: computes age in whole years and filters out day=1
    public static final String FINAL_QUERY_POSTGRES = """
        SELECT
            p.amount AS "SALARY",
            e.first_name || ' ' || e.last_name AS "NAME",
            EXTRACT(YEAR FROM age(p.payment_time::date, e.dob))::int AS "AGE",
            d.department_name AS "DEPARTMENT_NAME"
        FROM payments p
        JOIN employee e ON e.emp_id = p.emp_id
        JOIN department d ON d.department_id = e.department
        WHERE EXTRACT(DAY FROM p.payment_time) <> 1
          AND p.amount = (
              SELECT MAX(p2.amount)
              FROM payments p2
              WHERE EXTRACT(DAY FROM p2.payment_time) <> 1
          );
        """;

    // MySQL (alternative): use TIMESTAMPDIFF for age and DAY() for filter
    public static final String FINAL_QUERY_MYSQL = """
        SELECT
            p.amount AS SALARY,
            CONCAT(e.first_name, ' ', e.last_name) AS NAME,
            TIMESTAMPDIFF(YEAR, e.dob, DATE(p.payment_time)) AS AGE,
            d.department_name AS DEPARTMENT_NAME
        FROM payments p
        JOIN employee e ON e.emp_id = p.emp_id
        JOIN department d ON d.department_id = e.department
        WHERE DAY(p.payment_time) <> 1
          AND p.amount = (
              SELECT MAX(p2.amount)
              FROM payments p2
              WHERE DAY(p2.payment_time) <> 1
          );
        """;
}
