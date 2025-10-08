package com.devcircle.service;

import com.devcircle.entity.User;
import com.devcircle.entity.UserRole;
import com.devcircle.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService class.
 * 
 * This test class demonstrates comprehensive testing practices including:
 * - Unit testing with Mockito
 * - Test organization and naming conventions
 * - Edge case testing
 * - Exception testing
 * - Mock verification
 * - Test data builders
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private final String TEST_USERNAME = "testuser";
    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_PASSWORD = "password123";
    private final String ENCODED_PASSWORD = "encodedPassword123";

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username(TEST_USERNAME)
                .email(TEST_EMAIL)
                .passwordHash(ENCODED_PASSWORD)
                .firstName("Test")
                .lastName("User")
                .role(UserRole.USER)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create user successfully with valid data")
    void createUser_WithValidData_ShouldSucceed() {
        // Given
        when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(TEST_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User createdUser = userService.createUser(
                TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, "Test", "User");

        // Then
        assertNotNull(createdUser);
        assertEquals(TEST_USERNAME, createdUser.getUsername());
        assertEquals(TEST_EMAIL, createdUser.getEmail());
        assertEquals(ENCODED_PASSWORD, createdUser.getPasswordHash());
        assertEquals(UserRole.USER, createdUser.getRole());
        assertTrue(createdUser.getIsActive());

        verify(userRepository).existsByUsername(TEST_USERNAME);
        verify(userRepository).existsByEmail(TEST_EMAIL);
        verify(passwordEncoder).encode(TEST_PASSWORD);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when username already exists")
    void createUser_WithExistingUsername_ShouldThrowException() {
        // Given
        when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, "Test", "User")
        );

        assertEquals("Username already exists: " + TEST_USERNAME, exception.getMessage());
        verify(userRepository).existsByUsername(TEST_USERNAME);
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void createUser_WithExistingEmail_ShouldThrowException() {
        // Given
        when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, "Test", "User")
        );

        assertEquals("Email already exists: " + TEST_EMAIL, exception.getMessage());
        verify(userRepository).existsByUsername(TEST_USERNAME);
        verify(userRepository).existsByEmail(TEST_EMAIL);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should find user by ID successfully")
    void findById_WithValidId_ShouldReturnUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> foundUser = userService.findById(1L);

        // Then
        assertTrue(foundUser.isPresent());
        assertEquals(testUser, foundUser.get());
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when user not found by ID")
    void findById_WithInvalidId_ShouldReturnEmpty() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<User> foundUser = userService.findById(999L);

        // Then
        assertFalse(foundUser.isPresent());
        verify(userRepository).findById(999L);
    }

    @Test
    @DisplayName("Should find user by username successfully")
    void findByUsername_WithValidUsername_ShouldReturnUser() {
        // Given
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> foundUser = userService.findByUsername(TEST_USERNAME);

        // Then
        assertTrue(foundUser.isPresent());
        assertEquals(testUser, foundUser.get());
        verify(userRepository).findByUsername(TEST_USERNAME);
    }

    @Test
    @DisplayName("Should find user by email successfully")
    void findByEmail_WithValidEmail_ShouldReturnUser() {
        // Given
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> foundUser = userService.findByEmail(TEST_EMAIL);

        // Then
        assertTrue(foundUser.isPresent());
        assertEquals(testUser, foundUser.get());
        verify(userRepository).findByEmail(TEST_EMAIL);
    }

    @Test
    @DisplayName("Should get active users with pagination")
    void getActiveUsers_WithPagination_ShouldReturnPagedResults() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageable, 1);
        
        when(userRepository.findActiveUsers(pageable)).thenReturn(userPage);

        // When
        Page<User> result = userService.getActiveUsers(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(testUser, result.getContent().get(0));
        verify(userRepository).findActiveUsers(pageable);
    }

    @Test
    @DisplayName("Should search users by term")
    void searchUsers_WithSearchTerm_ShouldReturnMatchingUsers() {
        // Given
        String searchTerm = "test";
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageable, 1);
        
        when(userRepository.searchUsers(searchTerm, pageable)).thenReturn(userPage);

        // When
        Page<User> result = userService.searchUsers(searchTerm, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testUser, result.getContent().get(0));
        verify(userRepository).searchUsers(searchTerm, pageable);
    }

    @Test
    @DisplayName("Should update user profile successfully")
    void updateProfile_WithValidData_ShouldUpdateUser() {
        // Given
        String newFirstName = "Updated";
        String newLastName = "Name";
        String newProfileImage = "http://example.com/image.jpg";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User updatedUser = userService.updateProfile(1L, newFirstName, newLastName, newProfileImage);

        // Then
        assertNotNull(updatedUser);
        verify(userRepository).findById(1L);
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when updating profile of non-existent user")
    void updateProfile_WithInvalidUserId_ShouldThrowException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateProfile(999L, "New", "Name", "http://example.com/image.jpg")
        );

        assertEquals("User not found with ID: 999", exception.getMessage());
        verify(userRepository).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should change password successfully with valid current password")
    void changePassword_WithValidCurrentPassword_ShouldSucceed() {
        // Given
        String currentPassword = "currentPassword";
        String newPassword = "newPassword";
        String newEncodedPassword = "newEncodedPassword";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(currentPassword, ENCODED_PASSWORD)).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn(newEncodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.changePassword(1L, currentPassword, newPassword);

        // Then
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches(currentPassword, ENCODED_PASSWORD);
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when changing password with invalid current password")
    void changePassword_WithInvalidCurrentPassword_ShouldThrowException() {
        // Given
        String currentPassword = "wrongPassword";
        String newPassword = "newPassword";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(currentPassword, ENCODED_PASSWORD)).thenReturn(false);

        // When
        boolean result = userService.changePassword(1L, currentPassword, newPassword);

        // Then
        assertFalse(result);
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches(currentPassword, ENCODED_PASSWORD);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should check username availability correctly")
    void isUsernameAvailable_ShouldReturnCorrectAvailability() {
        // Given
        when(userRepository.existsByUsername("available")).thenReturn(false);
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        // When & Then
        assertTrue(userService.isUsernameAvailable("available"));
        assertFalse(userService.isUsernameAvailable("taken"));
        
        verify(userRepository).existsByUsername("available");
        verify(userRepository).existsByUsername("taken");
    }

    @Test
    @DisplayName("Should check email availability correctly")
    void isEmailAvailable_ShouldReturnCorrectAvailability() {
        // Given
        when(userRepository.existsByEmail("available@example.com")).thenReturn(false);
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        // When & Then
        assertTrue(userService.isEmailAvailable("available@example.com"));
        assertFalse(userService.isEmailAvailable("taken@example.com"));
        
        verify(userRepository).existsByEmail("available@example.com");
        verify(userRepository).existsByEmail("taken@example.com");
    }

    @Test
    @DisplayName("Should deactivate user successfully")
    void deactivateUser_WithValidId_ShouldDeactivateUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.deactivateUser(1L);

        // Then
        verify(userRepository).findById(1L);
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw exception when deactivating non-existent user")
    void deactivateUser_WithInvalidId_ShouldReturnFalse() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        boolean result = userService.deactivateUser(999L);

        // Then
        assertFalse(result);
        verify(userRepository).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user role successfully")
    void updateUserRole_WithValidData_ShouldUpdateRole() {
        // Given
        UserRole newRole = UserRole.MODERATOR;
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.updateUserRole(1L, newRole);

        // Then
        verify(userRepository).findById(1L);
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should get user statistics successfully")
    void getUserStatistics_WithValidUserId_ShouldReturnStatistics() {
        // Given
        Object[] mockStats = {5L, 3L, 10L}; // projectCount, teamCount, collaborationCount
        when(userRepository.getUserStatistics(1L)).thenReturn(mockStats);

        // When
        UserService.UserStatistics stats = userService.getUserStatistics(1L);

        // Then
        assertNotNull(stats);
        assertEquals(5L, stats.getProjectCount());
        assertEquals(3L, stats.getTeamCount());
        assertEquals(10L, stats.getCollaborationCount());
        verify(userRepository).getUserStatistics(1L);
    }

    @Test
    @DisplayName("Should return default statistics when no data available")
    void getUserStatistics_WithNoData_ShouldReturnDefaultStats() {
        // Given
        when(userRepository.getUserStatistics(1L)).thenReturn(null);

        // When
        UserService.UserStatistics stats = userService.getUserStatistics(1L);

        // Then
        assertNotNull(stats);
        assertEquals(0L, stats.getProjectCount());
        assertEquals(0L, stats.getTeamCount());
        assertEquals(0L, stats.getCollaborationCount());
        verify(userRepository).getUserStatistics(1L);
    }
}