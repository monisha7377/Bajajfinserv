package com.example.hiring.sql;

public final class SqlSolution {

    private SqlSolution() {}

    public static final String FINAL_QUERY = """
        WITH emp_salary AS (
            SELECT
                e.emp_id,
                e.first_name,
                e.last_name,
                e.department,
                EXTRACT(YEAR FROM AGE(CURRENT_DATE, e.dob)) AS age
            FROM employee e
            JOIN (
                SELECT
                    emp_id,
                    MAX(amount) AS max_amount
                FROM payments
                GROUP BY emp_id
            ) p ON p.emp_id = e.emp_id
            WHERE p.max_amount > 70000
        ),
        emp_ranked AS (
            SELECT
                es.*,
                ROW_NUMBER() OVER (
                    PARTITION BY es.department
                    ORDER BY es.first_name, es.last_name, es.emp_id
                ) AS rn
            FROM emp_salary es
        )
        SELECT
            d.department_name AS DEPARTMENT_NAME,
            ROUND(AVG(es.age)::numeric, 2) AS AVERAGE_AGE,
            (
                SELECT STRING_AGG(
                           er.first_name || ' ' || er.last_name,
                           ', ' ORDER BY er.first_name, er.last_name
                       )
                FROM emp_ranked er
                WHERE er.department = d.department_id
                  AND er.rn <= 10
            ) AS EMPLOYEE_LIST
        FROM department d
        JOIN emp_salary es
            ON es.department = d.department_id
        GROUP BY d.department_id, d.department_name
        ORDER BY d.department_id DESC;
        """;
}
