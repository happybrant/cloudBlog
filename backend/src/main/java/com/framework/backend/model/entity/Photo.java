package com.framework.backend.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.framework.backend.common.MyBaseEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fuCong
 * @version 1.0.0 @Description 图片
 * @createTime 2022-06-13 11:13:00
 */
@Data
@NoArgsConstructor
@TableName(value = "ts_photo")
public class Photo extends MyBaseEntity {
  /** 图片路径 */
  @TableField("file_id")
  private String fileId;

  /** 所属相册id */
  @TableField("album_id")
  private int albumId;

  /** 图片描述 */
  @TableField("description")
  private String description;

  public Photo(String fileId, int albumId, String description) {
    this.fileId = fileId;
    this.albumId = albumId;
    this.description = description;
    this.status = 1;
  }

  private Integer status;

  @TableField(exist = false)
  private String filePath;
}
