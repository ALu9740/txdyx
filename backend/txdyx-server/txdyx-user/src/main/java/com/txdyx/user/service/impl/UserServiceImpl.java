package com.txdyx.user.service.impl;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import com.txdyx.common.util.MinioUtils;
import com.txdyx.common.util.RedisUtils;
import com.txdyx.common.service.DynamicMailSender;
import com.txdyx.dict.service.DormService;
import com.txdyx.dict.vo.DormChainVO;
import com.txdyx.user.controller.AgreementController;
import com.txdyx.user.convert.UserConvert;
import com.txdyx.user.dto.*;
import com.txdyx.user.entity.User;
import com.txdyx.user.entity.UserAvatarAudit;
import com.txdyx.user.enums.EmailSceneEnum;
import com.txdyx.user.enums.UserErrorCode;
import com.txdyx.user.enums.UserGenderEnum;
import com.txdyx.user.enums.UserStatusEnum;
import com.txdyx.user.mapper.UserAvatarAuditMapper;
import com.txdyx.user.mapper.UserMapper;
import com.txdyx.user.mapper.UserSupportMapper;
import com.txdyx.user.service.AgreementService;
import com.txdyx.user.service.CaptchaService;
import com.txdyx.user.service.UserService;
import com.txdyx.user.vo.AdminAvatarAuditVO;
import com.txdyx.user.vo.AdminUserVO;
import com.txdyx.user.vo.LoginVO;
import com.txdyx.user.vo.RoleOptionVO;
import com.txdyx.user.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 用户 服务实现
 *
 * @author Alu
 * @date 2026-10-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String EMAIL_CODE_PREFIX = "txdyx:email:code:";
    private static final String EMAIL_RATE_PREFIX = "txdyx:email:rate:";
    private static final String EMAIL_ATTEMPTS_PREFIX = "txdyx:email:attempts:";
    private static final String LOGIN_FAIL_PREFIX = "txdyx:login:fail:";

    private static final Duration EMAIL_CODE_TIMEOUT = Duration.ofMinutes(5);
    private static final int EMAIL_CODE_MAX_ATTEMPTS = 5 ;
    private static final int LOGIN_MAX_FAILURES = 5 ;

    private final UserSupportMapper userSupportMapper;
    private final UserAvatarAuditMapper userAvatarAuditMapper;
    private final DormService dormService;
    private final RedisUtils redisUtils;
    private final CacheService cacheService;
    private final CaptchaService captchaService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final DynamicMailSender dynamicMailSender;
    private final MinioUtils minioUtils;
    private final AgreementService agreementService;

    @Override
    public void sendEmailCode (EmailCodeDTO emailCodeDTO) {
        // 60秒频控防刷
        Boolean first = redisUtils.setIfAbsent(EMAIL_RATE_PREFIX + emailCodeDTO.getEmail(), 1 , Duration.ofSeconds(60));
        if (!Boolean.TRUE.equals(first)) {
            throw new BusinessException (UserErrorCode.EMAIL_CODE_TOO_FREQUENT);
        }
        // 邮箱存在性预检：注册场景已注册 / 重置场景未注册 → 静默返回成功但不发码（防邮箱枚举探测）
        boolean exists = lambdaQuery().eq(User::getEmail, emailCodeDTO.getEmail()).count() > 0;
        boolean isRegister = EmailSceneEnum.REGISTER.getScene().equals(emailCodeDTO.getScene());
        if (isRegister == exists) {
            return;
        }
        // 生成并暂存验证码
        String code = RandomUtil.randomNumbers( 6 );
        String scene = emailCodeDTO.getScene();
        redisUtils.set(emailCodeKey(scene, emailCodeDTO.getEmail()), code, EMAIL_CODE_TIMEOUT);
        redisUtils.delete(EMAIL_ATTEMPTS_PREFIX + scene + ":" + emailCodeDTO.getEmail());
        // 发送验证码（邮件配置 DB 化：sys_config 优先，回退 application.yml）
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(dynamicMailSender.getFrom());
        message.setTo(emailCodeDTO.getEmail());
        String action = isRegister? "注册" : "重置密码";
        message.setSubject( "【同学带一下】" + action + "验证码" );
        message.setText( "您的验证码是：" + code + "，5分钟内有效。若非本人操作请忽略本邮件。" );
        try {
            dynamicMailSender.getSender().send(message);
        } catch (Exception e) {
            redisUtils.delete(EMAIL_RATE_PREFIX + emailCodeDTO.getEmail()); // 发送失败归还频控
            log.error( "[邮件] 验证码发送失败: {}" , emailCodeDTO.getEmail(), e);
            throw new BusinessException(UserErrorCode.EMAIL_CODE_SEND_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO, HttpServletRequest request) {
        // 两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException(UserErrorCode.PASSWORD_NOT_MATCH);
        }
        // 校验邮箱验证码:只校验不删除（打错字不烧码），错满5次作废防穷举
        checkEmailCode(EmailSceneEnum.REGISTER.getScene(), registerDTO.getEmail(), registerDTO.getCode());

        // 学号/邮箱重复预检
        if (lambdaQuery().eq(User::getStudentNo, registerDTO.getStudentNo()).count() > 0 ) {
            throw new BusinessException (UserErrorCode.STUDENT_NO_EXISTS);
        } if (lambdaQuery().eq(User::getEmail, registerDTO.getEmail()).count() > 0 ) {
            throw new BusinessException (UserErrorCode.EMAIL_EXISTS);
        }
        // 校验人机验证
        captchaService.consumeVerified(registerDTO.getCaptchaId());
        // 注册用户
        User user = new User();
        user.setStudentNo(registerDTO.getStudentNo());
        user.setPassword(bCryptPasswordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        //默认性别
        user.setGender(UserGenderEnum.UNKNOWN.getCode());
        //默认昵称
        user.setNickname(generateDefaultNickName());
        user.setOrderCount(0);
        user.setStatus(UserStatusEnum.NORMAL.getCode());
        try {
            save(user);
        } catch (DuplicateKeyException e) {
            if (lambdaQuery().eq(User::getStudentNo, registerDTO.getStudentNo()).count() > 0 ) {
                throw new BusinessException (UserErrorCode.STUDENT_NO_EXISTS);
            }
            throw new BusinessException (UserErrorCode.EMAIL_EXISTS);
        }
        // 初始化钱包
        userSupportMapper.insertWallet(user.getId());
        // 注册即签署：用户协议 + 隐私政策 当前发布版（未发布自动跳过），记录 IP
        agreementService.signAtRegister(user.getId(), AgreementController.clientIp(request));
        // 删除验证码缓存
        redisUtils.delete(emailCodeKey(EmailSceneEnum.REGISTER.getScene(), registerDTO.getEmail()));
        redisUtils.delete(EMAIL_ATTEMPTS_PREFIX + EmailSceneEnum.REGISTER.getScene() + ":" + registerDTO.getEmail());
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 校验人机验证
        captchaService.consumeVerified(loginDTO.getCaptchaId());
        // 失败锁定：连续5次登录失败后，锁定10分钟
        String failKey = LOGIN_FAIL_PREFIX + loginDTO.getStudentNo();
        Integer fails = redisUtils.get(failKey);
        if (fails != null && fails >= LOGIN_MAX_FAILURES) {
            throw new BusinessException (UserErrorCode.LOGIN_TOO_MANY_FAILURES);
        }
        User user = lambdaQuery().eq(User::getStudentNo, loginDTO.getStudentNo()).one();
        if (user == null || !bCryptPasswordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            redisUtils.set(failKey, (fails == null ? 0 : fails) + 1 , Duration.ofMinutes( 10 ));
            throw new BusinessException (UserErrorCode.LOGIN_FAILED);
        }
        // 校验账号状态
        if (!UserStatusEnum.NORMAL.getCode().equals(user.getStatus())) {
            throw new BusinessException (UserErrorCode.ACCOUNT_DISABLED);
        }
        // 删除失败记录
        redisUtils.delete(failKey);
        StpUtil.login(user.getId());
        // 更新用户最后登录时间
        lambdaUpdate().set(User::getLastLoginTime, LocalDateTime.now())
                .eq(User::getId, user.getId())
                .update();
        // 登录成功，返回登录VO
        LoginVO loginVO = new LoginVO();
        loginVO.setTokenName(SaManager.getConfig().getTokenName());
        loginVO.setTokenValue(StpUtil.getTokenValue());
        loginVO.setNickname(user.getNickname());
        // 回填角色信息
        if (user.getRoleId() != null) {
            loginVO.setRoleCode(userSupportMapper.selectRoleCodeByRoleId(user.getRoleId()));
            loginVO.setRoleName(userSupportMapper.selectRoleName(user.getRoleId()));
        }
        return loginVO;
    }

    @Override
    public void resetPassword(ResetPasswordDTO resetPasswordDTO) {
        // 校验新密码和确认密码是否一致
        if (!resetPasswordDTO.getNewPassword().equals(resetPasswordDTO.getConfirmPassword())) {
            throw new BusinessException (UserErrorCode.PASSWORD_NOT_MATCH);
        }
        // 校验验证码
        checkEmailCode(EmailSceneEnum.RESET.getScene(), resetPasswordDTO.getEmail(), resetPasswordDTO.getCode());
        // 校验人机验证
        captchaService.consumeVerified(resetPasswordDTO.getCaptchaId());
        User user = lambdaQuery().eq(User::getEmail, resetPasswordDTO.getEmail()).one();
        if (user == null ) {
            throw new BusinessException (UserErrorCode.USER_NOT_FOUND);
        }
        // 更新用户密码
        lambdaUpdate().set(User::getPassword, bCryptPasswordEncoder.encode(resetPasswordDTO.getNewPassword()))
                .eq(User::getId, user.getId()).update();
        // 删除验证码缓存
        redisUtils.delete(emailCodeKey(EmailSceneEnum.RESET.getScene(), resetPasswordDTO.getEmail()));
        redisUtils.delete(EMAIL_ATTEMPTS_PREFIX + EmailSceneEnum.RESET.getScene() + ":" + resetPasswordDTO.getEmail());
        // 踢掉该用户所有会话，强制新密码重新登录
        StpUtil.logout(user.getId());
    }

    @Override
    public UserInfoVO getInfo() {
        User user = getById(StpUtil.getLoginIdAsLong());
        UserInfoVO userInfoVO = UserConvert.INSTANCE.toInfoVO(user);
        // 头像预签名访问URL
        if (StrUtil.isNotBlank(user.getAvatar())) {
            userInfoVO.setAvatarUrl(minioUtils.getPreviewUrl(user.getAvatar()));
        }
        // 头像违规标志（C端提示重新上传）
        userInfoVO.setAvatarStatus(user.getAvatarStatus() == null ? 0 : user.getAvatarStatus());
        userInfoVO.setAvatarBanReason(user.getAvatarBanReason());
        // 宿舍完整路径 + 层级链
        if (user.getDormRoomId() != null) {
            userInfoVO.setDormPath(dormService.getRoomPath(user.getDormRoomId()));
            List<DormChainVO> chain = dormService.getRoomChain(user.getDormRoomId());
            if (chain != null && chain.size() == 4) {
                userInfoVO.setDormChain(chain);
            }
        }
        return userInfoVO;
    }

    @Override
    public void updateProfile(ProfileUpdateDTO profileUpdateDTO) {
        // 当前登录的用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        if (profileUpdateDTO.getDormRoomId() != null) {
            String roomPath = dormService.getRoomPath(profileUpdateDTO.getDormRoomId());
            if (roomPath == null) {
                throw new BusinessException(UserErrorCode.DORM_ROOM_NOT_FOUND);
            }
        }
        lambdaUpdate()
                .set(User::getNickname, profileUpdateDTO.getNickname())
                .set(User::getGender, profileUpdateDTO.getGender())
                .set(User::getDormRoomId, profileUpdateDTO.getDormRoomId())
                .eq(User::getId, userId)
                .update();
    }

    @Override
    public String updateAvatar(MultipartFile file) {
        String contentType = file.getContentType();
        // 校验文件类型
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            throw new BusinessException ( "仅支持 jpg/png 图片" );
        }
        // 校验文件大小
        if (file.getSize() > 2 * 1024 * 1024 ) {
            throw new BusinessException ( "头像大小不能超过2MB" );
        }
        // 上传文件到MinIO
        String objectName = minioUtils.upload(file, "avatar" );
        lambdaUpdate().set(User::getAvatar, objectName)
                // 重新上传头像即视为整改，清除违规标志与原因
                .set(User::getAvatarStatus, 0)
                .set(User::getAvatarBanReason, null)
                .eq(User::getId, StpUtil.getLoginIdAsLong())
                .update();
        return minioUtils.getPreviewUrl(objectName);
    }

    @Override
    public void changePassword(ChangePasswordDTO changePasswordDTO) {
        // 校验新密码和确认密码是否一致
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
            throw new BusinessException (UserErrorCode.PASSWORD_NOT_MATCH);
        }
        // 校验原密码是否正确
        User user = getById(StpUtil.getLoginIdAsLong());
        if (!bCryptPasswordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException (UserErrorCode.OLD_PASSWORD_ERROR);
        }
        // 更新用户密码
        lambdaUpdate().set(User::getPassword, bCryptPasswordEncoder.encode(changePasswordDTO.getNewPassword()))
                .eq(User::getId, user.getId()).update();
        // 改密后强制重新登录
        StpUtil.logout();
    }

    @Override
    public PageResult<AdminUserVO> adminPage(AdminUserPageDTO adminUserPageDTO) {
        // 分页查询
        Page<User> page = new Page <>(adminUserPageDTO.getPageNum(), adminUserPageDTO.getPageSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper <User>()
                .eq(adminUserPageDTO.getStatus() != null , User::getStatus, adminUserPageDTO.getStatus())
                .and(StrUtil.isNotBlank(adminUserPageDTO.getKeyword()), w -> w
                        .like(User::getStudentNo, adminUserPageDTO.getKeyword())
                        .or().like(User::getNickname, adminUserPageDTO.getKeyword())
                        .or().like(User::getEmail, adminUserPageDTO.getKeyword()))
                .orderByDesc(User::getCreatedAt); this .page(page, wrapper);
        // 回填角色名：按页内distinct roleId查询，sys_role总量极小
        Map<Long, String> roleNameCache = new HashMap<>();
        Map<Long, String> roleCodeCache = new HashMap<>();
        page.getRecords().forEach(u -> { if (u.getRoleId() != null ) {
            roleNameCache.putIfAbsent(u.getRoleId(), userSupportMapper.selectRoleName(u.getRoleId()));
            roleCodeCache.putIfAbsent(u.getRoleId(), userSupportMapper.selectRoleCodeByRoleId(u.getRoleId()));
        }});
        // 转换为VO
        List<AdminUserVO> voList = UserConvert.INSTANCE.toAdminVOList(page.getRecords());
        // 回填角色名/角色编码
        voList.forEach(vo -> {
            vo.setRoleName(roleNameCache.get(vo.getRoleId()));
            vo.setRoleCode(roleCodeCache.get(vo.getRoleId()));
        });
        // 返回分页结果
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), voList);
    }

    @Override
    public void updateStatus(Long id, UserStatusUpdateDTO userStatusUpdateDTO) {
        // 校验是否是当前登录账号
        if (id.equals(StpUtil.getLoginIdAsLong())) {
            throw new BusinessException("不能禁用当前登录账号");
        }
        // 校验用户是否存在
        if (getById(id) == null) {
            throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
        }
        // 更新用户状态
        User user = new User();
        user.setId(id);
        user.setStatus(userStatusUpdateDTO.getStatus());
        updateById(user);
        if (UserStatusEnum.DISABLE.getCode().equals(userStatusUpdateDTO.getStatus())) {
            // 禁用后立即踢下线
            StpUtil.logout(id);
        }
    }

    @Override
    public void assignRole(Long id, UserRoleAssignDTO userRoleAssignDTO) {
        // 校验用户是否存在
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
        }
        // 超级管理员角色锁定：禁止给超级管理员分配/修改角色
        if (user.getRoleId() != null && "super_admin".equals(userSupportMapper.selectRoleCodeByRoleId(user.getRoleId()))) {
            throw new BusinessException(UserErrorCode.SUPER_ADMIN_ROLE_LOCKED);
        }
        // 不准给当前登录账号分配角色
        if (id.equals(StpUtil.getLoginIdAsLong())) {
            throw new BusinessException (UserErrorCode.CANNOT_ASSIGN_SELF);
        }
        // 校验角色是否存在
        if (userRoleAssignDTO.getRoleId() == null ) {
            // updateById会忽略null，必须lambdaUpdate显式置空
            lambdaUpdate().set(User::getRoleId, null ).eq(User::getId, id).update();
            // 用户角色变更，鉴权缓存整体失效
            cacheService.bumpVersion(CacheConstants.AUTH_VER);
            return ;
        }
        // 校验角色是否存在
        if (userSupportMapper.countEnabledRole(userRoleAssignDTO.getRoleId()) == 0 ) {
            throw new BusinessException(UserErrorCode.ROLE_NOT_FOUND);
        }
        // 更新用户角色
        lambdaUpdate().set(User::getRoleId, userRoleAssignDTO.getRoleId())
                .eq(User::getId, id)
                .update();
        // 用户角色变更，鉴权缓存整体失效
        cacheService.bumpVersion(CacheConstants.AUTH_VER);
    }

    @Override
    public List<RoleOptionVO> roleOptions() {
        // 查询所有启用角色
        return userSupportMapper.selectEnabledRoles();
    }

    @Override
    public PageResult<AdminAvatarAuditVO> avatarAuditPage(AdminAvatarAuditPageDTO dto) {
        // 分页查询：有头像的用户（待审核）+ 已封禁的用户（违规留存行）
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(dto.getAvatarStatus() != null, User::getAvatarStatus, dto.getAvatarStatus())
                .and(StrUtil.isNotBlank(dto.getKeyword()), w -> w
                        .like(User::getStudentNo, dto.getKeyword())
                        .or().like(User::getNickname, dto.getKeyword()))
                .and(w -> w.isNotNull(User::getAvatar).ne(User::getAvatar, "")
                        .or().eq(User::getAvatarStatus, 1))
                .orderByDesc(User::getUpdatedAt);
        this.page(page, wrapper);
        // 已封禁行批量取最近一条“封禁中”记录，回填留存原图/原因/封禁时间
        List<Long> bannedIds = page.getRecords().stream()
                .filter(u -> Integer.valueOf(1).equals(u.getAvatarStatus()))
                .map(User::getId).toList();
        Map<Long, UserAvatarAudit> bannedAuditMap = new HashMap<>();
        if (!bannedIds.isEmpty()) {
            userAvatarAuditMapper.selectList(new LambdaQueryWrapper<UserAvatarAudit>()
                            .in(UserAvatarAudit::getUserId, bannedIds)
                            .eq(UserAvatarAudit::getStatus, 1)
                            .orderByDesc(UserAvatarAudit::getBannedAt))
                    .forEach(audit -> bannedAuditMap.putIfAbsent(audit.getUserId(), audit));
        }
        List<AdminAvatarAuditVO> voList = page.getRecords().stream().map(u -> {
            AdminAvatarAuditVO vo = new AdminAvatarAuditVO();
            vo.setUserId(u.getId());
            vo.setStudentNo(u.getStudentNo());
            vo.setNickname(u.getNickname());
            vo.setAvatarStatus(u.getAvatarStatus() == null ? 0 : u.getAvatarStatus());
            UserAvatarAudit audit = bannedAuditMap.get(u.getId());
            if (audit != null) {
                // 封禁行展示留存原图，便于核对与恢复
                if (StrUtil.isNotBlank(audit.getAvatar())) {
                    vo.setAvatarUrl(minioUtils.getPreviewUrl(audit.getAvatar()));
                }
                vo.setReason(audit.getReason());
                vo.setBannedAt(audit.getBannedAt());
            } else if (StrUtil.isNotBlank(u.getAvatar())) {
                vo.setAvatarUrl(minioUtils.getPreviewUrl(u.getAvatar()));
            }
            return vo;
        }).toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void banAvatar(AvatarBanDTO dto, Long adminId) {
        User user = getById(dto.getUserId());
        if (user == null) {
            throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
        }
        if (Integer.valueOf(1).equals(user.getAvatarStatus())) {
            throw new BusinessException(UserErrorCode.AVATAR_ALREADY_BANNED);
        }
        if (StrUtil.isBlank(user.getAvatar())) {
            throw new BusinessException(UserErrorCode.AVATAR_NOT_UPLOADED);
        }
        // 留存违规原图审核记录（恢复时还原）
        UserAvatarAudit audit = new UserAvatarAudit();
        audit.setUserId(user.getId());
        audit.setAvatar(user.getAvatar());
        audit.setReason(dto.getReason());
        audit.setStatus(1);
        audit.setBannedBy(adminId);
        audit.setBannedAt(LocalDateTime.now());
        userAvatarAuditMapper.insert(audit);
        // 用户头像重置为默认（置空即走默认头像），带违规标志与原因反馈给用户
        lambdaUpdate().set(User::getAvatar, "")
                .set(User::getAvatarStatus, 1)
                .set(User::getAvatarBanReason, dto.getReason())
                .eq(User::getId, user.getId())
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreAvatar(Long userId, Long adminId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
        }
        if (!Integer.valueOf(1).equals(user.getAvatarStatus())) {
            throw new BusinessException(UserErrorCode.AVATAR_NOT_BANNED);
        }
        // 取最近一条“封禁中”记录，还原留存原图并关闭记录
        UserAvatarAudit audit = userAvatarAuditMapper.selectOne(new LambdaQueryWrapper<UserAvatarAudit>()
                .eq(UserAvatarAudit::getUserId, userId)
                .eq(UserAvatarAudit::getStatus, 1)
                .orderByDesc(UserAvatarAudit::getBannedAt)
                .last("LIMIT 1"));
        String originalAvatar = audit != null && StrUtil.isNotBlank(audit.getAvatar()) ? audit.getAvatar() : "";
        lambdaUpdate().set(User::getAvatar, originalAvatar)
                .set(User::getAvatarStatus, 0)
                .set(User::getAvatarBanReason, null)
                .eq(User::getId, userId)
                .update();
        if (audit != null) {
            audit.setStatus(0);
            audit.setRestoredBy(adminId);
            audit.setRestoredAt(LocalDateTime.now());
            userAvatarAuditMapper.updateById(audit);
        }
    }

    /**
     * 邮箱验证码校验（不删除，提交成功才作废）：错满5次作废，防穷举
     */
    private void checkEmailCode (String scene, String email, String code) {
        String cached = redisUtils.get(emailCodeKey(scene, email));
        if (cached != null && cached.equals(code)) {
            return ;
        }
        String attemptsKey = EMAIL_ATTEMPTS_PREFIX + scene + ":" + email;
        Integer attempts = redisUtils.get(attemptsKey);
        int next = (attempts == null ? 0 : attempts) + 1 ;
        redisUtils.set(attemptsKey, next, EMAIL_CODE_TIMEOUT);
        if (next >= EMAIL_CODE_MAX_ATTEMPTS) {
            redisUtils.delete(emailCodeKey(scene, email));
            throw new BusinessException (UserErrorCode.EMAIL_CODE_INVALID.getCode(), "验证码错误次数过多，请重新获取" );
        }
        throw new BusinessException (UserErrorCode.EMAIL_CODE_INVALID);
    }

    private String emailCodeKey (String scene, String email) {
        return EMAIL_CODE_PREFIX + scene + ":" + email;
    }

    //生成默认昵称 用户 + 8位随机数字 如：用户12345678
    private String generateDefaultNickName() {
        return "用户" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }
}
