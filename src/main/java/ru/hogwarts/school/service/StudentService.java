package ru.hogwarts.school.service;

import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;
import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    public StudentService(StudentRepository studentRepository, FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    public Student createStudent(Student student) {
        return studentRepository.save(student);
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public Student updateStudent(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public List<Student> getStudentsByAge(int age) {
        return studentRepository.findByAge(age);
    }

    public List<Student> getStudentsByAgeBetween(int min, int max) {
        return studentRepository.findByAgeBetween(min, max);
    }

    public Faculty getStudentFaculty(Long studentId) {
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student != null) {
            Hibernate.initialize(student.getFaculty());
            return student.getFaculty();
        }
        return null;
    }

    public void setStudentAvatar(Long studentId, Avatar avatar) {
        Student student = getStudent(studentId);
        if (student != null) {
            student.setAvatar(avatar);
            studentRepository.save(student);
        }
    }

    public long getTotalStudentsCount() {
        return studentRepository.getTotalStudentsCount();
    }

    public double getAverageStudentAge() {
        Double avg = studentRepository.getAverageStudentAge();
        return avg != null ? avg : 0.0;
    }

    public List<Student> getLastFiveStudents() {
        return studentRepository.getLastFiveStudents();
    }

}