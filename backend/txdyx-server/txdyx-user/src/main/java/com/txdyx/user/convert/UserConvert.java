package com.txdyx.user.convert;

import com.txdyx.user.dto.RegisterDTO;
import com.txdyx.user.entity.User;
import com.txdyx.user.vo.AdminUserVO;
import com.txdyx.user.vo.UserInfoVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户转换接口
 *
 * @author Alu
 * @date 2026-10-11
 */
@Mapper
public interface UserConvert {
    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    UserInfoVO toInfoVO (User user) ;
    AdminUserVO toAdminVO (User user) ;
    List <AdminUserVO> toAdminVOList (List<User> users) ;
}
