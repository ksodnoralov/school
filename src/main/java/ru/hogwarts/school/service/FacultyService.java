package ru.hogwarts.school.service;

import jakarta.persistence.EntityNotFoundException;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Comparator;



@Service
public class FacultyService {

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;

    public FacultyService(FacultyRepository facultyRepository,
                          StudentRepository studentRepository) {
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        logger.info("FacultyService initialized");
    }

    public Faculty createFaculty(Faculty faculty) {
        logger.info("Was invoked method for create faculty with name: {}", faculty.getName());
        try {
            Faculty saved = facultyRepository.save(faculty);
            logger.debug("Faculty successfully saved with id: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Failed to create faculty with name: {}", faculty.getName(), e);
            throw e;
        }
    }

    public Faculty getFaculty(Long id) {
            logger.info("Was invoked method for get faculty by id: {}", id);
        return facultyRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Faculty with id {} not found", id);
                    return new EntityNotFoundException("Faculty not found with id: " + id);
                });
        }

    public Faculty updateFaculty (Faculty faculty) {
            logger.info("Was invoked method for update faculty with id: {}", faculty.getId());
            if (faculty.getId() == 0) {
                logger.warn("Attempt to update faculty without ID");
            }
            try {
                Faculty updated = facultyRepository.save(faculty);
                logger.debug("Faculty successfully updated with id: {}", updated.getId());
                return updated;
            } catch (Exception e) {
                logger.error("Failed to update faculty with id: {}", faculty.getId(), e);
                throw e;
            }
        }

    public void deleteFaculty(Long id) {
            logger.info("Was invoked method for delete faculty with id: {}", id);
            if (!facultyRepository.existsById(id)) {
                logger.warn("Attempt to delete non-existent faculty with id: {}", id);
            }
            try {
                facultyRepository.deleteById(id);
                logger.debug("Faculty with id {} successfully deleted", id);
            } catch (Exception e) {
                logger.error("Failed to delete faculty with id: {}", id, e);
                throw e;
            }
        }

    public List<Faculty> getFacultiesByColor(String color) {
            logger.info("Was invoked method for get faculties by color: {}", color);
            List<Faculty> faculties = facultyRepository.findByColor(color);
            logger.debug("Found {} faculties with color {}", faculties.size(), color);
            return faculties;
        }

    public List<Faculty> getFacultiesByNameOrColor(String name, String color) {
            logger.info("Was invoked method for get faculties by name: {} or color: {}", name, color);
            List<Faculty> faculties = facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(name, color);
            logger.debug("Found {} faculties matching criteria", faculties.size());
            return faculties;
        }

    public List<Student> getFacultyStudents(Long facultyId) {
        logger.info("Was invoked method for get students by faculty id: {}", facultyId);
        Faculty faculty = getFaculty(facultyId);
        Hibernate.initialize(faculty.getStudents());
        List<Student> students = faculty.getStudents();
        logger.debug("Faculty {} has {} students", faculty.getName(), students.size());
        return students;
        }

    public String getLongestFacultyName() {
        logger.info("Was invoked method for get longest faculty name");

        String longestName = facultyRepository.findAll().stream()
                .map(Faculty::getName)                           // Получаем названия
                .filter(name -> name != null && !name.isEmpty())
                .max(Comparator.comparingInt(String::length))    // Находим максимальное по длине
                .orElse("No faculties found");                   // Если факультетов нет

        logger.debug("Longest faculty name: {}", longestName);
        return longestName;
    }

}
