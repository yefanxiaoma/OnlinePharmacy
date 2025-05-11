package com.online_pharmacies.entity.favoritesDomain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 药品收藏表
 * </p>
 *
 * @author Wang
 * @since 2025-04-05
 */
@Getter
@Setter
@TableName("favorites")
@ApiModel(value = "Favorites对象", description = "药品收藏表")
public class Favorites implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("收藏ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("用户ID")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty("药品ID")
    @TableField("medication_id")
    private Integer medicationId;

    @ApiModelProperty("收藏时间")
    @TableField(value = "create_time")
    private Date createTime;
}
