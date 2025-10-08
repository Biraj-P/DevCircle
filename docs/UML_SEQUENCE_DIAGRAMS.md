# UML Sequence Diagrams - DevCircle Platform

## 1. User Authentication Flow

```mermaid
sequenceDiagram
    participant Client as React Client
    participant Gateway as API Gateway
    participant AuthService as Authentication Service
    participant UserRepo as User Repository
    participant JWT as JWT Provider
    participant DB as PostgreSQL Database
    
    Client->>+Gateway: POST /api/auth/login
    Gateway->>+AuthService: authenticate(credentials)
    AuthService->>+UserRepo: findByUsernameOrEmail(username)
    UserRepo->>+DB: SELECT * FROM users WHERE...
    DB-->>-UserRepo: User entity
    UserRepo-->>-AuthService: Optional<User>
    
    alt User exists and password valid
        AuthService->>AuthService: validatePassword(password)
        AuthService->>+JWT: createToken(user)
        JWT-->>-AuthService: JWT token
        AuthService->>+JWT: createRefreshToken(user)
        JWT-->>-AuthService: Refresh token
        AuthService-->>-Gateway: AuthenticationResponse
        Gateway-->>-Client: 200 OK + tokens
    else Invalid credentials
        AuthService-->>-Gateway: AuthenticationException
        Gateway-->>-Client: 401 Unauthorized
    end
```

## 2. Real-time Code Collaboration Flow

```mermaid
sequenceDiagram
    participant User1 as User 1 (Host)
    participant User2 as User 2 (Collaborator)
    participant WebSocket as WebSocket Handler
    participant CollabService as Collaboration Service
    participant OpTransform as Operational Transform
    participant FileService as File Service
    participant DB as Database
    
    User1->>+WebSocket: Connect to session
    WebSocket->>+CollabService: createSession(projectId, userId)
    CollabService->>+FileService: getProjectFiles(projectId)
    FileService->>+DB: SELECT files...
    DB-->>-FileService: File list
    FileService-->>-CollabService: ProjectFiles
    CollabService-->>-WebSocket: SessionCreated
    WebSocket-->>-User1: Session ready
    
    User2->>+WebSocket: Join session
    WebSocket->>+CollabService: joinSession(sessionId, userId)
    CollabService->>CollabService: validatePermissions(userId, projectId)
    CollabService-->>-WebSocket: ParticipantAdded
    WebSocket-->>User1: User2 joined
    WebSocket-->>-User2: Session state
    
    User1->>+WebSocket: Code edit operation
    WebSocket->>+CollabService: processOperation(operation)
    CollabService->>+OpTransform: transform(operation, pendingOps)
    OpTransform-->>-CollabService: TransformedOperation
    CollabService->>+FileService: applyOperation(fileId, operation)
    FileService->>+DB: UPDATE file_content...
    DB-->>-FileService: Success
    FileService-->>-CollabService: FileUpdated
    CollabService-->>-WebSocket: OperationApplied
    WebSocket-->>User2: Live code update
    WebSocket-->>-User1: Operation confirmed
```

## 3. Code Compilation and Execution Flow

