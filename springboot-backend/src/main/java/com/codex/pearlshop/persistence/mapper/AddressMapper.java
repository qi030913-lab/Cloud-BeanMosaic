package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.AddressEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AddressMapper {

    @Select("""
            SELECT id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default
            FROM ums_address
            WHERE user_id = #{userId} AND is_default = 1
            LIMIT 1
            """)
    AddressEntity findDefaultByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default
            FROM ums_address
            WHERE id = #{id}
            LIMIT 1
            """)
    AddressEntity findById(Long id);

    @Update("""
            UPDATE ums_address
            SET is_default = 0
            WHERE user_id = #{userId}
            """)
    int clearDefault(@Param("userId") Long userId);

    @Insert("""
            INSERT INTO ums_address (user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default)
            VALUES (#{userId}, #{receiverName}, #{receiverPhone}, #{province}, #{city}, #{district}, #{detailAddress}, #{isDefault})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AddressEntity entity);

    @Update("""
            UPDATE ums_address
            SET receiver_name = #{receiverName},
                receiver_phone = #{receiverPhone},
                province = #{province},
                city = #{city},
                district = #{district},
                detail_address = #{detailAddress},
                is_default = #{isDefault}
            WHERE id = #{id}
            """)
    int update(AddressEntity entity);
}
