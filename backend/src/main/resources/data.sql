-- Insert sample products
INSERT INTO products (product_name, product_type, description, base_price, premium_frequency, premium_amount, policy_term, sum_insured, created_date)
VALUES
    ('Health Shield Plus', 'Health Insurance', 'Comprehensive health coverage with hospitalization benefits', 5000.00, 'Monthly', 5000.00, 10, 500000.00, NOW()),
    ('Life Secure Pro', 'Life Insurance', 'Term life insurance with high coverage amount', 3000.00, 'Quarterly', 3000.00, 20, 1000000.00, NOW()),
    ('Motor Guardian', 'Vehicle Insurance', 'Complete motor vehicle insurance coverage', 2000.00, 'Yearly', 2000.00, 1, 200000.00, NOW()),
    ('Home Protect', 'Home Insurance', 'Full home and property insurance coverage', 4000.00, 'Half-Yearly', 4000.00, 5, 2000000.00, NOW()),
    ('Travel Safe', 'Travel Insurance', 'International travel insurance coverage', 1500.00, 'Yearly', 1500.00, 1, 500000.00, NOW());

-- Insert sample customer (password is BCrypt hash of "password123")
INSERT INTO customers (first_name, last_name, email, phone, address, password, date_of_birth, created_date, updated_date)
VALUES
    ('Rahul', 'Kumar', 'rahul@example.com', '9876543210', '123 Main Street, Delhi', '$2a$10$slYQmyNdGzin7olVN3p5aOK1QwMPxQFPwsOEzj5oYj1f7I7W4vl0S', '1990-05-15', NOW(), NOW()),
    ('Priya', 'Singh', 'priya@example.com', '9876543211', '456 Oak Avenue, Mumbai', '$2a$10$slYQmyNdGzin7olVN3p5aOK1QwMPxQFPwsOEzj5oYj1f7I7W4vl0S', '1992-08-22', NOW(), NOW()),
    ('Amit', 'Patel', 'amit@example.com', '9876543212', '789 Pine Road, Bangalore', '$2a$10$slYQmyNdGzin7olVN3p5aOK1QwMPxQFPwsOEzj5oYj1f7I7W4vl0S', '1995-12-10', NOW(), NOW());

-- Insert sample policies for Rahul Kumar
INSERT INTO policies (customer_id, product_id, policy_number, policy_name, policy_type, policy_term, start_date, maturity_date, premium_frequency, premium_amount, sum_insured, status, created_date, updated_date)
VALUES
    (1, 1, 'HSPL-2024-001', 'Health Shield Plus - Basic', 'Health Insurance', 10, '2024-01-01', '2034-01-01', 'Monthly', 5000.00, 500000.00, 'Active', NOW(), NOW()),
    (1, 2, 'LSP-2024-001', 'Life Secure Pro - Standard', 'Life Insurance', 20, '2024-02-15', '2044-02-15', 'Quarterly', 3000.00, 1000000.00, 'Active', NOW(), NOW());

-- Insert sample policies for Priya Singh
INSERT INTO policies (customer_id, product_id, policy_number, policy_name, policy_type, policy_term, start_date, maturity_date, premium_frequency, premium_amount, sum_insured, status, created_date, updated_date)
VALUES
    (2, 3, 'MG-2024-001', 'Motor Guardian - Comprehensive', 'Vehicle Insurance', 1, '2024-03-01', '2025-03-01', 'Yearly', 2000.00, 200000.00, 'Active', NOW(), NOW());

-- Insert sample policy for Amit Patel (no policies initially)
