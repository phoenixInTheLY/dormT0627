package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.dto.ChangePasswordDTO;
import com.dorm.entity.dto.LoginDTO;
import com.dorm.entity.dto.ResetPasswordDTO;
import com.dorm.entity.vo.LoginVO;
import com.dorm.entity.vo.UserVO;
import com.dorm.service.AuthService;
import com.dorm.service.impl.AuthServiceImpl;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 隶､隸∵磁蜿｣謗ｧ蛻ｶ蝎ｨ 窶・/api/auth
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthServiceImpl authServiceImpl;

    public AuthController(AuthService authService, AuthServiceImpl authServiceImpl) {
        this.authService = authService;
        this.authServiceImpl = authServiceImpl;
    }

    /** 逕ｨ謌ｷ逋ｻ蠖・*/
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success(vo);
    }

    /** 逕ｨ謌ｷ逋ｻ蜃ｺ */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("X-User-Id") String userId) {
        authService.logout(userId);
        return Result.success("繝ｭ繧ｰ繧｢繧ｦ繝医＠縺ｾ縺励◆");
    }

    /** 闔ｷ蜿門ｽ灘燕逕ｨ謌ｷ菫｡諱ｯ */
    @GetMapping("/current-user")
    public Result<UserVO> getCurrentUser(@RequestHeader("X-User-Id") String userId) {
        UserVO vo = authServiceImpl.getCurrentUserByUserId(userId);
        return Result.success(vo);
    }

    /** 菫ｮ謾ｹ蟇・・*/
    @PutMapping("/change-password")
    public Result<Void> changePassword(@RequestHeader("X-User-Id") String userId,
                                        @Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(userId, dto);
        return Result.success("繝代せ繝ｯ繝ｼ繝峨ｒ螟画峩縺励∪縺励◆");
    }

    /** 邂｡逅・遭驥咲ｽｮ蟇・・*/
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(dto);
        return Result.success("reset success");
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestHeader("X-User-Id") String userId,
                                       @RequestBody java.util.Map<String, String> data) {
        authService.updateProfile(userId, data.get("displayName"));
        return Result.success("profile updated");
    }
}
