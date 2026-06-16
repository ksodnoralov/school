package ru.hogwarts.school.service;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
@Transactional
public class AvatarService {

    private static final Logger logger = LoggerFactory.getLogger(AvatarService.class);

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
        logger.info("AvatarService initialized with avatars directory: {}", avatarsDir);
    }


    public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.info("Was invoked method for upload avatar for student id: {}", studentId);
        logger.debug("File size: {} bytes, type: {}", file.getSize(), file.getContentType());

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student with id {} not found for avatar upload", studentId);
                    return new RuntimeException("Student not found");
                });

        String extension = getExtension(file.getOriginalFilename());
        Path filePath = Path.of(avatarsDir, studentId + "." + extension);
        Files.createDirectories(filePath.getParent());
        Files.deleteIfExists(filePath);

        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath, CREATE_NEW)) {
            is.transferTo(os);
            logger.debug("File successfully saved to disk");
        } catch (IOException e) {
            logger.error("Failed to save avatar file for student id: {}", studentId, e);
            throw e;
        }


        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());

        avatarRepository.save(avatar);
        logger.info("Avatar successfully uploaded for student id: {}", studentId);
    }


    public Avatar getAvatarFromDb(Long studentId) {
        logger.info("Was invoked method for get avatar from DB by student id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                    logger.error("Avatar not found for student id: {}", studentId);
                    return new RuntimeException("Avatar not found for student: " + studentId);
                });
    }


    public void writeAvatarToResponse(Long studentId, HttpServletResponse response) throws IOException {
        logger.info("Was invoked method for write avatar to response for student id: {}", studentId);
        Avatar avatar = getAvatarFromDb(studentId);
        Path filePath = Path.of(avatar.getFilePath());
        logger.debug("Reading avatar from file: {}", filePath);

        try (InputStream is = Files.newInputStream(filePath);
             OutputStream os = response.getOutputStream()) {
            is.transferTo(os);
            logger.debug("Avatar successfully written to response");
        } catch (IOException e) {
            logger.error("Failed to write avatar to response for student id: {}", studentId, e);
            throw e;
        }
    }

    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            logger.warn("File has no extension: {}", fileName);
            return "dat";
        }
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        logger.debug("File extension: {}", extension);
        return extension;
    }

    public Page<Avatar> getAllAvatars(int page, int size) {
        logger.info("Was invoked method for get all avatars with page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Avatar> avatars = avatarRepository.findAll(pageable);
        logger.debug("Found {} avatars, total pages: {}", avatars.getNumberOfElements(), avatars.getTotalPages());
        return avatars;
    }

}
