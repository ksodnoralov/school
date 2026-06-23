package ru.hogwarts.school.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.service.AvatarService;

import java.io.IOException;

@RestController
@RequestMapping("/avatar")
public class AvatarController {
    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }


    @PostMapping(value = "/{studentId}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadAvatar(
            @PathVariable Long studentId,
            @RequestParam MultipartFile avatar) throws IOException {

        if (avatar.getSize() > 1024 * 300) {
            return "File is too big. Max size: 300KB";
        }

        avatarService.uploadAvatar(studentId, avatar);
        return "Avatar uploaded successfully";
    }


    @GetMapping("/{studentId}/preview")
    public ResponseEntity<byte[]> getAvatarFromDb(@PathVariable Long studentId) {
        var avatar = avatarService.getAvatarFromDb(studentId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(avatar.getMediaType()));
        headers.setContentLength(avatar.getData().length);

        return ResponseEntity.status(HttpStatus.OK)
                .headers(headers)
                .body(avatar.getData());
    }


    @GetMapping("/{studentId}/file")
    public void getAvatarFromFileSystem(
            @PathVariable Long studentId,
            HttpServletResponse response) throws IOException {

        avatarService.writeAvatarToResponse(studentId, response);
    }

    @GetMapping("/all")
    public Page<Avatar> getAllAvatars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return avatarService.getAllAvatars(page, size);
    }
}
