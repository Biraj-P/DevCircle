# API Documentation - DevCircle Platform

## API Overview

The DevCircle platform provides RESTful APIs for all major functionality, along with WebSocket endpoints for real-time collaboration features.

**Base URL**: `https://api.devcircle.com/api/v1`

**Authentication**: Bearer JWT Token in Authorization header

## Authentication Endpoints

### POST /auth/register
Register a new user account.

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER",
  "createdAt": "2025-10-08T10:00:00Z",
  "isActive": true
}
```

### POST /auth/login
Authenticate user and receive JWT tokens.

**Request Body:**
```json
{
  "usernameOrEmail": "johndoe",
  "password": "SecurePass123!"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER"
  }
}
```

### POST /auth/refresh
Refresh access token using refresh token.

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### POST /auth/logout
Invalidate current session tokens.

### POST /auth/forgot-password
Request password reset email.

**Request Body:**
```json
{
  "email": "john@example.com"
}
```

## User Management Endpoints

### GET /users/profile
Get current user profile.

**Response (200 OK):**
```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "profileImageUrl": "https://cdn.devcircle.com/avatars/1.jpg",
  "createdAt": "2025-10-08T10:00:00Z",
  "lastLoginAt": "2025-10-08T15:30:00Z"
}
```

### PUT /users/profile
Update user profile.

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "profileImageUrl": "https://cdn.devcircle.com/avatars/1.jpg"
}
```

### GET /users/search
Search users by username or email.

**Query Parameters:**
- `q`: Search query string
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)

## Project Management Endpoints

### GET /projects
Get user's projects.

**Query Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)
- `sort`: Sort field (name, createdAt, lastModifiedAt)
- `direction`: Sort direction (asc, desc)

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "name": "My Web App",
      "description": "A collaborative web application",
      "language": "JAVASCRIPT",
      "visibility": "PRIVATE",
      "owner": {
        "id": 1,
        "username": "johndoe",
        "email": "john@example.com"
      },
      "createdAt": "2025-10-08T10:00:00Z",
      "lastModifiedAt": "2025-10-08T15:30:00Z",
      "collaboratorCount": 3,
      "fileCount": 15
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

### POST /projects
Create a new project.

**Request Body:**
```json
{
  "name": "My New Project",
  "description": "Project description here",
  "language": "JAVA",
  "visibility": "PRIVATE",
  "teamId": 1
}
```

### GET /projects/{id}
Get project details.

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "My Web App",
  "description": "A collaborative web application",
  "language": "JAVASCRIPT",
  "visibility": "PRIVATE",
  "owner": {
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com"
  },
  "team": {
    "id": 1,
    "name": "Development Team",
    "memberCount": 5
  },
  "collaborators": [
    {
      "user": {
        "id": 2,
        "username": "janedoe",
        "email": "jane@example.com"
      },
      "accessLevel": "READ_WRITE",
      "addedAt": "2025-10-08T12:00:00Z"
    }
  ],
  "createdAt": "2025-10-08T10:00:00Z",
  "lastModifiedAt": "2025-10-08T15:30:00Z"
}
```

### PUT /projects/{id}
Update project details.

### DELETE /projects/{id}
Delete project.

### POST /projects/{id}/share
Share project with users or teams.

**Request Body:**
```json
{
  "userEmails": ["colleague@example.com"],
  "teamIds": [1, 2],
  "accessLevel": "READ_WRITE",
  "message": "Invitation to collaborate on project"
}
```

## File Management Endpoints

### GET /projects/{projectId}/files
Get project file structure.

**Response (200 OK):**
```json
{
  "root": {
    "name": "project-root",
    "type": "DIRECTORY",
    "children": [
      {
        "name": "src",
        "type": "DIRECTORY",
        "children": [
          {
            "name": "App.js",
            "type": "FILE",
            "id": 1,
            "size": 1024,
            "lastModified": "2025-10-08T15:30:00Z",
            "mimeType": "application/javascript"
          }
        ]
      },
      {
        "name": "package.json",
        "type": "FILE",
        "id": 2,
        "size": 512,
        "lastModified": "2025-10-08T10:00:00Z",
        "mimeType": "application/json"
      }
    ]
  }
}
```

### GET /projects/{projectId}/files/{fileId}
Get file content.

**Response (200 OK):**
```json
{
  "id": 1,
  "fileName": "App.js",
  "filePath": "/src/App.js",
  "content": "import React from 'react';\n\nfunction App() {\n  return <div>Hello World</div>;\n}\n\nexport default App;",
  "mimeType": "application/javascript",
  "size": 1024,
  "createdAt": "2025-10-08T10:00:00Z",
  "lastModifiedAt": "2025-10-08T15:30:00Z",
  "lastModifiedBy": {
    "id": 1,
    "username": "johndoe"
  }
}
```

### POST /projects/{projectId}/files
Create new file.

**Request Body:**
```json
{
  "fileName": "NewComponent.js",
  "filePath": "/src/components/NewComponent.js",
  "content": "// New component code here",
  "mimeType": "application/javascript"
}
```

### PUT /projects/{projectId}/files/{fileId}
Update file content.

### DELETE /projects/{projectId}/files/{fileId}
Delete file.

### GET /projects/{projectId}/files/{fileId}/history
Get file version history.

**Response (200 OK):**
```json
{
  "versions": [
    {
      "id": 1,
      "versionHash": "abc123",
      "author": {
        "id": 1,
        "username": "johndoe"
      },
      "createdAt": "2025-10-08T15:30:00Z",
      "commitMessage": "Updated component logic",
      "size": 1024
    }
  ],
  "totalVersions": 5
}
```

## Team Management Endpoints

### GET /teams
Get user's teams.

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Development Team",
      "description": "Main development team",
      "owner": {
        "id": 1,
        "username": "johndoe"
      },
      "memberCount": 5,
      "projectCount": 3,
      "createdAt": "2025-10-08T10:00:00Z"
    }
  ]
}
```

