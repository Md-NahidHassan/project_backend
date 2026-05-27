package EcoNexusBackend.service;

import EcoNexusBackend.model.UserSetting;
import EcoNexusBackend.repository.UserSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserSettingService {

    @Autowired
    private UserSettingRepository repository;

    public UserSetting getSettings(String email) {
        return repository.findByEmail(email)
                .orElseGet(() -> {
                    UserSetting defaultSettings = new UserSetting();
                    defaultSettings.setEmail(email);
                    return repository.save(defaultSettings);
                });
    }


    public UserSetting updateSettings(UserSetting settings) {
        UserSetting existing = getSettings(settings.getEmail());

        // Map fields
        existing.setFullName(settings.getFullName());
        existing.setStudentId(settings.getStudentId());
        existing.setDepartment(settings.getDepartment());
        existing.setPhone(settings.getPhone());
        existing.setEmailNotifications(settings.isEmailNotifications());
        existing.setPushNotifications(settings.isPushNotifications());
        existing.setPublicProfile(settings.isPublicProfile());
        existing.setTheme(settings.getTheme());

        return repository.save(existing);
    }

}