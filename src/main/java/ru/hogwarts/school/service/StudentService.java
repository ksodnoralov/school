package ru.hogwarts.school.service;

import jakarta.persistence.EntityNotFoundException;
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
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    public StudentService(StudentRepository studentRepository, FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        logger.info("StudentService initialized with repositories");
    }

    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student with name: {}", student.getName());
        try {
            Student saved = studentRepository.save(student);
            logger.debug("Student successfully saved with id: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Failed to create student with name: {}", student.getName(), e);
            throw e;
        }
    }

    public Student getStudent(Long id) {
        logger.info("Was invoked method for get student by id: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Student with id {} not found", id);
                    return new EntityNotFoundException("Student not found with id: " + id);
                });
    }

    public Student updateStudent(Student student) {
        logger.info("Was invoked method for update student with id: {}", student.getId());
        if (student.getId() == 0) {
            logger.warn("Attempt to update student without ID");
        }
        try {
            Student updated = studentRepository.save(student);
            logger.debug("Student successfully updated with id: {}", updated.getId());
            return updated;
        } catch (Exception e) {
            logger.error("Failed to update student with id: {}", student.getId(), e);
            throw e;
        }
    }

    public void deleteStudent(Long id) {
        logger.info("Was invoked method for delete student with id: {}", id);
        if (!studentRepository.existsById(id)) {
            logger.warn("Attempt to delete non-existent student with id: {}", id);
        }
        try {
            studentRepository.deleteById(id);
            logger.debug("Student with id {} successfully deleted", id);
        } catch (Exception e) {
            logger.error("Failed to delete student with id: {}", id, e);
            throw e;
        }
    }

    public List<Student> getStudentsByAge(int age) {
        logger.info("Was invoked method for get students by age: {}", age);
        List<Student> students = studentRepository.findByAge(age);
        logger.debug("Found {} students with age {}", students.size(), age);
        return students;
    }

    public List<Student> getStudentsByAgeBetween(int min, int max) {
        logger.info("Was invoked method for get students by age between {} and {}", min, max);
        List<Student> students = studentRepository.findByAgeBetween(min, max);
        logger.debug("Found {} students in age range [{}, {}]", students.size(), min, max);
        return students;
    }

    public Faculty getStudentFaculty(Long studentId) {
        logger.info("Was invoked method for get faculty by student id: {}", studentId);
        Student student = getStudent(studentId);
        Faculty faculty = student.getFaculty();
        if (faculty == null) {
            logger.warn("Student with id {} has no faculty", studentId);
        } else {
            logger.debug("Student {} has faculty: {}", studentId, faculty.getName());
        }
        return faculty;
    }

    public void setStudentAvatar(Long studentId, Avatar avatar) {
        logger.info("Was invoked method for set avatar to student with id: {}", studentId);
        Student student = getStudent(studentId);
        student.setAvatar(avatar);
        studentRepository.save(student);
        logger.debug("Avatar set for student id: {}", studentId);
    }

    public long getTotalStudentsCount() {
        logger.info("Was invoked method for get total students count");
        long count = studentRepository.getTotalStudentsCount();
        logger.debug("Total students count: {}", count);
        return count;
    }

    public double getAverageStudentAge() {
        logger.info("Was invoked method for get average student age");
        Double avg = studentRepository.getAverageStudentAge();
        double result = avg != null ? avg : 0.0;
        logger.debug("Average student age: {}", result);
        return result;
    }

    public List<Student> getLastFiveStudents() {
        logger.info("Was invoked method for get last five students");
        List<Student> students = studentRepository.getLastFiveStudents();
        logger.debug("Last five students count: {}", students.size());
        return students;
    }

    public List<String> getStudentNamesStartingWithA() {
        logger.info("Was invoked method for get student names starting with 'A'");

        List<String> names = studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && !name.isEmpty())
                .map(String::toUpperCase)
                .filter(name -> name.startsWith("A"))
                .sorted()
                .collect(Collectors.toList());

        logger.debug("Found {} names starting with 'A'", names.size());
        return names;
    }

    public double getAverageStudentAgeStream() {
        logger.info("Was invoked method for get average student age using Stream API");

        double avg = studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);

        logger.debug("Average student age: {}", avg);
        return avg;
    }

    public void printStudentsParallel() {
        logger.info("Was invoked method for print students parallel (without synchronization)");

        List<Student> students = studentRepository.findAll();


        if (students.size() < 6) {
            logger.warn("Not enough students for parallel print. Need at least 6, found: {}", students.size());
            System.out.println("Not enough students. Need at least 6.");
            return;
        }


        List<String> names = students.stream()
                .map(Student::getName)
                .limit(6)
                .toList();

        System.out.println("=== Parallel Print (without synchronization) ===");

        System.out.println("Main thread: " + names.get(0));
        System.out.println("Main thread: " + names.get(1));


        Thread thread1 = new Thread(() -> {
            System.out.println("Thread-1: " + names.get(2));
            System.out.println("Thread-1: " + names.get(3));
        });


        Thread thread2 = new Thread(() -> {
            System.out.println("Thread-2: " + names.get(4));
            System.out.println("Thread-2: " + names.get(5));
        });


        thread1.start();
        thread2.start();


        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            logger.error("Thread interrupted", e);
            Thread.currentThread().interrupt();
        }

        System.out.println("=== Parallel Print Completed ===");
    }

    public void printStudentsSynchronized() {
        logger.info("Was invoked method for print students synchronized");

        List<Student> students = studentRepository.findAll();

        if (students.size() < 6) {
            logger.warn("Not enough students for synchronized print. Need at least 6, found: {}", students.size());
            System.out.println("Not enough students. Need at least 6.");
            return;
        }

        List<String> names = students.stream()
                .map(Student::getName)
                .limit(6)
                .toList();

        System.out.println("=== Synchronized Print ===");

        printNameSynchronized("Main thread: " + names.get(0));
        printNameSynchronized("Main thread: " + names.get(1));


        Thread thread1 = new Thread(() -> {
            printNameSynchronized("Thread-1: " + names.get(2));
            printNameSynchronized("Thread-1: " + names.get(3));
        });


        Thread thread2 = new Thread(() -> {
            printNameSynchronized("Thread-2: " + names.get(4));
            printNameSynchronized("Thread-2: " + names.get(5));
        });


        thread1.start();
        thread2.start();


        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            logger.error("Thread interrupted", e);
            Thread.currentThread().interrupt();
        }

        System.out.println("=== Synchronized Print Completed ===");
    }

    private synchronized void printNameSynchronized(String message) {
        System.out.println(message);
    }

}