### POST /teams
Create new team.

**Request Body:**
```json
{
  "name": "New Team",
  "description": "Team description"
}
```

### GET /teams/{id}
Get team details.

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Development Team",
  "description": "Main development team",
  "owner": {
    "id": 1,
    "username": "johndoe",
    "email": "john@example.com"
  },
  "members": [
    {
      "user": {
        "id": 2,
        "username": "janedoe",
        "email": "jane@example.com"
      },
      "role": "ADMIN",
      "joinedAt": "2025-10-08T12:00:00Z",
      "isActive": true
    }
  ],
  "projects": [
    {
      "id": 1,
      "name": "Team Project",
      "language": "JAVA"
    }
  ],
  "createdAt": "2025-10-08T10:00:00Z"
}
```

### POST /teams/{id}/members
Invite member to team.

**Request Body:**
```json
{
  "email": "newmember@example.com",
  "role": "EDITOR"
}
```

### PUT /teams/{id}/members/{userId}
Update member role.

### DELETE /teams/{id}/members/{userId}
Remove member from team.

## Compilation Endpoints

### POST /compile
Compile code.

**Request Body:**
```json
{
  "code": "public class Hello {\n    public static void main(String[] args) {\n        System.out.println(\"Hello World\");\n    }\n}",
  "language": "JAVA",
  "fileName": "Hello.java",
  "compilerOptions": {
    "optimizationLevel": "O2",
    "targetVersion": "11"
  }
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "output": "Compilation successful",
  "errors": [],
  "warnings": [
    {
      "line": 3,
      "column": 10,
      "message": "Unused import statement",
      "severity": "WARNING"
    }
  ],
  "compilationTimeMs": 1250,
  "executablePath": "/tmp/compile/Hello.class"
}
```

### POST /execute
Execute compiled code.

**Request Body:**
```json
{
  "executablePath": "/tmp/compile/Hello.class",
  "language": "JAVA",
  "arguments": [],
  "input": "",
  "timeoutSeconds": 30
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "output": "Hello World\n",
  "error": "",
  "exitCode": 0,
  "executionTimeMs": 245,
  "memoryUsedMB": 8.5
}
```

### GET /compile/languages
Get supported programming languages.

**Response (200 OK):**
```json
{
  "languages": [
    {
      "name": "JAVA",
      "displayName": "Java",
      "version": "11",
      "fileExtensions": [".java"],
      "compilerAvailable": true,
      "interpreterAvailable": false
    },
    {
      "name": "PYTHON",
      "displayName": "Python",
      "version": "3.9",
      "fileExtensions": [".py"],
      "compilerAvailable": false,
      "interpreterAvailable": true
    }
  ]
}
```

## Real-time Collaboration WebSocket API

### Connection
Connect to WebSocket at `/ws/collaboration/{sessionId}`

**Authentication**: Send JWT token as query parameter or in handshake headers.

### Message Types

#### Join Session
```json
{
  "type": "JOIN_SESSION",
  "payload": {
    "sessionId": "session-123",
    "userId": 1
  }
}
```

#### Code Operation
```json
{
  "type": "CODE_OPERATION",
  "payload": {
    "operationId": "op-456",
    "fileId": 1,
    "type": "INSERT",
    "position": 45,
    "content": "console.log('Hello');",
    "author": 1,
    "timestamp": 1696780800000
  }
}
```

#### Cursor Position Update
```json
{
  "type": "CURSOR_UPDATE",
  "payload": {
    "fileId": 1,
    "line": 10,
    "column": 5,
    "userId": 1
  }
}
```

#### Request Write Access
```json
{
  "type": "REQUEST_WRITE_ACCESS",
  "payload": {
    "userId": 1,
    "fileId": 1
  }
}
```

#### Transfer Write Access
```json
{
  "type": "TRANSFER_WRITE_ACCESS",
  "payload": {
    "fromUserId": 1,
    "toUserId": 2,
    "fileId": 1
  }
}
```

## Error Responses

All error responses follow this format:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid request data",
    "details": [
      {
        "field": "email",
        "message": "Email format is invalid"
      }
    ],
    "timestamp": "2025-10-08T15:30:00Z",
    "path": "/api/v1/auth/register"
  }
}
```

### Common Error Codes
- `VALIDATION_ERROR` (400) - Request validation failed
- `UNAUTHORIZED` (401) - Authentication required
- `FORBIDDEN` (403) - Insufficient permissions
- `NOT_FOUND` (404) - Resource not found
- `CONFLICT` (409) - Resource conflict
- `RATE_LIMITED` (429) - Too many requests
- `INTERNAL_ERROR` (500) - Server error

## Rate Limiting

- Authentication endpoints: 5 requests per minute per IP
- File operations: 100 requests per minute per user
- Compilation: 20 requests per minute per user
- General API: 1000 requests per hour per user

Rate limit headers are included in responses:
- `X-RateLimit-Limit`: Request limit
- `X-RateLimit-Remaining`: Remaining requests
- `X-RateLimit-Reset`: Reset time (Unix timestamp)