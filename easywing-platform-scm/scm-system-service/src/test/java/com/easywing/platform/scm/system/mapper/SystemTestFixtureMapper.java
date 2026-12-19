package com.easywing.platform.scm.system.mapper;

import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * scm-system-service 端到端测试夹具 Mapper。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface SystemTestFixtureMapper {

    // ===== ScmUserUnifiedAccountE2ETest =====

    @Delete("DELETE FROM maku_boot.sys_user WHERE username LIKE CONCAT(#{prefix}, '%')")
    int deleteUsersByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO maku_boot.sys_user (username, password, real_name, status, deleted, scm_vd_id)
            VALUES (#{userName}, 'x', #{realName}, 1, 0, #{vdId})
            """)
    int insertUser(@Param("userName") String userName, @Param("realName") String realName, @Param("vdId") String vdId);

    default Long selectUserId(@Param("userName") String userName) {
        Object o = com.baomidou.mybatisplus.extension.toolkit.SqlRunner.db()
                .selectObj("SELECT id FROM maku_boot.sys_user WHERE username = ?", userName);
        if (o instanceof Number n) {
            return n.longValue();
        }
        return o == null ? null : Long.valueOf(o.toString());
    }

    default Map<String, Object> selectPlatformUser(@Param("id") Long id) {
        return com.baomidou.mybatisplus.extension.toolkit.SqlRunner.db()
                .selectOne("SELECT username, password, status FROM maku_boot.sys_user WHERE id = ?", id);
    }

    // ===== SystemAdminE2ETest =====

    @Delete("DELETE FROM SYS_HelpDoc WHERE DocTitle LIKE CONCAT(#{prefix}, '%')")
    int deleteHelpDocsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_MenuVisitLog WHERE MenuName LIKE CONCAT(#{prefix}, '%')")
    int deleteMenuVisitLogsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_PageMenu WHERE Name LIKE CONCAT(#{prefix}, '%')")
    int deletePageMenusByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO SYS_MenuVisitLog (MenuId, MenuName, UserId, UserName, CreatedOn)
            VALUES (#{menuId}, #{menuName}, #{userId}, #{userName}, NOW())
            """)
    int insertMenuVisitLog(
            @Param("menuId") int menuId,
            @Param("menuName") String menuName,
            @Param("userId") int userId,
            @Param("userName") String userName);

    // ===== SystemLogAndDesignerCodeE2ETest =====

    @Delete("DELETE FROM SYS_NoticeViewLog WHERE CreateBy LIKE CONCAT(#{prefix}, '%')")
    int deleteNoticeViewLogsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_HelpDocViewLog WHERE CreateBy LIKE CONCAT(#{prefix}, '%')")
    int deleteHelpDocViewLogsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_ProcessLog WHERE CreateBy = #{createBy}")
    int deleteProcessLogsByCreator(@Param("createBy") String createBy);

    @Delete("DELETE FROM SYS_Notice WHERE NoticeTitle LIKE CONCAT(#{prefix}, '%')")
    int deleteNoticesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM SYS_Member WHERE UserName LIKE CONCAT(#{prefix}, '%')")
    int deleteMembersByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO SYS_HelpDoc (Id, PageCode, DocCategory, DocTitle, DocContent, IsPublish)
            VALUES (#{id}, #{pageCode}, '测试', #{title}, 'content', 1)
            """)
    int insertHelpDoc(@Param("id") String id, @Param("pageCode") String pageCode, @Param("title") String title);

    @Insert("INSERT INTO SYS_HelpDocViewLog (DocId, CreateBy, CreateDate) VALUES (#{docId}, #{createBy}, NOW())")
    int insertHelpDocViewLog(@Param("docId") String docId, @Param("createBy") String createBy);

    default Integer selectNextNoticeId() {
        Object o = com.baomidou.mybatisplus.extension.toolkit.SqlRunner.db()
                .selectObj("SELECT AUTO_INCREMENT FROM information_schema.tables"
                        + " WHERE table_schema = DATABASE() AND table_name = 'SYS_Notice'");
        if (o instanceof Number n) {
            return n.intValue();
        }
        return o == null ? null : Integer.valueOf(o.toString());
    }

    @Insert(
            """
            INSERT INTO SYS_Notice (Id, NoticeTitle, NoticeContent, IsPublish)
            VALUES (#{id}, #{title}, 'content', 1)
            """)
    int insertNotice(@Param("id") int id, @Param("title") String title);

    @Insert("INSERT INTO SYS_NoticeViewLog (NoticeId, CreateBy, CreateDate) VALUES (#{noticeId}, #{createBy}, NOW())")
    int insertNoticeViewLog(@Param("noticeId") int noticeId, @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO SYS_ProcessLog (Log_Content, CreateBy, CreateDate)
            VALUES (#{content}, #{createBy}, NOW())
            """)
    int insertProcessLog(@Param("content") String content, @Param("createBy") String createBy);
}