```mermaid
sequenceDiagram
    participant Client as React Client
    participant Gateway as API Gateway
    participant CompileService as Compilation Service
    participant CompilerStrategy as Compiler Strategy
    participant DockerManager as Docker Manager
    participant ExecutionEnv as Execution Environment
    participant ResourceMonitor as Resource Monitor
    
    Client->>+Gateway: POST /api/compile
    Gateway->>+CompileService: compile(request)
    CompileService->>CompileService: validateCode(code, language)
    CompileService->>+CompilerStrategy: compile(code, options)
    
    CompilerStrategy->>+DockerManager: createContainer(language)
    DockerManager-->>-CompilerStrategy: Container ID
    
    CompilerStrategy->>+ExecutionEnv: setupEnvironment(container)
    ExecutionEnv-->>-CompilerStrategy: Environment ready
    
    CompilerStrategy->>+ExecutionEnv: compile(sourceCode)
    ExecutionEnv->>+ResourceMonitor: startMonitoring(container)
    ResourceMonitor-->>-ExecutionEnv: Monitoring active
    
    ExecutionEnv->>ExecutionEnv: Execute compilation
    
    alt Compilation successful
        ExecutionEnv-->>-CompilerStrategy: Compilation success
        CompilerStrategy-->>-CompileService: CompilationResult
        CompileService-->>-Gateway: 200 OK + result
        Gateway-->>-Client: Compilation result
    else Compilation failed
        ExecutionEnv-->>-CompilerStrategy: Compilation errors
        CompilerStrategy-->>-CompileService: CompilationResult with errors
        CompileService-->>-Gateway: 200 OK + errors
        Gateway-->>-Client: Compilation errors
    end
    
    CompilerStrategy->>DockerManager: cleanupContainer(containerId)
```

## 4. Team Management and Project Sharing Flow

```mermaid
sequenceDiagram
    participant Owner as Team Owner
    participant Gateway as API Gateway
    participant TeamService as Team Service
    participant ProjectService as Project Service
    participant EmailService as Email Service
    participant NotificationService as Notification Service
    participant DB as Database
    
    Owner->>+Gateway: POST /api/teams
    Gateway->>+TeamService: createTeam(request)
    TeamService->>+DB: INSERT INTO teams...
    DB-->>-TeamService: Team created
    TeamService-->>-Gateway: Team entity
    Gateway-->>-Owner: 201 Created
    
    Owner->>+Gateway: POST /api/teams/{id}/members
    Gateway->>+TeamService: inviteMember(teamId, email, role)
    TeamService->>+DB: SELECT team...
    DB-->>-TeamService: Team entity
    TeamService->>TeamService: validateOwnership(owner, team)
    TeamService->>+EmailService: sendInvitation(email, team, role)
    EmailService-->>-TeamService: Email sent
    TeamService->>+NotificationService: createInviteNotification(...)
    NotificationService-->>-TeamService: Notification created
    TeamService-->>-Gateway: Invitation sent
    Gateway-->>-Owner: 200 OK
    
    Owner->>+Gateway: POST /api/projects/{id}/share
    Gateway->>+ProjectService: shareProject(projectId, teamId, accessLevel)
    ProjectService->>+DB: SELECT project...
    DB-->>-ProjectService: Project entity
    ProjectService->>ProjectService: validateOwnership(owner, project)
    ProjectService->>+TeamService: getTeamMembers(teamId)
    TeamService->>+DB: SELECT team_members...
    DB-->>-TeamService: Team members
    TeamService-->>-ProjectService: List<TeamMember>
    
    loop For each team member
        ProjectService->>+DB: INSERT INTO project_collaborators...
        DB-->>-ProjectService: Collaborator added
        ProjectService->>+NotificationService: notifyProjectShared(member, project)
        NotificationService-->>-ProjectService: Notification sent
    end
    
    ProjectService-->>-Gateway: Project shared
    Gateway-->>-Owner: 200 OK
```

## 5. File Operations and Auto-save Flow

