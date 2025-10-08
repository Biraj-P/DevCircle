# Class Diagrams - DevCircle Platform

## 1. Core Domain Models

### User Management Domain

```mermaid
classDiagram
    class User {
        -Long id
        -String username
        -String email
        -String passwordHash
        -String firstName
        -String lastName
        -UserRole role
        -LocalDateTime createdAt
        -LocalDateTime lastLoginAt
        -boolean isActive
        -String profileImageUrl
        +validatePassword(String password) boolean
        +updateProfile(UserProfileDto profile) void
        +deactivate() void
    }
    
    class UserRole {
        <<enumeration>>
        ADMIN
        USER
        MODERATOR
    }
    
    class Team {
        -Long id
        -String name
        -String description
        -User owner
        -Set~TeamMember~ members
        -LocalDateTime createdAt
        -boolean isActive
        +addMember(User user, TeamRole role) void
        +removeMember(User user) void
        +updateMemberRole(User user, TeamRole role) void
        +getActiveMembers() Set~TeamMember~
    }
    
    class TeamMember {
        -Long id
        -User user
        -Team team
        -TeamRole role
        -LocalDateTime joinedAt
        -boolean isActive
        +hasPermission(Permission permission) boolean
    }
    
    class TeamRole {
        <<enumeration>>
        OWNER
        ADMIN
        EDITOR
        VIEWER
    }
    
    User ||--o{ TeamMember : "belongs to"
    Team ||--o{ TeamMember : "has"
    User ||--|| UserRole : "has"
    TeamMember ||--|| TeamRole : "has"
```

### Project and File Management Domain

```mermaid
classDiagram
    class Project {
        -Long id
        -String name
        -String description
        -User owner
        -Team team
        -ProjectVisibility visibility
        -String language
        -LocalDateTime createdAt
        -LocalDateTime lastModifiedAt
        -Set~ProjectFile~ files
        -Set~ProjectCollaborator~ collaborators
        +createFile(String path, String content) ProjectFile
        +deleteFile(String path) void
        +shareWithUser(User user, AccessLevel access) void
        +getFileStructure() FileTreeNode
    }
    
    class ProjectFile {
        -Long id
        -String fileName
        -String filePath
        -String content
        -String mimeType
        -Long fileSize
        -LocalDateTime createdAt
        -LocalDateTime lastModifiedAt
        -User lastModifiedBy
        -Project project
        -FileVersion currentVersion
        +updateContent(String content, User user) void
        +createVersion() FileVersion
        +getHistory() List~FileVersion~
    }
    
    class FileVersion {
        -Long id
        -ProjectFile file
        -String content
        -String versionHash
        -User author
        -LocalDateTime createdAt
        -String commitMessage
        +compareWith(FileVersion other) FileDiff
    }
    
    class ProjectCollaborator {
        -Long id
        -Project project
        -User user
        -AccessLevel accessLevel
        -LocalDateTime addedAt
        -boolean isActive
        +hasWriteAccess() boolean
        +hasReadAccess() boolean
    }
    
    class AccessLevel {
        <<enumeration>>
        READ_ONLY
        READ_WRITE
        ADMIN
    }
    
    class ProjectVisibility {
        <<enumeration>>
        PUBLIC
        PRIVATE
        TEAM_ONLY
    }
    
    Project ||--o{ ProjectFile : "contains"
    Project ||--o{ ProjectCollaborator : "has"
    ProjectFile ||--o{ FileVersion : "versioned by"
    ProjectCollaborator ||--|| AccessLevel : "has"
    Project ||--|| ProjectVisibility : "has"
```

### Real-time Collaboration Domain

