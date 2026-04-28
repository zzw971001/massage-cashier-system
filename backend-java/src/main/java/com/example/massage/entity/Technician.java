package com.example.massage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("technician")
public class Technician {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    private String skill;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
