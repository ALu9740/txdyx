package com.txdyx.system.convert;

import com.txdyx.system.dto.SysMenuSaveDTO;
import com.txdyx.system.entity.SysMenu;
import com.txdyx.system.vo.SysMenuTreeVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * 系统菜单/权限 转换器
 *
 * @author Alu
 * @date 2026-10-10
 */
@Mapper
public interface SysMenuConvert {
    SysMenuConvert INSTANCE = Mappers.getMapper(SysMenuConvert.class);
    SysMenuTreeVO toTreeVO(SysMenu sysMenu);
    SysMenu toEntity(SysMenuSaveDTO sysMenuSaveDTO);
}
