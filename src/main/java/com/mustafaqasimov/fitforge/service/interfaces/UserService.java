package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.UpdateUserProfileRequest;
import com.mustafaqasimov.fitforge.dto.response.UserDataExportResponse;
import com.mustafaqasimov.fitforge.dto.response.UserProfileResponse;

public interface UserService {
    UserProfileResponse getCurrentUser(Long userId);

    UserProfileResponse updateCurrentUser(Long userId, UpdateUserProfileRequest request);

    UserDataExportResponse exportUserData(Long userId);

    void deleteCurrentUser(Long userId);
}
