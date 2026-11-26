package kr.ac.kopo.hhs.todaysdessert.service;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Favorite;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    /**
     * 즐겨찾기 선택 상태(1: 선택 / 0: 해제) 조회
     */
    public boolean isDessertSelected(Member member, Dessert dessert) {
        if (member == null || dessert == null) {
            return false;
        }
        return favoriteRepository.findByMemberAndDessert(member, dessert)
                .map(fav -> fav.getIsSelected() != null && fav.getIsSelected() == 1)
                .orElse(false);
    }

    /**
     * 기획서 흐름도:
     * 미선택(신규 또는 0) 상태면 is_selected = 1로 save() [선택 등록]
     * 이미 선택됨(1) 상태면 is_selected = 0으로 save() [선택 해제]
     */
    @Transactional
    public int toggleFavorite(Member member, Dessert dessert) {
        Optional<Favorite> optionalFav = favoriteRepository.findByMemberAndDessert(member, dessert);
        if (optionalFav.isEmpty()) {
            Favorite newFav = new Favorite(member, dessert, 1);
            favoriteRepository.save(newFav);
            return 1;
        } else {
            Favorite fav = optionalFav.get();
            int nextState = (fav.getIsSelected() != null && fav.getIsSelected() == 1) ? 0 : 1;
            fav.setIsSelected(nextState);
            fav.setUpdatedAt(LocalDateTime.now());
            favoriteRepository.save(fav);
            return nextState;
        }
    }

    /**
     * 마이페이지(/favorite)에서 선택한 항목들을 일괄 선택 해제(is_selected = 0) 처리
     */
    @Transactional
    public void deselectFavorites(Member member, List<Dessert> desserts) {
        for (Dessert dessert : desserts) {
            favoriteRepository.findByMemberAndDessert(member, dessert).ifPresent(fav -> {
                fav.setIsSelected(0);
                fav.setUpdatedAt(LocalDateTime.now());
                favoriteRepository.save(fav);
            });
        }
    }

    /**
     * 마이페이지(/favorite) 조회: is_selected = 1 인 항목만 필터링하여 반환
     */
    public List<Favorite> getSelectedFavorites(Member member) {
        return favoriteRepository.findByMemberAndIsSelectedOrderByUpdatedAtDesc(member, 1);
    }
}
