package kr.ac.kopo.hhs.todaysdessert.service;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DessertService {

    private final DessertJpaRepository dessertJpaRepository;

    public DessertService(DessertJpaRepository dessertJpaRepository) {
        this.dessertJpaRepository = dessertJpaRepository;
    }

    public List<Dessert> findAll() {
        return dessertJpaRepository.findAll();
    }

    /**
     * 오늘의 인기 디저트 TOP 5 산출:
     * DB에 누적 저장된 인기 점수 = (클릭 조회수 viewCount + 추천수 likeCount * 2) 내림차순으로 실시간 상위 5개 추출
     */
    public List<Dessert> findTop5() {
        List<Dessert> all = dessertJpaRepository.findAll();

        // 메인 홈 배너의 임시 '초코칩 쿠키'는 제외한 정규 디저트 중에서 인기순 정렬
        List<Dessert> ranked = new java.util.ArrayList<>();
        for (Dessert d : all) {
            if (!"초코칩 쿠키".equals(d.getName())) {
                ranked.add(d);
            }
        }

        ranked.sort((a, b) -> {
            int scoreA = a.getViewCount() + (a.getLikeCount() * 2);
            int scoreB = b.getViewCount() + (b.getLikeCount() * 2);
            if (scoreB != scoreA) {
                return Integer.compare(scoreB, scoreA); // 인기 점수 내림차순
            }
            return Long.compare(a.getId(), b.getId());
        });

        return ranked.subList(0, Math.min(5, ranked.size()));
    }

    /**
     * 디저트 상세 페이지 조회 시 누적 클릭 횟수(view_count) +1 증가 및 DB 영속 저장
     */
    @Transactional
    public void incrementViewCount(Dessert dessert) {
        if (dessert == null || dessert.getId() == null) {
            return;
        }
        dessert.setViewCount(dessert.getViewCount() + 1);
        dessertJpaRepository.save(dessert);
    }

    public Optional<Dessert> findById(Long id) {
        return dessertJpaRepository.findById(id);
    }

    public Optional<Dessert> findByName(String name) {
        return dessertJpaRepository.findFirstByName(name);
    }

    @Transactional
    public int incrementLikeCount(Long dessertId, String name, Long memberId) {
        Dessert dessert = null;
        if (dessertId != null) {
            dessert = dessertJpaRepository.findById(dessertId).orElse(null);
        }
        if (dessert == null && name != null && !name.trim().isEmpty()) {
            dessert = getOrCreateFallbackDessert(name.trim());
        }
        if (dessert == null) {
            return 0;
        }

        // 회원 ID별 중복 추천 방지 검사
        String currentLikes = dessert.getLikedMemberIds();
        String token = "," + memberId + ",";
        if (currentLikes.contains(token)) {
            throw new IllegalStateException("이미 추천하신 디저트입니다.");
        }

        if (currentLikes.isEmpty()) {
            dessert.setLikedMemberIds(token);
        } else {
            dessert.setLikedMemberIds(currentLikes + memberId + ",");
        }
        dessert.setLikeCount(dessert.getLikeCount() + 1);
        dessertJpaRepository.save(dessert);
        return dessert.getLikeCount();
    }

    @Transactional
    public Dessert getOrCreateFallbackDessert(String name) {
        String fallbackName = (name == null || name.trim().isEmpty()) ? "초코칩 쿠키" : name.trim();
        Optional<Dessert> existing = dessertJpaRepository.findFirstByName(fallbackName);
        if (existing.isPresent()) {
            return existing.get();
        }

        String fallbackCategory = "베이커리&구움과자";
        String fallbackImage = "imgs/recommended_dessert.png";
        if (fallbackName.contains("에이드") || fallbackName.contains("음료") || fallbackName.contains("커피")) {
            fallbackCategory = "음료";
            fallbackImage = "imgs/peach_ade.png";
        } else if (fallbackName.contains("케이크") || fallbackName.contains("타르트") || fallbackName.contains("파이")) {
            fallbackCategory = "케이크&타르트";
            fallbackImage = "imgs/peach_cake.png";
        } else if (fallbackName.contains("빙수") || fallbackName.contains("파르페")) {
            fallbackCategory = "빙수&파르페";
            fallbackImage = "imgs/category_bingsu.png";
        } else if (fallbackName.contains("아이스크림") || fallbackName.contains("요거트") || fallbackName.contains("그릭모모")) {
            fallbackCategory = "아이스크림&요거트";
            fallbackImage = "imgs/peach_greek_momo.png";
        } else if (fallbackName.contains("베이글") || fallbackName.contains("샌드위치")) {
            fallbackCategory = "베이글&샌드위치";
            fallbackImage = "imgs/category_bagel.png";
        }

        Dessert created = new Dessert(
                null,
                fallbackName,
                fallbackImage,
                5500,
                350,
                "밀, 우유, 계란",
                fallbackCategory,
                "달콤하고 부드러운 매력이 돋보이는 오늘의 추천 디저트입니다."
        );
        return dessertJpaRepository.save(created);
    }
}
