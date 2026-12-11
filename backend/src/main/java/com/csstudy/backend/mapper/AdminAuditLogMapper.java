package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.AdminAuditLog;

import java.util.List;

@Mapper
public interface AdminAuditLogMapper extends CrudMapper<AdminAuditLog, Long> {

    default Object idOf(AdminAuditLog e) { return e.getId(); }
}
