
package com.exam.service;

import com.exam.dao.StudentDAO;
import com.exam.model.Student;
import com.exam.security.PasswordUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    private StudentDAO studentDAO;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentDAO = mock(StudentDAO.class);
        studentService = new StudentService(studentDAO);
    }

    @Test
    void shouldRegisterStudentWithHashedPassword() throws Exception {

        Student student = new Student(
                0, "Test Student", "test@example.com", "secret123"
        );

        when(studentDAO.emailExists("test@example.com"))
                .thenReturn(false);

        when(studentDAO.registerStudent(student))
                .thenReturn(true);

        boolean result = studentService.registerStudent(student);

        assertTrue(result);
        assertNotEquals("secret123", student.getPassword());
        assertTrue(
                PasswordUtil.verifyPassword(
                        "secret123", student.getPassword()
                )
        );

        verify(studentDAO).emailExists("test@example.com");
        verify(studentDAO).registerStudent(student);
    }

    @Test
    void shouldRejectStudentWithEmptyName() throws Exception {

        Student student = new Student(
                0, "   ", "test@example.com", "secret123"
        );

        boolean result = studentService.registerStudent(student);

        assertFalse(result);
        verifyNoInteractions(studentDAO);
    }

    @Test
    void shouldRejectStudentWithInvalidEmail() throws Exception {

        Student student = new Student(
                0, "Test Student", "invalid-email", "secret123"
        );

        boolean result = studentService.registerStudent(student);

        assertFalse(result);
        verifyNoInteractions(studentDAO);
    }

    @Test
    void shouldRejectStudentWithShortPassword() throws Exception {

        Student student = new Student(
                0, "Test Student", "test@example.com", "123"
        );

        boolean result = studentService.registerStudent(student);

        assertFalse(result);
        verifyNoInteractions(studentDAO);
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        Student student = new Student(
                0, "Test Student", "test@example.com", "secret123"
        );

        when(studentDAO.emailExists("test@example.com"))
                .thenReturn(true);

        boolean result = studentService.registerStudent(student);

        assertFalse(result);

        verify(studentDAO).emailExists("test@example.com");
        verify(studentDAO, never()).registerStudent(any(Student.class));
    }

    @Test
    void shouldReturnFalseWhenDatabaseRegistrationFails()
            throws Exception {

        Student student = new Student(
                0, "Test Student", "test@example.com", "secret123"
        );

        when(studentDAO.emailExists("test@example.com"))
                .thenReturn(false);

        when(studentDAO.registerStudent(student))
                .thenReturn(false);

        boolean result = studentService.registerStudent(student);

        assertFalse(result);
    }

    @Test
    void shouldLoginWithCorrectBCryptPassword() throws Exception {

        String hashedPassword =
                PasswordUtil.hashPassword("secret123");

        Student storedStudent = new Student(
                1, "Test Student", "test@example.com", hashedPassword
        );

        when(studentDAO.findStudentByEmail("test@example.com"))
                .thenReturn(storedStudent);

        Student result = studentService.loginStudent(
                "test@example.com", "secret123"
        );

        assertNotNull(result);
        assertEquals(1, result.getStudentId());
        assertEquals("", result.getPassword());
    }

    @Test
    void shouldRejectIncorrectBCryptPassword() throws Exception {

        String hashedPassword =
                PasswordUtil.hashPassword("secret123");

        Student storedStudent = new Student(
                1, "Test Student", "test@example.com", hashedPassword
        );

        when(studentDAO.findStudentByEmail("test@example.com"))
                .thenReturn(storedStudent);

        Student result = studentService.loginStudent(
                "test@example.com", "wrongpassword"
        );

        assertNull(result);
        verify(studentDAO, never()).updatePassword(
                anyInt(), anyString()
        );
    }

    @Test
    void shouldRejectLoginWhenStudentDoesNotExist() throws Exception {

        when(studentDAO.findStudentByEmail("unknown@example.com"))
                .thenReturn(null);

        Student result = studentService.loginStudent(
                "unknown@example.com", "secret123"
        );

        assertNull(result);
    }

    @Test
    void shouldRejectLoginWithEmptyCredentials() throws Exception {

        Student result = studentService.loginStudent("", "secret123");

        assertNull(result);
        verifyNoInteractions(studentDAO);
    }

    @Test
    void shouldUpgradeLegacyPasswordToBCryptAfterSuccessfulLogin()
            throws Exception {

        Student storedStudent = new Student(
                5, "Legacy Student", "legacy@example.com", "oldpass123"
        );

        when(studentDAO.findStudentByEmail("legacy@example.com"))
                .thenReturn(storedStudent);

        when(studentDAO.updatePassword(
                eq(5), anyString()
        )).thenReturn(true);

        Student result = studentService.loginStudent(
                "legacy@example.com", "oldpass123"
        );

        assertNotNull(result);
        assertEquals("", result.getPassword());

        verify(studentDAO).updatePassword(
                eq(5),
                argThat(hash ->
                        PasswordUtil.verifyPassword("oldpass123", hash)
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenLegacyPasswordUpgradeFails()
            throws Exception {

        Student storedStudent = new Student(
                5, "Legacy Student", "legacy@example.com", "oldpass123"
        );

        when(studentDAO.findStudentByEmail("legacy@example.com"))
                .thenReturn(storedStudent);

        when(studentDAO.updatePassword(
                eq(5), anyString()
        )).thenReturn(false);

        assertThrows(
                SQLException.class,
                () -> studentService.loginStudent(
                        "legacy@example.com", "oldpass123"
                )
        );
    }
}
