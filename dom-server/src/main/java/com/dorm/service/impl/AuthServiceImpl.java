package com.dorm.service.impl;

import com.dorm.constant.BusinessConstants;
import com.dorm.constant.RedisKeyConstants;
import com.dorm.entity.SysUser;
import com.dorm.entity.dto.ChangePasswordDTO;
import com.dorm.entity.dto.LoginDTO;
import com.dorm.entity.dto.ResetPasswordDTO;
import com.dorm.entity.vo.LoginVO;
import com.dorm.entity.vo.UserVO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.UserMapper;
import com.dorm.service.AuthService;
import com.dorm.util.RedisUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 隶､隸∵恪蜉｡螳樒鴫
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final RedisUtil redisUtil;

    public AuthServiceImpl(UserMapper userMapper, RedisUtil redisUtil) {
        this.userMapper = userMapper;
        this.redisUtil = redisUtil;
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        String username = dto.getUsername();

        // 蛻､譁ｭ雍ｦ謌ｷ譏ｯ蜷ｦ髞∝ｮ・
        String lockedKey = RedisKeyConstants.loginLockedKey(username);
        if (Boolean.TRUE.equals(redisUtil.hasKey(lockedKey))) {
            Long remain = redisUtil.getExpire(lockedKey);
            throw new BusinessException(ErrorCode.AUTH_LOCKED.getCode(),
                    "账户已锁定，" + (remain != null ? remain / 60 : 15) + "分钟后再试");
        }

        // 譟･隸｢逕ｨ謌ｷ
        SysUser user = userMapper.selectByUsername(username);
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPasswordHash())) {
            // 隶ｰ蠖募､ｱ雍･谺｡謨ｰ
            String attemptKey = RedisKeyConstants.loginAttemptKey(username);
            Long attempts = redisUtil.increment(attemptKey);
            redisUtil.expire(attemptKey, BusinessConstants.LOCK_DURATION_SECONDS);
            if (attempts != null && attempts >= BusinessConstants.MAX_LOGIN_ATTEMPTS) {
                redisUtil.set(lockedKey, "1", BusinessConstants.LOCK_DURATION_SECONDS);
                throw new BusinessException(ErrorCode.AUTH_LOCKED);
            }
            throw new BusinessException(ErrorCode.AUTH_WRONG_PASSWORD);
        }

        // 譽譟･雍ｦ謌ｷ迥ｶ諤・
        if ("DISABLED".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.AUTH_DISABLED);
        }

        // 逋ｻ蠖墓・蜉滂ｼ壽ｸ・勁螟ｱ雍･隶ｰ蠖包ｼ檎函謌慎oken
        redisUtil.delete(RedisKeyConstants.loginAttemptKey(username));
        redisUtil.delete(lockedKey);
        userMapper.updateLastLoginAt(user.getUserId());

        String token = UUID.randomUUID().toString().replace("-", "");
        redisUtil.set(RedisKeyConstants.sessionTokenKey(user.getUserId()), token,
                BusinessConstants.TOKEN_EXPIRE_SECONDS);

        // 譫・ｻｺ霑泌屓VO
        UserVO userVO = new UserVO();
        userVO.setUserId(user.getUserId());
        userVO.setUsername(user.getUsername());
        userVO.setDisplayName(user.getDisplayName());
        userVO.setRole(user.getRole());
        userVO.setExpiresIn((int) BusinessConstants.TOKEN_EXPIRE_SECONDS);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUser(userVO);
        return loginVO;
    }

    @Override
    public void logout(String userId) {
        redisUtil.delete(RedisKeyConstants.sessionTokenKey(userId));
    }

    @Override
    public UserVO getCurrentUser(String token) {
        // 邂蛹門ｮ樒鴫・壻ｻ師oken荳ｭ譌豕慕峩謗･闔ｷ蜿勃serId・悟ｮ樣刔鬘ｹ逶ｮ荳ｭ蠎碑ｧ｣譫辱WT
        // 豁､螟・罰諡ｦ謌ｪ蝎ｨ螻ょｮ梧・token鬪瑚ｯ∝錘莨蜈･userId
        return null;
    }

    /** 譬ｹ謐ｮuserId闔ｷ蜿門ｽ灘燕逕ｨ謌ｷ・育罰諡ｦ謌ｪ蝎ｨ莨蜈･蟾ｲ鬪瑚ｯ∫噪userId・・*/
    public UserVO getCurrentUserByUserId(String userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        UserVO vo = new UserVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setDisplayName(user.getDisplayName());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public void changePassword(String userId, ChangePasswordDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.AUTH_PASSWORD_NOT_MATCH);
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null || !BCrypt.checkpw(dto.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_OLD_PASSWORD_WRONG);
        }
        String newHash = BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt());
        userMapper.updatePassword(userId, newHash);
    }

    @Override
    public void resetPassword(ResetPasswordDTO dto) {
        SysUser user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        String newHash = BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt());
        userMapper.updatePassword(dto.getUserId(), newHash);
    }

    @Override
    public void updateProfile(String userId, String displayName) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        userMapper.updateDisplayName(userId, displayName);
    }
}
