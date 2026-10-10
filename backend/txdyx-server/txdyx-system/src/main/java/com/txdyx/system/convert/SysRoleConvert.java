package com.txdyx.system.convert;

import com.txdyx.system.dto.SysRoleSaveDTO;
import com.txdyx.system.entity.SysRole;
import com.txdyx.system.vo.SysRoleVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 系统角色 转换器
 *
 * @author Alu
 * @date 2026-10-10
 */
@Mapper
public interface SysRoleConvert {
    SysRoleConvert INSTANCE = Mappers.getMapper(SysRoleConvert.class);
    SysRoleVO toVO(SysRole sysRole);
    List<SysRoleVO> toVOList(List<SysRole> sysRoleList);
    SysRole toEntity(SysRoleSaveDTO sysRoleSaveDTO);
}
