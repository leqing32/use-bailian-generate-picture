package com.example.lang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lang.entity.ImageGallery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 图片画廊 Mapper。
 * <p>按用户查询图片生成记录，支持按时间倒序浏览。</p>
 */
@Mapper
public interface ImageGalleryMapper extends BaseMapper<ImageGallery> {

    /** 查询指定用户的所有图片，按创建时间降序排列 */
    @Select("SELECT * FROM image_gallery WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<ImageGallery> selectByUserId(Long userId);
}
