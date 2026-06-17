package kny.noomnu.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class IconController {

    private final visionService visionService;

    public IconController(visionService visionService) {
        this.visionService = visionService;
    }

    @PostMapping("/icon")
    public String analyze(@RequestParam("image") MultipartFile image) {
        return visionService.analyzeIcon(image, null);
    }
}