```mermaid
sequenceDiagram
    participant Client as React Client
    participant WebSocket as WebSocket Handler
    participant FileService as File Service
    participant VersionService as Version Service
    participant CacheService as Cache Service
    participant DB as Database
    participant BackupService as Backup Service
    
    Client->>+WebSocket: File content changed
    WebSocket->>+FileService: updateFileContent(fileId, content, userId)
    
    FileService->>+CacheService: cacheContent(fileId, content)
    CacheService-->>-FileService: Content cached
    
    FileService->>FileService: startAutoSaveTimer(fileId)
    
    Note over FileService: Auto-save timer (5 seconds)
    
    FileService->>+VersionService: createVersion(fileId, content, userId)
    VersionService->>+DB: INSERT INTO file_versions...
    DB-->>-VersionService: Version created
    VersionService-->>-FileService: Version saved
    
    FileService->>+DB: UPDATE project_files SET content...
    DB-->>-FileService: File updated
    
    FileService->>+BackupService: scheduleBackup(fileId)
    BackupService-->>-FileService: Backup scheduled
    
    FileService-->>-WebSocket: File saved
    WebSocket-->>-Client: Auto-save confirmation
    
    Note over Client,BackupService: Periodic backup (every 30 minutes)
    
    BackupService->>+DB: SELECT file content...
    DB-->>-BackupService: File data
    BackupService->>BackupService: createBackup(files)
    BackupService->>BackupService: uploadToCloudStorage(backup)
```

## 6. Error Handling and Recovery Flow

```mermaid
sequenceDiagram
    participant Client as React Client
    participant Gateway as API Gateway
    participant Service as Any Service
    participant ErrorHandler as Global Error Handler
    participant Logger as Logging Service
    participant NotificationService as Notification Service
    participant Monitor as Monitoring Service
    
    Client->>+Gateway: API Request
    Gateway->>+Service: Process request
    Service->>Service: Business logic execution
    
    alt Service Exception
        Service-->>-Gateway: Custom Exception
        Gateway->>+ErrorHandler: handleException(exception)
        ErrorHandler->>+Logger: logError(exception, context)
        Logger-->>-ErrorHandler: Error logged
        ErrorHandler->>+Monitor: recordMetric(errorType, service)
        Monitor-->>-ErrorHandler: Metric recorded
        
        alt Critical Error
            ErrorHandler->>+NotificationService: notifyAdmins(error)
            NotificationService-->>-ErrorHandler: Notification sent
        end
        
        ErrorHandler-->>-Gateway: ErrorResponse
        Gateway-->>-Client: 500/400 with error details
        
    else Success
        Service-->>-Gateway: Success response
        Gateway-->>-Client: 200 OK
    end
    
    alt Client-side Error Recovery
        Client->>Client: detectNetworkError()
        Client->>Client: showRetryDialog()
        Client->>+Gateway: Retry request
        Gateway-->>-Client: Response
    end
```

## 7. System Monitoring and Health Check Flow

```mermaid
sequenceDiagram
    participant HealthEndpoint as Health Check Endpoint
    participant ServiceRegistry as Service Registry
    participant Database as Database
    participant Cache as Redis Cache
    participant FileSystem as File System
    participant Monitor as Monitoring Service
    participant AlertManager as Alert Manager
    
    loop Every 30 seconds
        HealthEndpoint->>+Database: SELECT 1
        Database-->>-HealthEndpoint: OK/Error
        
        HealthEndpoint->>+Cache: PING
        Cache-->>-HealthEndpoint: PONG/Error
        
        HealthEndpoint->>+FileSystem: Check disk space
        FileSystem-->>-HealthEndpoint: Available space
        
        HealthEndpoint->>HealthEndpoint: aggregateHealthStatus()
        
        HealthEndpoint->>+Monitor: recordHealthMetrics(status)
        Monitor-->>-HealthEndpoint: Metrics recorded
        
        alt Health check failed
            HealthEndpoint->>+AlertManager: triggerAlert(service, issue)
            AlertManager->>AlertManager: evaluateAlertRules()
            AlertManager->>+NotificationService: sendAlert(admins, details)
            NotificationService-->>-AlertManager: Alert sent
            AlertManager-->>-HealthEndpoint: Alert triggered
        end
        
        HealthEndpoint->>+ServiceRegistry: updateServiceStatus(healthy/unhealthy)
        ServiceRegistry-->>-HealthEndpoint: Status updated
    end
```

These sequence diagrams illustrate the key interactions and flows within the DevCircle platform, showing how different components collaborate to provide the required functionality while maintaining security, reliability, and performance.