CREATE TABLE clients (
    id VARCHAR2(20) PRIMARY KEY,
    last_name VARCHAR2(50) NOT NULL,
    first_name VARCHAR2(50) NOT NULL,
    phone VARCHAR2(8) NOT NULL,
    address VARCHAR2(100) NOT NULL,
    email VARCHAR2(100) NOT NULL
);

CREATE TABLE accounts (
    acc_number VARCHAR2(20) PRIMARY KEY,
    account_id NUMBER NOT NULL UNIQUE,
    balance NUMBER(15,3) NOT NULL,
    acc_type VARCHAR2(20) NOT NULL,
    client_id VARCHAR2(20) NOT NULL REFERENCES clients(id)
);

CREATE TABLE transactions (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type VARCHAR2(20) NOT NULL,
    amount NUMBER(15,3) NOT NULL,
    source VARCHAR2(20),
    destination VARCHAR2(20),
    trans_date TIMESTAMP NOT NULL
);

CREATE TABLE web_users (
    client_id VARCHAR2(20) PRIMARY KEY REFERENCES clients(id) ON DELETE CASCADE,
    password_hash VARCHAR2(200) NOT NULL
);