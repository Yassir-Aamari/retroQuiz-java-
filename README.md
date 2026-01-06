# 🚀 RetroQuiz Project Setup and Troubleshooting Guide

This guide details the steps required to configure the environment and database connection for the RetroQuiz JavaFX application, specifically targeting **SQL Server Express Edition** using **Integrated Windows Authentication**.

**Note:** This setup resolves critical network, service, and native library linking issues encountered during initial deployment.

## 1. Project Requirements

* Java Development Kit (JDK) 17+
* Apache Maven
* SQL Server Express Edition (Expected Instance Name: `SQLEXPRESS01`)
* SQL Server Management Studio (SSMS) or equivalent.

## 2. Java Code Configuration

Ensure your `src/main/java/com/example/retroquiz/Backend/DatabaseConnection.java` file is configured for Integrated Windows Authentication.

### `DatabaseConnection.java`

| Setting | Value | Notes |
| :--- | :--- | :--- |
| `DB_URL` | `"jdbc:sqlserver://localhost\\your instance ex: SQLEXPRESS;databaseName=RetroDb;integratedSecurity=true;encrypt=true;trustServerCertificate=true;"` | Uses Integrated Security (Windows Login) and expects the instance name `SQLEXPRESS01`. |
| `DB_USER` | `""` | Must be empty. |
| `DB_PASSWORD` | `""` | Must be empty. |

The `getConnection()` method must also only use the URL string:

```java
// In DatabaseConnection.java
Connection conn = DriverManager.getConnection(DB_URL); 
```

## 3. Critical SQL Server Configuration Checks

These steps ensure the database is visible to the Java application.

### 3.1 Enable TCP/IP Protocol
1. Open SQL Server Configuration Manager (run SQLServerManagerXX.msc).  
   *(If this tool is corrupted, run Repair from SQL Server Installation Center.)*
2. Navigate to **SQL Server Network Configuration → Protocols for SQLEXPRESS01**
3. Right-click **TCP/IP** → **Enabled**

### 3.2 Verify SQL Server Services
1. Open Windows Services (services.msc)
2. Ensure:
   * SQL Server (SQLEXPRESS or SQLEXPRESS01 based on) → Status = Running
   * SQL Server Browser → Status = Running, Startup Type = Automatic
3. If changes were made, restart SQL Server example of instance your working with (SQLEXPRESS01) service

## 4. Resolving Integrated Authentication Errors (The DLL Fix)

The JDBC driver requires a native DLL for Windows Authentication to avoid `UnsatisfiedLinkError`.

### 4.1 Missing File
`mssql-jdbc_auth-12.6.1.x64.dll`  
*(Version must match your JDBC dependency.)*

### 4.2 Installation Procedure
1. Download the official Microsoft JDBC Driver package (version 12.6.1) and extract the DLL from `auth/x64`
2. Copy `mssql-jdbc_auth-12.6.1.x64.dll` into:

```
C:\Windows\System32\
```

> This location is always on the system PATH and guarantees the JVM can find the native library.

## 5. Running the Application

1. After performing the DLL fix, close and restart IntelliJ IDEA to refresh the system path
2. Clean and Rebuild your Maven project
3. Run the application

Expected console output:

```
SQL Server Connection successful!
```
