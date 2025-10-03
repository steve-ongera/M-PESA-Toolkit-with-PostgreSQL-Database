# M-PESA Toolkit with PostgreSQL Database

A production-ready mobile money management system built with Java and PostgreSQL. This application provides secure authentication and persistent storage for all M-PESA transactions including money transfers, withdrawals, deposits, and balance inquiries.

## Features

- **User Authentication** - Secure login with phone number and PIN
- **Send Money** - Transfer funds between registered users
- **Withdraw** - Withdraw cash from your account
- **Deposit** - Add funds to your account
- **Check Balance** - View current account balance in real-time
- **Transaction History** - All transactions stored in PostgreSQL database
- **ACID Compliance** - Database transactions ensure data integrity
- **Multi-User Support** - Handles multiple user accounts simultaneously

## Technology Stack

- **Backend**: Java (JDBC)
- **Database**: PostgreSQL 12+
- **Driver**: PostgreSQL JDBC Driver (postgresql-42.7.8.jar)

## Prerequisites

### Required Software

- Java Development Kit (JDK) 8 or higher
- PostgreSQL 12 or higher
- PostgreSQL JDBC Driver (postgresql-42.7.8.jar)

### System Requirements

- Operating System: Windows, Linux, or macOS
- RAM: Minimum 2GB
- Disk Space: 100MB for application and database

## Database Setup

### Step 1: Create Database

```sql
CREATE DATABASE mpesa_toolkit;
```

### Step 2: Connect to Database

```bash
psql -U postgres
\c mpesa_toolkit
```

### Step 3: Create Tables

```sql
-- Table for users
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    pin VARCHAR(10) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0
);

-- Table for transactions
CREATE TABLE transactions (
    id SERIAL PRIMARY KEY,
    from_user_id INT REFERENCES users(id),
    to_user_id INT REFERENCES users(id),
    amount DECIMAL(15,2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Step 4: Insert Sample Data

```sql
INSERT INTO users (phone_number, pin, balance) 
VALUES 
('0712345678', '1234', 5000.00),
('0798765432', '4321', 2000.00);
```

## Installation

### 1. Clone Repository

```bash
git clone <repository-url>
cd MpesaToolKitWithDatabase
```

### 2. Download JDBC Driver

Download the PostgreSQL JDBC driver from:
https://jdbc.postgresql.org/download.html

Place `postgresql-42.7.8.jar` in the project directory.

### 3. Configure Database Connection

Edit the following variables in `MpesaToolkitDB.java`:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/mpesa_toolkit";
private static final String USER = "postgres";
private static final String PASSWORD = "yourpassword";
```

### 4. Compile the Application

```bash
javac MpesaToolkitDB.java
```

## Running the Application

### Windows (PowerShell/CMD)

```bash
java -cp ".;postgresql-42.7.8.jar" MpesaToolkitDB
```

### Linux/macOS

```bash
java -cp ".:postgresql-42.7.8.jar" MpesaToolkitDB
```

## Usage

### Login

Upon starting the application, you'll be prompted to log in:

```
Enter phone number: 0712345678
Enter PIN: 1234
```

### Main Menu

```
===== M-PESA TOOLKIT =====
1. Send Money
2. Withdraw
3. Deposit
4. Check Balance
5. Exit
Choose an option:
```

### Sample Transactions

#### Send Money
```
Choose an option: 1
Enter recipient phone number: 0798765432
Enter amount to send: 500
✅ Sent 500.0 to 0798765432
```

#### Withdraw Cash
```
Choose an option: 2
Enter amount to withdraw: 1000
✅ Withdrawn 1000.0
```

#### Deposit Money
```
Choose an option: 3
Enter amount to deposit: 2000
✅ Deposited 2000.0
```

#### Check Balance
```
Choose an option: 4
💰 Your balance is: 5500.0
```

## Database Schema

### Users Table

| Column | Type | Description |
|--------|------|-------------|
| id | SERIAL | Primary key (auto-increment) |
| phone_number | VARCHAR(20) | Unique phone number |
| pin | VARCHAR(10) | User PIN for authentication |
| balance | DECIMAL(15,2) | Current account balance |

### Transactions Table

| Column | Type | Description |
|--------|------|-------------|
| id | SERIAL | Primary key (auto-increment) |
| from_user_id | INT | Sender's user ID (nullable) |
| to_user_id | INT | Recipient's user ID (nullable) |
| amount | DECIMAL(15,2) | Transaction amount |
| transaction_type | VARCHAR(20) | SEND, WITHDRAW, or DEPOSIT |
| timestamp | TIMESTAMP | Transaction date and time |

## Transaction Types

- **SEND**: Transfer from one user to another (updates both accounts)
- **WITHDRAW**: Deduct from user account (from_user_id only)
- **DEPOSIT**: Add to user account (to_user_id only)

## Security Features

- PIN-based authentication
- Prepared statements to prevent SQL injection
- Transaction rollback on errors
- Balance validation before transactions
- Connection pooling with auto-commit control

## Error Handling

The application handles various error scenarios:

- Invalid login credentials
- Insufficient balance
- Recipient not found
- Database connection failures
- Invalid transaction amounts
- SQL exceptions with stack traces

## Troubleshooting

### "No suitable driver found" Error

**Solution**: Ensure JDBC driver is in classpath

```bash
# Windows
java -cp ".;postgresql-42.7.8.jar" MpesaToolkitDB

# Linux/Mac
java -cp ".:postgresql-42.7.8.jar" MpesaToolkitDB
```

### Connection Refused

**Possible causes**:
- PostgreSQL service not running
- Incorrect port number (default: 5432)
- Firewall blocking connection

**Solution**:
```bash
# Check PostgreSQL status (Linux)
sudo systemctl status postgresql

# Start PostgreSQL (Linux)
sudo systemctl start postgresql

# Windows: Check Services app for PostgreSQL service
```

### Authentication Failed

**Solution**: Verify database credentials match PostgreSQL configuration

```bash
psql -U postgres -d mpesa_toolkit
```

## File Structure

```
MpesaToolKitWithDatabase/
├── MpesaToolkitDB.java         # Main application file
├── MpesaToolkitDB.class        # Compiled bytecode
├── postgresql-42.7.8.jar       # JDBC driver
└── README.md                   # Documentation
```

## Future Enhancements

Planned features for future releases:

- Mini statement (transaction history viewer)
- Transaction limits and daily caps
- Service charge calculations
- Multi-factor authentication
- Password encryption (BCrypt/SHA-256)
- RESTful API integration
- Mobile app interface
- Email/SMS notifications
- Admin dashboard
- Account statement export (PDF/CSV)

## Performance Considerations

- Uses prepared statements for optimal query performance
- Connection management with try-with-resources
- Transaction batching for multiple operations
- Indexing on phone_number for faster lookups

## Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a pull request

## Testing

Sample test users provided:

| Phone Number | PIN | Initial Balance |
|-------------|-----|----------------|
| 0712345678 | 1234 | KES 5,000.00 |
| 0798765432 | 4321 | KES 2,000.00 |

## License

This project is available for educational and commercial use.

## Support

For issues or questions:
- Open an issue in the repository
- Check the troubleshooting section
- Review PostgreSQL logs for database errors

## Acknowledgments

- PostgreSQL JDBC Driver Team
- Java Database Connectivity (JDBC) API
- M-PESA for inspiration

---

**Disclaimer**: This is a demonstration application. It should not be used for actual financial transactions without proper security audits, compliance checks, and regulatory approval.