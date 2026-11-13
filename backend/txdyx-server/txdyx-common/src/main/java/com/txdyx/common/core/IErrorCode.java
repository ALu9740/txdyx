package com.txdyx.common.core;

/**
 * 业务错误码接口
 * 1xxx 通用  2xxx system  3xxx user  4xxx rider  5xxx wallet  6xxx dict  7xxx order  8xxx ai
 *
 * @author Alu
 * @date 2026-10-11
 */
public interface IErrorCode {
    Integer getCode();
    String getMessage();
}