```mermaid
classDiagram
    class CollaborationSession {
        -String sessionId
        -Project project
        -User host
        -Set~SessionParticipant~ participants
        -LocalDateTime startTime
        -LocalDateTime endTime
        -SessionStatus status
        -Map~String, Object~ metadata
        +addParticipant(User user, AccessLevel access) void
        +removeParticipant(User user) void
        +transferWriteAccess(User from, User to) void
        +broadcastOperation(OperationDto operation) void
    }
    
    class SessionParticipant {
        -String id
        -User user
        -CollaborationSession session
        -AccessLevel currentAccess
        -LocalDateTime joinedAt
        -boolean isActive
        -CursorPosition lastCursorPosition
        +updateCursorPosition(int line, int column) void
        +requestWriteAccess() void
    }
    
    class OperationDto {
        -String operationId
        -OperationType type
        -String fileId
        -int startPosition
        -int endPosition
        -String content
        -User author
        -long timestamp
        +apply(String documentContent) String
        +invert() OperationDto
    }
    
    class OperationType {
        <<enumeration>>
        INSERT
        DELETE
        RETAIN
        FORMAT
    }
    
    class CursorPosition {
        -int line
        -int column
        -String fileId
        -LocalDateTime lastUpdated
    }
    
    class SessionStatus {
        <<enumeration>>
        ACTIVE
        PAUSED
        ENDED
    }
    
    CollaborationSession ||--o{ SessionParticipant : "includes"
    SessionParticipant ||--|| CursorPosition : "has"
    SessionParticipant ||--|| AccessLevel : "has"
    CollaborationSession ||--|| SessionStatus : "has"
    OperationDto ||--|| OperationType : "has"
```

## 2. Service Layer Classes

### Authentication and Security Services

```mermaid
classDiagram
    class AuthenticationService {
        -UserRepository userRepository
        -PasswordEncoder passwordEncoder
        -JwtTokenProvider jwtTokenProvider
        -EmailService emailService
        +authenticate(LoginRequest request) AuthenticationResponse
        +register(RegisterRequest request) User
        +refreshToken(String refreshToken) AuthenticationResponse
        +forgotPassword(String email) void
        +resetPassword(String token, String newPassword) void
        +validateToken(String token) boolean
    }
    
    class JwtTokenProvider {
        -String secretKey
        -long tokenValidityInMilliseconds
        +createToken(User user) String
        +createRefreshToken(User user) String
        +validateToken(String token) boolean
        +getUserFromToken(String token) User
        +getExpirationDateFromToken(String token) Date
    }
    
    class SecurityConfig {
        -AuthenticationService authService
        -JwtTokenProvider tokenProvider
        +configure(HttpSecurity http) void
        +corsConfigurationSource() CorsConfigurationSource
        +passwordEncoder() PasswordEncoder
    }
    
    class PermissionService {
        -ProjectRepository projectRepository
        -TeamRepository teamRepository
        +hasProjectAccess(User user, Long projectId, AccessLevel required) boolean
        +hasTeamAccess(User user, Long teamId, TeamRole required) boolean
        +canEditFile(User user, Long fileId) boolean
        +canShareProject(User user, Long projectId) boolean
    }
    
    AuthenticationService --> JwtTokenProvider : uses
    SecurityConfig --> AuthenticationService : uses
    SecurityConfig --> JwtTokenProvider : uses
```

### Code Compilation Services

```mermaid
classDiagram
    class CompilationService {
        -Map~Language, CompilerStrategy~ compilerStrategies
        -ExecutionEnvironmentFactory environmentFactory
        -ResourceLimitService resourceLimitService
        +compile(CompilationRequest request) CompilationResult
        +execute(ExecutionRequest request) ExecutionResult
        +getSupportedLanguages() Set~Language~
        +validateCode(String code, Language language) ValidationResult
    }
    
    class CompilerStrategy {
        <<interface>>
        +compile(String code, CompilerOptions options) CompilationResult
        +getLanguage() Language
        +getDefaultOptions() CompilerOptions
    }
    
    class JavaCompilerStrategy {
        -String jdkPath
        -String classpathSettings
        +compile(String code, CompilerOptions options) CompilationResult
        +getLanguage() Language
        +getDefaultOptions() CompilerOptions
    }
    
    class PythonCompilerStrategy {
        -String pythonPath
        -Map~String, String~ environmentVariables
        +compile(String code, CompilerOptions options) CompilationResult
        +getLanguage() Language
        +getDefaultOptions() CompilerOptions
    }
    
    class ExecutionEnvironment {
        -String containerId
        -Language language
        -ResourceLimits limits
        -SecurityContext securityContext
        +execute(String code, List~String~ args) ExecutionResult
        +installPackage(String packageName) void
        +cleanup() void
    }
    
    class CompilationResult {
        -boolean success
        -String output
        -List~CompilationError~ errors
        -List~CompilationWarning~ warnings
        -String executablePath
        -long compilationTimeMs
    }
    
    CompilationService --> CompilerStrategy : uses
    CompilerStrategy <|-- JavaCompilerStrategy : implements
    CompilerStrategy <|-- PythonCompilerStrategy : implements
    CompilationService --> ExecutionEnvironment : creates
```

