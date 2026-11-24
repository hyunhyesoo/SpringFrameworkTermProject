package kr.ac.kopo.hhs.todaysdessert.config;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertJpaRepository;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DessertJpaRepository dessertJpaRepository;
    private final DessertRepository dessertRepository;

    public DataInitializer(DessertJpaRepository dessertJpaRepository, DessertRepository dessertRepository) {
        this.dessertJpaRepository = dessertJpaRepository;
        this.dessertRepository = dessertRepository;
    }

    @Override
    public void run(String... args) {
        // 기존 DessertRepository에 정의된 13개 디저트 + 홈 화면 추천 디저트(초코칩 쿠키)를 DB에 동기화
        List<Dessert> initialDesserts = dessertRepository.findAll();
        for (Dessert d : initialDesserts) {
            Dessert existing = dessertJpaRepository.findFirstByName(d.getName()).orElse(null);
            if (existing == null) {
                Dessert entity = new Dessert(
                        null,
                        d.getName(),
                        d.getImage(),
                        d.getPrice(),
                        d.getCalories(),
                        d.getAllergy(),
                        d.getCategory(),
                        d.getDescription()
                );
                dessertJpaRepository.save(entity);
            } else {
                // 한글 파일명이 남아있을 경우 영문 파일명으로 자동 업데이트
                if (!d.getImage().equals(existing.getImage())) {
                    existing.setImage(d.getImage());
                    dessertJpaRepository.save(existing);
                }
            }
        }

        // 메인 홈 '오늘의 추천' (초코칩 쿠키)도 DB에 기준 데이터로 등록해 즐겨찾기/댓글 참조 가능하도록 보장
        if (dessertJpaRepository.findFirstByName("초코칩 쿠키").isEmpty()) {
            dessertJpaRepository.save(new Dessert(
                    null,
                    "초코칩 쿠키",
                    "imgs/recommended_dessert.png",
                    5500,
                    350,
                    "밀, 우유, 계란, 대두",
                    "베이커리",
                    "진한 초콜릿 칩이 아낌없이 박혀 있는 바삭하고 달콤한 오늘의 추천 쿠키입니다."
            ));
        }
    }
}
