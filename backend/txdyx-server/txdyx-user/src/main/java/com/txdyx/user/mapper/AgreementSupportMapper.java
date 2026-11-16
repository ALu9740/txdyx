package com.txdyx.user.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.user.vo.AgreementRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 协议模块 跨表查询
 *
 * @author Alu
 * @date 2026-11-13
 */
@Mapper
public interface AgreementSupportMapper {

    /**
     * 签署名单分页（JOIN user 取昵称/学号）
     *
     * @param page 分页查询参数
     * @param code 协议编码
     * @param version 协议版本
     * @return 分页结果
     */
    Page<AgreementRecordVO> selectRecordPage(Page<AgreementRecordVO> page, @Param("code") String code, @Param("version") String version);

    /**
     * 已签人数（该 code+version 去重 user）
     *
     * @param code 协议编码
     * @param version 协议版本
     * @return 已签人数
     */
    Long countSigned(@Param("code") String code, @Param("version") String version);

    /**
     * 应签人数：全部未删除用户（用户协议/隐私政策口径）
     *
     * @return 应签人数
     */
    Long countRequiredUsers();

    /**
     * 应签人数：审核通过的骑手数（骑手协议口径）
     *
     * @return 应签人数
     */
    Long countRequiredRiders();

    /**
     * 该用户是否为审核通过的骑手（骑手协议 pending 判断用）
     *
     * @param userId 用户 ID
     * @return 是否为审核通过的骑手
     */
    Long countActiveRider(@Param("userId") Long userId);

    /**
     * 含软删的历史最大版本号（v{n}.0 取 n；原生 SQL 不走 @TableLogic，防删除旧版后重号）
     *
     * @param code 协议编码
     * @return 历史最大版本号，无任何版本时为 null
     */
    Long selectMaxVersionNo(@Param("code") String code);
}