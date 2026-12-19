package com.easywing.platform.scm.item.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * scm-item-service 端到端测试夹具 Mapper。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ItemTestFixtureMapper {

    // ===== ItemCertificatePaperOutsideE2ETest =====

    @Delete("DELETE FROM DS_ItemCertificate WHERE ItemSku LIKE CONCAT(#{prefix}, '%')")
    int deleteCertificatesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemPaper WHERE ItemSpu LIKE CONCAT(#{prefix}, '%')")
    int deletePapersByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_OutsideItem WHERE DesignCode LIKE CONCAT(#{prefix}, '%')")
    int deleteOutsideItemsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemSkc WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteSkcsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_Design WHERE DesignCode LIKE CONCAT(#{prefix}, '%')")
    int deleteDesignsByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Size WHERE SizeCode LIKE CONCAT(#{prefix}, '%')")
    int deleteSizesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM BASE_Color WHERE Id LIKE CONCAT(#{prefix}, '%')")
    int deleteColorsByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemSpu, ItemName, CreateDate)
            VALUES (#{id}, #{itemSkc}, #{itemSpu}, #{itemName}, NOW())
            """)
    int insertSkc(
            @Param("id") String id,
            @Param("itemSkc") String itemSkc,
            @Param("itemSpu") String itemSpu,
            @Param("itemName") String itemName);

    @Insert(
            """
            INSERT INTO BASE_Size (Id, RankNo, SizeCode, SizeName, CreateDate)
            VALUES (#{id}, 1, #{sizeCode}, #{sizeName}, NOW())
            """)
    int insertSize(@Param("id") String id, @Param("sizeCode") String sizeCode, @Param("sizeName") String sizeName);

    // ===== ItemSkcDesignColorE2ETest =====

    @Delete("DELETE FROM DS_DevBomHeader WHERE DsId LIKE CONCAT(#{prefix}, '%')")
    int deleteDevBomHeadersByPrefix(@Param("prefix") String prefix);

    @Insert(
            """
            INSERT INTO DS_DevBomHeader (HeadId, DsId, ColorId, BomStatus, Category)
            VALUES (#{headId}, #{dsId}, #{colorId}, '大货', '齐色样')
            """)
    int insertDevBomHeader(
            @Param("headId") String headId, @Param("dsId") String dsId, @Param("colorId") String colorId);

    // ===== PrintDataE2ETest =====

    @Delete("DELETE FROM DS_ItemBarCode WHERE ItemSkc LIKE CONCAT(#{prefix}, '%')")
    int deleteBarCodesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemBomLine WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteBomLinesByPrefix(@Param("prefix") String prefix);

    @Delete("DELETE FROM DS_ItemBomHeader WHERE HeadId LIKE CONCAT(#{prefix}, '%')")
    int deleteBomHeadersByPrefix(@Param("prefix") String prefix);

    @Insert("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (#{id}, '黑色', 'BLK', 1)")
    int insertBlackColor(@Param("id") String id);

    @Insert(
            """
            INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemName, ItemSpu, ColorId, SizeGroup,
                                    TagPrice, StandardPrice, OnePrice, IsEnabled)
            VALUES (#{id}, #{itemSkc}, '测试连衣裙', 'SPU-TEST', #{colorId}, 'A', 399.00, 199.00, 159.00, 1)
            """)
    int insertPrintSkc(@Param("id") String id, @Param("itemSkc") String itemSkc, @Param("colorId") String colorId);

    @Insert(
            """
            INSERT INTO DS_ItemCertificate (Id, ItemSkc, ItemSku, SizeCode, SizeName)
            VALUES (#{id}, #{itemSkc}, #{itemSku}, 'M', '中')
            """)
    int insertCertificate(@Param("id") String id, @Param("itemSkc") String itemSkc, @Param("itemSku") String itemSku);

    @Insert(
            """
            INSERT INTO DS_ItemBarCode (Id, ItemSkc, ItemSku, ItemBarCode, GuiGe)
            VALUES (#{id}, #{itemSkc}, #{itemSku}, '6901234567890', '常规')
            """)
    int insertBarCode(@Param("id") String id, @Param("itemSkc") String itemSkc, @Param("itemSku") String itemSku);

    @Insert("INSERT INTO DS_ItemBomHeader (HeadId, ItemSkcId) VALUES (#{headId}, #{skcId})")
    int insertBomHeader(@Param("headId") String headId, @Param("skcId") String skcId);

    @Insert(
            """
            INSERT INTO DS_ItemBomLine (LineId, HeadId, MtrCatagory, UsePart, ItemUseNum, Wastage)
            VALUES (#{lineId}, #{headId}, '主面料', '大身', 1.25, 3.0)
            """)
    int insertBomLine(@Param("lineId") String lineId, @Param("headId") String headId);
}
