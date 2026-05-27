package EcoNexusBackend.controller;

import EcoNexusBackend.model.UserSetting;
import EcoNexusBackend.service.UserSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "http://localhost:3000")
public class UserSettingController {

    @Autowired
    private UserSettingService service;

    @GetMapping("/{email}")
    public UserSetting getSettings(@PathVariable String email) {
        return service.getSettings(email);
    }

    @PostMapping
    public UserSetting updateSettings(@RequestBody UserSetting settings) {
        return service.updateSettings(settings);
    }

}