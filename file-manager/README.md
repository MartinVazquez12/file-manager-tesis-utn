
# TPI - 2W1 - File-Manager

## Project Description

This project is part of the **Trabajo Práctico Integrador (TPI)** completed in 2024 for the subjects **Laboratorio de Computación IV**, **Programación IV**, and **Metodología de Sistemas** in the *Tecnicatura Universitaria en Programación* at the **Universidad Tecnológica Nacional - Facultad Regional Córdoba**.

The **File Manager microservice** is designed to support other microservices in **file management**, storing and returning files on demand.

### Features

#### 1. **Save File (POST /fileManager/savefile)**

This endpoint allows you to upload a file to the system and check if it already exists using its **SHA-256 hash**. If the file already exists, the **UUID** of the existing file will be returned, avoiding duplicates. If not, the file will be saved.

- **Important**: The file is saved in a **Docker volume**, while the following **information** is stored in the MySQL database:
    - **UUID** (`id`)
    - **File name** (`name`)
    - **Creation date** (`creationDate`)
    - **SHA-256 hash** (`hashSha256`)
    - **File path** in the file system (`path`)
    - **MIME type** (`mimeType`)
    - **File extension** (`extension`)

Optionally, **MD5** and **SHA-256** hashes can be provided to verify the integrity of the file upon upload.

#### **Request**:
```bash
curl -X 'POST' \
  'http://localhost:8080/fileManager/savefile' \
  -H 'accept: */*' \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@prueba.txt;type=text/plain' \
  -F 'hashMd5=' \
  -F 'hashSha256='
```

#### **Response**:
```json
{
  "uuid": "c922ccbf-fbdc-4fc7-b22b-26f4193ee156"
}
```

#### 2. **Retrieve File (GET /fileManager/getFile/{uuid})**

This endpoint allows you to retrieve a file using its **UUID**. When calling this endpoint, the file stored in the volume will be returned, along with its **MIME type**, and the metadata will be sent in the **HTTP headers**.

#### **Request**:
```bash
curl --location 'http://localhost:8080/fileManager/getFile/{uuid}'
```

#### **Response**:
- **200 OK**: Returns the file's metadata (UUID, hash, name, MIME type, extension) in the headers, and the file content as a binary stream in the body.
- **404 Not Found**: If the file is not found.
- **500 Internal Server Error**: Server error.

##### Example Response:

**Headers**:
```
uuid: c922ccbf-fbdc-4fc7-b22b-26f4193ee156
filename: prueba.txt
mimetype: text/plain
extension: txt
sha256: 29c82c870fc94142d1361f088528c8f9fe3a9bb186345c1f701a57683c9a4707
```

**Body**:
- Binary file stream (byte[]).

#### 3. **Retrieve String Base64 (GET /fileManager/getFileBase64/{uuid})**

This endpoint allows you to retrieve a file using its **UUID**. When calling this endpoint, the file stored in the volume will be returned, along with its **MIME type**, and the metadata will be sent.

#### **Request**:
```bash
curl --location 'http://localhost:8080/fileManager/getFileBase64/{uuid}'
```

#### **Response**:
- **200 OK**: Returns the file's metadata (UUID, hash, name, MIME type, extension, base64) in the body.
- **404 Not Found**: If the file is not found.
- **500 Internal Server Error**: Server error.

##### Example Response:

#### **Response**:
```json
{
  "uuid": "c922ccbf-fbdc-4fc7-b22b-26f4193ee156",
  "filename": "prueba.txt",
  "mimetype": "text/plain",
  "extension": "txt",
  "sha256": "29c82c870fc94142d1361f088528c8f9fe3a9bb186345c1f701a57683c9a4707",
  "base64": "SGVsbG8gd29ybGQ=" 
}
```


## Technologies Used

- **Java 17**
- **Spring Boot**
- **MySQL 8.0**
- **Apache Tika** (for MIME type detection)

## Error Response Format

In case of an error, the API will return a response in JSON format with the following fields:

#### **Response**:
```json
{
  "timestamp": "2024-10-16 23:21:23.8400728",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid UUID string: dfsdfsdgsd"
}
```
- **timestamp**: The date and time of the error.
- **status**: The HTTP status code associated with the error (e.g., 400, 404, 500).
- **error**: The HTTP error description (e.g., "Internal Server Error", "Bad Request").
- **message**: A detailed message describing the error, useful for debugging (e.g., description of the problem like "Invalid UUID string").
