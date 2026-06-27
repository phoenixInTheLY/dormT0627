package com.dorm.service;

import com.dorm.entity.dto.ChangePasswordDTO;
import com.dorm.entity.dto.LoginDTO;
import com.dorm.entity.dto.ResetPasswordDTO;
import com.dorm.entity.vo.LoginVO;
import com.dorm.entity.vo.UserVO;

/**
 * 隶､隸∵恪蜉｡謗･蜿｣
 */
public interface AuthService {

    /** 逕ｨ謌ｷ逋ｻ蠖・*/
    LoginVO login(LoginDTO dto);

    /** 逕ｨ謌ｷ逋ｻ蜃ｺ */
    void logout(String userId);

    /** 闔ｷ蜿門ｽ灘燕逕ｨ謌ｷ菫｡諱ｯ */
    UserVO getCurrentUser(String token);

    /** 菫ｮ謾ｹ蟇・・*/
    void changePassword(String userId, ChangePasswordDTO dto);

    /** 邂｡逅・遭驥咲ｽｮ蟇・・*/
    void resetPassword(ResetPasswordDTO dto);

    /** プロフィール更新 */
    void updateProfile(String userId, String displayName);
}
