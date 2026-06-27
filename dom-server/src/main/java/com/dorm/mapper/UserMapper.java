package com.dorm.mapper;

import com.dorm.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 邉ｻ扈溽畑謌ｷ Mapper
 */
public interface UserMapper {

    /** 譬ｹ謐ｮ逕ｨ謌ｷ蜷肴衍隸｢逕ｨ謌ｷ */
    SysUser selectByUsername(@Param("username") String username);

    /** 譬ｹ謐ｮ逕ｨ謌ｷID譟･隸｢ */
    SysUser selectById(@Param("userId") String userId);

    /** 譖ｴ譁ｰ譛蜷守匳蠖墓慮髣ｴ */
    int updateLastLoginAt(@Param("userId") String userId);

    /** 譖ｴ譁ｰ蟇・・*/
    int updatePassword(@Param("userId") String userId, @Param("passwordHash") String passwordHash);

    /** 譖ｴ譁ｰ陝ｶ逧�蜷・*/
    int updateDisplayName(@Param("userId") String userId, @Param("displayName") String displayName);
}