## 3. Repository Layer Classes

```mermaid
classDiagram
    class BaseRepository~T, ID~ {
        <<interface>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +delete(T entity) void
        +deleteById(ID id) void
        +existsById(ID id) boolean
    }
    
    class UserRepository {
        <<interface>>
        +findByUsername(String username) Optional~User~
        +findByEmail(String email) Optional~User~
        +findByUsernameOrEmail(String usernameOrEmail) Optional~User~
        +existsByUsername(String username) boolean
        +existsByEmail(String email) boolean
        +findActiveUsers() List~User~
    }
    
    class ProjectRepository {
        <<interface>>
        +findByOwner(User owner) List~Project~
        +findByTeam(Team team) List~Project~
        +findPublicProjects() List~Project~
        +findByCollaborator(User user) List~Project~
        +findByNameContaining(String name) List~Project~
        +countByOwner(User owner) long
    }
    
    class TeamRepository {
        <<interface>>
        +findByOwner(User owner) List~Team~
        +findByMembersUser(User user) List~Team~
        +findByNameContaining(String name) List~Team~
        +findActiveTeams() List~Team~
    }
    
    class ProjectFileRepository {
        <<interface>>
        +findByProject(Project project) List~ProjectFile~
        +findByProjectAndFilePath(Project project, String filePath) Optional~ProjectFile~
        +findByProjectId(Long projectId) List~ProjectFile~
        +deleteByProject(Project project) void
    }
    
    BaseRepository <|-- UserRepository : extends
    BaseRepository <|-- ProjectRepository : extends
    BaseRepository <|-- TeamRepository : extends
    BaseRepository <|-- ProjectFileRepository : extends
```

## 4. Controller Layer Classes

```mermaid
classDiagram
    class AuthController {
        -AuthenticationService authService
        -UserService userService
        +login(LoginRequest request) ResponseEntity~AuthResponse~
        +register(RegisterRequest request) ResponseEntity~User~
        +refreshToken(RefreshTokenRequest request) ResponseEntity~AuthResponse~
        +logout(HttpServletRequest request) ResponseEntity~Void~
        +forgotPassword(ForgotPasswordRequest request) ResponseEntity~Void~
    }
    
    class ProjectController {
        -ProjectService projectService
        -FileService fileService
        -PermissionService permissionService
        +createProject(CreateProjectRequest request) ResponseEntity~Project~
        +getProject(Long id) ResponseEntity~ProjectDto~
        +updateProject(Long id, UpdateProjectRequest request) ResponseEntity~Project~
        +deleteProject(Long id) ResponseEntity~Void~
        +shareProject(Long id, ShareProjectRequest request) ResponseEntity~Void~
        +getProjectFiles(Long id) ResponseEntity~List~ProjectFileDto~~
    }
    
    class CollaborationController {
        -CollaborationService collaborationService
        -WebSocketSessionManager sessionManager
        +startSession(StartSessionRequest request) ResponseEntity~CollaborationSession~
        +joinSession(String sessionId) ResponseEntity~SessionParticipant~
        +leaveSession(String sessionId) ResponseEntity~Void~
        +transferWriteAccess(TransferAccessRequest request) ResponseEntity~Void~
    }
    
    class CompilationController {
        -CompilationService compilationService
        -ProjectFileService fileService
        +compileCode(CompileRequest request) ResponseEntity~CompilationResult~
        +executeCode(ExecuteRequest request) ResponseEntity~ExecutionResult~
        +getSupportedLanguages() ResponseEntity~Set~Language~~
        +validateSyntax(ValidateRequest request) ResponseEntity~ValidationResult~
    }
    
    AuthController --> AuthenticationService : uses
    ProjectController --> ProjectService : uses
    CollaborationController --> CollaborationService : uses
    CompilationController --> CompilationService : uses
```

This class diagram provides a comprehensive overview of the system architecture following SOLID principles and clean code practices. Each class has a clear responsibility, and the relationships between classes are well-defined through interfaces and dependency injection.