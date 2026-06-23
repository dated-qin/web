package com.lostfound.mapper;

import com.lostfound.entity.ClaimApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClaimApplyMapper {

    int insert(ClaimApply claimApply);

    ClaimApply findById(@Param("id") Integer id);

    ClaimApply findByItemIdAndApplicantId(@Param("itemId") Integer itemId,
                                           @Param("applicantId") Integer applicantId);

    List<ClaimApply> findByApplicantId(@Param("applicantId") Integer applicantId,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    long countByApplicantId(@Param("applicantId") Integer applicantId);

    List<ClaimApply> findByStatus(@Param("status") Integer status,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    long countByStatus(@Param("status") Integer status);

    int updateAudit(@Param("id") Integer id,
                    @Param("status") Integer status,
                    @Param("auditComment") String auditComment,
                    @Param("auditAdminId") Integer auditAdminId);

    int rejectOthersByItemId(@Param("itemId") Integer itemId,
                              @Param("excludeId") Integer excludeId);
}
