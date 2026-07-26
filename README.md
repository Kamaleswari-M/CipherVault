# Encryption-Of-Data-At-Rest

# 🔐 CipherVault

CipherVault is a secure file storage and sharing application designed to protect data at rest using hybrid encryption. The system allows users to securely upload, store, download, share, and delete files while ensuring that sensitive file data remains encrypted on the server.

The application uses AES-256 to encrypt uploaded files and RSA-4096 to protect the AES encryption keys. Each registered user is assigned an individual RSA key pair. CipherVault also includes email OTP verification, JWT-based authentication, forgot password functionality, user-based file access control, and secure file sharing between verified users.

## Technology Stack

### Frontend
- Angular
- TypeScript
- HTML5
- CSS3
- Angular Material

### Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven

### Database
- MySQL

### Security
- AES-256 Encryption
- RSA-4096 Encryption
- BCrypt Password Hashing
- JWT Authentication
- Email OTP Verification

## Key Features

- User Registration
- Email OTP Verification
- Secure Login
- Forgot Password using OTP
- JWT-based Authentication
- AES-256 File Encryption
- Individual RSA-4096 Key Pair for Each User
- Secure File Upload and Download
- User-Based File Access Control
- File Sharing with Verified Users
- Shared File Download
- Owner-Only File Deletion
- Encrypted File Storage

## Encryption Process

When a user uploads a file, CipherVault generates a unique AES-256 key and uses it to encrypt the file.

The AES key is then encrypted using the file owner's RSA-4096 public key. The encrypted file is stored on the server while the encrypted AES key is stored as file metadata.

During download, the backend verifies whether the logged-in user is authorized to access the file. The AES key is recovered using the owner's RSA private key, and the file is decrypted before being returned to the authorized user.

```text
File Upload
    ↓
Generate AES-256 Key
    ↓
Encrypt File using AES
    ↓
Encrypt AES Key using RSA-4096
    ↓
Store Encrypted File + Encrypted AES Key
```

## Installation

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL

cd CipherVault
```

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE ciphervault;
```

Configure your local database credentials in the backend configuration.

> Do not commit database passwords, email credentials, JWT secrets, or RSA private keys to GitHub.

### 3. Start the Backend

Open a terminal:

```bash
cd backend

mvn spring-boot:run
```

The backend will run on:

```text
http://localhost:8080
```

### 4. Install Frontend Dependencies

Open another terminal:

```bash
cd frontend

npm install
```

### 5. Start the Frontend

```bash
ng serve
```

The application will run on:

```text
http://localhost:4200
```

Open the application in your browser.

## Application Flow

```text
Register
   ↓
Email OTP Verification
   ↓
Login
   ↓
JWT Authentication
   ↓
Dashboard
   ↓
Upload / Download / Share / Delete Files
```

## Screenshots

### Registration Page

<!-- Add registration screenshot here -->

### OTP Verification

<!-- Add OTP verification screenshot here -->

### Login Page

<!-- Add login screenshot here -->

### Dashboard

<!-- Add dashboard screenshot here -->

### File Sharing

<!-- Add file sharing screenshot here -->

### Forgot Password

<!-- Add forgot password screenshot here -->

## Security

CipherVault follows a hybrid encryption approach where AES-256 is used for efficient file encryption and RSA-4096 is used for protecting encryption keys.

Passwords are hashed using BCrypt, protected APIs require JWT authentication, and backend authorization checks ensure that users can access only files they own or files explicitly shared with them.

## Future Enhancements

- RSA private key protection using a secure Key Management Service
- Key rotation
- Share access revocation
- File expiration
- Advanced audit logging
- Multi-Factor Authentication
- Cloud-based encrypted file storage

## 👩‍💻 Developed By

**Kamaleswari M**

B.E. Computer Science and Engineering  
R.M.K. Engineering College
