package ru.hogwarts.school.service;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;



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
            Faculty faculty = facultyRepository.findById(id).orElse(null);
            if (faculty == null) {
                logger.warn("Faculty with id {} not found", id);
            } else {
                logger.debug("Faculty found: {} with color: {}", faculty.getName(), faculty.getColor());
            }
            return faculty;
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
            Faculty faculty = facultyRepository.findById(facultyId).orElse(null);
            if (faculty == null) {
                logger.warn("Faculty with id {} not found", facultyId);
                return List.of();
            }
            Hibernate.initialize(faculty.getStudents());
            List<Student> students = faculty.getStudents();
            logger.debug("Faculty {} has {} students", faculty.getName(), students.size());
            return students;
        }
}
