
package com.exam.service;

import com.exam.dao.AdminDAO;
import com.exam.model.Admin;
import com.exam.security.PasswordUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {

    private AdminDAO adminDAO;
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminDAO = mock(AdminDAO.class);
        adminService = new AdminService(adminDAO);
    }

    // 1. Successful admin registration
    @Test
    void shouldRegisterAdminWithHashedPassword() throws SQLException {

        Admin admin = new Admin(
                0, "Test Admin", "admin@test.com", "admin123"
        );

        when(adminDAO.emailExists("admin@test.com")).thenReturn(false);
        when(adminDAO.registerAdmin(admin)).thenReturn(true);

        boolean result = adminService.registerAdmin(admin);

        assertTrue(result);
        assertTrue(
                PasswordUtil.verifyPassword("admin123", admin.getPassword())
        );
        assertNotEquals("admin123", admin.getPassword());

        verify(adminDAO).emailExists("admin@test.com");
        verify(adminDAO).registerAdmin(admin);
    }

    // 2. Reject empty admin name
    @Test
    void shouldRejectAdminWithEmptyName() throws SQLException {

        Admin admin = new Admin(
                0, "   ", "admin@test.com", "admin123"
        );

        boolean result = adminService.registerAdmin(admin);

        assertFalse(result);
        verify(adminDAO, never()).registerAdmin(any());
    }

    // 3. Reject invalid email
    @Test
    void shouldRejectAdminWithInvalidEmail() throws SQLException {

        Admin admin = new Admin(
                0, "Test Admin", "invalid-email", "admin123"
        );

        boolean result = adminService.registerAdmin(admin);

        assertFalse(result);
        verify(adminDAO, never()).registerAdmin(any());
    }

    // 4. Reject short password
    @Test
    void shouldRejectAdminWithShortPassword() throws SQLException {

        Admin admin = new Admin(
                0, "Test Admin", "admin@test.com", "123"
        );

        boolean result = adminService.registerAdmin(admin);

        assertFalse(result);
        verify(adminDAO, never()).registerAdmin(any());
    }

    // 5. Reject duplicate email
    @Test
    void shouldRejectDuplicateAdminEmail() throws SQLException {

        Admin admin = new Admin(
                0, "Test Admin", "admin@test.com", "admin123"
        );

        when(adminDAO.emailExists("admin@test.com")).thenReturn(true);

        boolean result = adminService.registerAdmin(admin);

        assertFalse(result);
        verify(adminDAO, never()).registerAdmin(any());
    }

    // 6. Handle database registration failure
    @Test
    void shouldReturnFalseWhenAdminRegistrationFails() throws SQLException {

        Admin admin = new Admin(
                0, "Test Admin", "admin@test.com", "admin123"
        );

        when(adminDAO.emailExists("admin@test.com")).thenReturn(false);
        when(adminDAO.registerAdmin(admin)).thenReturn(false);

        boolean result = adminService.registerAdmin(admin);

        assertFalse(result);
    }

    // 7. Successful login using BCrypt password
    @Test
    void shouldLoginWithCorrectBCryptPassword() throws SQLException {

        String hashedPassword = PasswordUtil.hashPassword("admin123");

        Admin admin = new Admin(
                1, "Test Admin", "admin@test.com", hashedPassword
        );

        when(adminDAO.findAdminByEmail("admin@test.com"))
                .thenReturn(admin);

        Admin result = adminService.loginAdmin(
                "admin@test.com", "admin123"
        );

        assertNotNull(result);
        assertEquals("Test Admin", result.getName());
        assertEquals("admin@test.com", result.getEmail());
        assertEquals("", result.getPassword());
    }

    // 8. Reject incorrect BCrypt password
    @Test
    void shouldRejectIncorrectBCryptPassword() throws SQLException {

        String hashedPassword = PasswordUtil.hashPassword("admin123");

        Admin admin = new Admin(
                1, "Test Admin", "admin@test.com", hashedPassword
        );

        when(adminDAO.findAdminByEmail("admin@test.com"))
                .thenReturn(admin);

        Admin result = adminService.loginAdmin(
                "admin@test.com", "wrong123"
        );

        assertNull(result);
    }

    // 9. Reject login when admin does not exist
    @Test
    void shouldRejectLoginWhenAdminDoesNotExist() throws SQLException {

        when(adminDAO.findAdminByEmail("unknown@test.com"))
                .thenReturn(null);

        Admin result = adminService.loginAdmin(
                "unknown@test.com", "admin123"
        );

        assertNull(result);
    }

    // 10. Reject empty login credentials
    @Test
    void shouldRejectLoginWithEmptyCredentials() throws SQLException {

        assertNull(adminService.loginAdmin("", "admin123"));
        assertNull(adminService.loginAdmin("admin@test.com", ""));
        assertNull(adminService.loginAdmin(null, "admin123"));
        assertNull(adminService.loginAdmin("admin@test.com", null));

        verify(adminDAO, never()).findAdminByEmail(anyString());
    }

    // 11. Upgrade old plain-text password to BCrypt
    @Test
    void shouldUpgradeLegacyPasswordToBCryptAfterSuccessfulLogin()
            throws SQLException {

        Admin admin = new Admin(
                1, "Test Admin", "admin@test.com", "admin123"
        );

        when(adminDAO.findAdminByEmail("admin@test.com"))
                .thenReturn(admin);

        when(adminDAO.updatePassword(
                eq(1), anyString()
        )).thenReturn(true);

        Admin result = adminService.loginAdmin(
                "admin@test.com", "admin123"
        );

        assertNotNull(result);
        assertEquals("", result.getPassword());

        verify(adminDAO).updatePassword(
                eq(1),
                argThat(hash ->
                        PasswordUtil.verifyPassword("admin123", hash)
                )
        );
    }

    // 12. Handle failure during legacy password upgrade
    @Test
    void shouldThrowExceptionWhenLegacyPasswordUpgradeFails()
            throws SQLException {

        Admin admin = new Admin(
                1, "Test Admin", "admin@test.com", "admin123"
        );

        when(adminDAO.findAdminByEmail("admin@test.com"))
                .thenReturn(admin);

        when(adminDAO.updatePassword(
                eq(1), anyString()
        )).thenReturn(false);

        assertThrows(
                SQLException.class,
                () -> adminService.loginAdmin(
                        "admin@test.com", "admin123"
                )
        );
    }
}
