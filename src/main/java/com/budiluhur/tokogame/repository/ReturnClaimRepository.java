package com.budiluhur.tokogame.repository;

import com.budiluhur.tokogame.model.ReturnClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnClaimRepository extends JpaRepository<ReturnClaim, String> {
    List<ReturnClaim> findAllByOrderByReturnDateDescIdDesc();
    List<ReturnClaim> findByStatusOrderByReturnDateDescIdDesc(String status);
}
