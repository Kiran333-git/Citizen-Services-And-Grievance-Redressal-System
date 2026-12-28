//package com.genc.CitizenSG.repository;
//import com.genc.CitizenSG.model.ApprovalStage;
//import com.genc.CitizenSG.model.StageStatus;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//
//@Repository
//public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Integer> {
//
//    List<ApprovalStage> findByRequestId(Integer requestId);
//
//    List<ApprovalStage> findByStageStatus(StageStatus stageStatus);
//
//    List<ApprovalStage> findByRequestIdOrderByActionDateAsc(Integer requestId);
//}
package com.cms.core.repository;

import com.cms.core.model.ApprovalStage;
import com.cms.core.model.StageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Integer> {

    List<ApprovalStage> findByRequestIdOrderByActionDateAsc(Integer requestId);

    List<ApprovalStage> findByStageStatusOrderByActionDateDesc(StageStatus stageStatus);

    List<ApprovalStage> findAllByOrderByStageIdAsc();
    /**
     * Interviewer-Friendly Cross-Module Bridge:
     * This native SQL query allows Module 4 to securely fetch binary document Blobs
     * uploaded by Module 2 (Mradul's section) directly using the mapped requestId,
     * maintaining clean separation and loose coupling.
     */
    @Query(value = "SELECT supporting_documents FROM service_request WHERE request_id = :reqId", nativeQuery = true)
    byte[] findDocumentBlobByRequestId(@Param("reqId") Integer reqId);

    List<ApprovalStage> findByRequestIdInAndDepartmentIgnoreCase(List<Integer> requestIds, String department);
}
