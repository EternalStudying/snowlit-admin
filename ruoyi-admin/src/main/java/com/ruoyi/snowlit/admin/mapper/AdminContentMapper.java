package com.ruoyi.snowlit.admin.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.snowlit.admin.domain.ContentSaveRequest;
import com.ruoyi.snowlit.admin.domain.ContentRow;

public interface AdminContentMapper
{
    List<ContentRow> selectAlbums(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    List<ContentRow> selectPhotos(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    List<ContentRow> selectWishes(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    List<ContentRow> selectDiaries(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    List<ContentRow> selectMessages(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    List<ContentRow> selectMoments(@Param("keyword") String keyword, @Param("beginTime") String beginTime,
            @Param("endTime") String endTime);

    Map<String, Object> selectAlbumDetail(@Param("id") Long id);

    Map<String, Object> selectPhotoDetail(@Param("id") Long id);

    Map<String, Object> selectWishDetail(@Param("id") Long id);

    Map<String, Object> selectDiaryDetail(@Param("id") Long id);

    Map<String, Object> selectMessageDetail(@Param("id") Long id);

    Map<String, Object> selectMomentDetail(@Param("id") Long id);

    int insertAlbum(ContentSaveRequest request);

    int updateAlbum(ContentSaveRequest request);

    int deleteAlbum(@Param("id") Long id);

    int insertPhoto(ContentSaveRequest request);

    int updatePhoto(ContentSaveRequest request);

    int deletePhoto(@Param("id") Long id);

    int insertWish(ContentSaveRequest request);

    int updateWish(ContentSaveRequest request);

    int deleteWish(@Param("id") Long id);

    int insertDiary(ContentSaveRequest request);

    int updateDiary(ContentSaveRequest request);

    int softDeleteDiary(@Param("id") Long id);

    int insertMessage(ContentSaveRequest request);

    int updateMessage(ContentSaveRequest request);

    int softDeleteMessage(@Param("id") Long id);

    int insertMoment(ContentSaveRequest request);

    int updateMoment(ContentSaveRequest request);

    int softDeleteMoment(@Param("id") Long id);
}
