package com.txdyx.user.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.txdyx.common.core.PageResult;
import com.txdyx.user.dto.*;
import com.txdyx.user.entity.User;
import com.txdyx.user.vo.AdminAvatarAuditVO;
import com.txdyx.user.vo.AdminUserVO;
import com.txdyx.user.vo.LoginVO;
import com.txdyx.user.vo.RoleOptionVO;
import com.txdyx.user.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户 服务接口
 *
 * @author Alu
 * @date 2026-10-11
 */
public interface UserService extends IService<User> {

    /**
     * 发送邮箱验证码
     */
    void sendEmailCode(EmailCodeDTO emailCodeDTO);

    /**
     * 注册用户
     *
     * @param registerDTO 注册DTO
     * @param request HTTP请求对象
     */
    void register(RegisterDTO registerDTO, HttpServletRequest request);

    /**
     * 登录用户
     *
     * @param loginDTO 登录DTO
     * @return 登录VO
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 重置密码
     *
     * @param resetPasswordDTO 重置密码DTO
     */
    void resetPassword(ResetPasswordDTO resetPasswordDTO) ;

    /**
     * 获取用户个人信息
     *
     * @return 用户信息VO
     */
    UserInfoVO getInfo() ;

    /**
     * 更新用户个人信息
     *
     * @param profileUpdateDTO 更新用户个人信息DTO
     */
    void updateProfile(ProfileUpdateDTO profileUpdateDTO) ;

    /**
     * 更新用户头像
     *
     * @param file 上传头像文件
     * @return 头像预签名访问URL
     */
    String updateAvatar(MultipartFile file) ;

    /**
     * 更新用户密码
     *
     * @param changePasswordDTO 更新密码DTO
     */
    void changePassword(ChangePasswordDTO changePasswordDTO) ;

    /**
     * 管理员分页查询用户
     *
     * @param adminUserPageDTO 管理员分页查询用户DTO
     * @return 用户分页结果， 用户VO列表
     */
    PageResult<AdminUserVO> adminPage(AdminUserPageDTO adminUserPageDTO) ;

    /**
     * 更新用户状态
     *
     * @param id 用户ID
     * @param userStatusUpdateDTO 更新用户状态DTO
     */
    void updateStatus(Long id, UserStatusUpdateDTO userStatusUpdateDTO);

    /**
     * 更新用户角色
     *
     * @param id 用户ID
     * @param id 角色ID列表
     * @param userRoleAssignDTO 更新用户角色DTO
     */
    void assignRole(Long id, UserRoleAssignDTO userRoleAssignDTO) ;

    /**
     * 获取角色选项
     *
     * @return 角色选项VO列表
     */
    List<RoleOptionVO> roleOptions() ;

    /**
     * 管理员分页查询头像（有头像用户 + 已封禁用户）
     *
     * @param dto 分页查询DTO
     * @return 头像审核VO分页
     */
    PageResult<AdminAvatarAuditVO> avatarAuditPage(AdminAvatarAuditPageDTO dto) ;

    /**
     * 封禁违规头像：留存原图记录，用户头像重置为默认并带违规标志
     *
     * @param dto 封禁DTO
     * @param adminId 操作管理员ID
     */
    void banAvatar(AvatarBanDTO dto, Long adminId) ;

    /**
     * 恢复被封禁的头像：还原留存的原头像并清除违规标志
     *
     * @param userId 用户ID
     * @param adminId 操作管理员ID
     */
    void restoreAvatar(Long userId, Long adminId) ;
}
