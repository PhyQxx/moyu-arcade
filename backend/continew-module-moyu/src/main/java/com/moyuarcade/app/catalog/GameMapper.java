package com.moyuarcade.app.catalog;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface GameMapper extends BaseMapper<GameEntity> {

    @Update("UPDATE moyu_games SET play_count = play_count + #{delta}, updated_at = CURRENT_TIMESTAMP WHERE slug = #{slug}")
    int addPlayCount(@Param("slug") String slug, @Param("delta") long delta);

    @Update("UPDATE moyu_games SET like_count = like_count + 1, updated_at = CURRENT_TIMESTAMP WHERE slug = #{slug}")
    int incrementLikeCount(@Param("slug") String slug);
}
