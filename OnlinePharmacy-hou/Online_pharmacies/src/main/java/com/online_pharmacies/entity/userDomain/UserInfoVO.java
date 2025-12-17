package com.online_pharmacies.entity.userDomain;

import lombok.Data;

/**
 * @author Wang
 */
@Data
public class UserInfoVO {
    private Integer id;
    private String userno;
    private String name;
    private Integer age;
    private Integer sex;
    private boolean deleted;
    private String phone;
}
