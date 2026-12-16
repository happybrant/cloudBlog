package com.framework.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.backend.model.entity.Photo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author fuCong
 * @version 1.0.0 @Description TODO
 * @createTime 2022-06-13 12:23:00
 */
@Mapper
public interface PhotoMapper extends BaseMapper<Photo> {

    IPage<Photo> selectPhotoListWithFilePath(Page<Photo> page, @Param("albumId") int albumId,
                                             @Param("status") int status);
}