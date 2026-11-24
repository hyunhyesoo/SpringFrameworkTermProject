package kr.ac.kopo.hhs.todaysdessert.repository;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Favorite;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByMemberAndDessert(Member member, Dessert dessert);
    List<Favorite> findByMemberAndIsSelectedOrderByUpdatedAtDesc(Member member, Integer isSelected);
}
