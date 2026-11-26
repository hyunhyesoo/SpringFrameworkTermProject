package kr.ac.kopo.hhs.todaysdessert.config;

import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertJpaRepository;
import kr.ac.kopo.hhs.todaysdessert.repository.DessertRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {

    private final DessertJpaRepository dessertJpaRepository;
    private final DessertRepository dessertRepository;

    public DataInitializer(DessertJpaRepository dessertJpaRepository, DessertRepository dessertRepository) {
        this.dessertJpaRepository = dessertJpaRepository;
        this.dessertRepository = dessertRepository;
    }

    @Override
    public void run(String... args) {
        // 제외된 '꿀타래'가 기존 DB에 남아있다면 자동 삭제
        dessertJpaRepository.findFirstByName("꿀타래").ifPresent(dessertJpaRepository::delete);

        // 기존 13종 + 신규 36종(총 49종) 디저트 및 홈 화면 추천 디저트(초코칩 쿠키)를 DB에 동기화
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
                        d.getDescription(),
                        d.getTags()
                );
                dessertJpaRepository.save(entity);
            } else {
                boolean changed = false;
                if (!d.getImage().equals(existing.getImage())) {
                    existing.setImage(d.getImage());
                    changed = true;
                }
                if (d.getDescription() != null && !d.getDescription().equals(existing.getDescription())) {
                    existing.setDescription(d.getDescription());
                    changed = true;
                }
                if (d.getTags() != null && !d.getTags().equals(existing.getTags())) {
                    existing.setTags(d.getTags());
                    changed = true;
                }
                if (d.getCategory() != null && !d.getCategory().equals(existing.getCategory())) {
                    existing.setCategory(d.getCategory());
                    changed = true;
                }
                if (d.getAllergy() != null && !d.getAllergy().equals(existing.getAllergy())) {
                    existing.setAllergy(d.getAllergy());
                    changed = true;
                }
                if (changed) {
                    dessertJpaRepository.save(existing);
                }
            }
        }

        // 메인 홈 '오늘의 추천' (초코칩 쿠키)도 DB에 기준 데이터로 등록
        Dessert cookie = dessertJpaRepository.findFirstByName("초코칩 쿠키").orElse(null);
        String cookieTags = "단맛, 고소함, 따뜻함 (HOT), 가을 메뉴, 겨울 메뉴, 쿠키, 초코, 초콜릿, 빵, 제빵, 베이커리, 구움과자";
        String cookieAllergy = "밀, 우유, 계란, 대두, 카페인";
        if (cookie == null) {
            dessertJpaRepository.save(new Dessert(
                    null,
                    "초코칩 쿠키",
                    "imgs/recommended_dessert.png",
                    5500,
                    350,
                    cookieAllergy,
                    "베이커리&구움과자",
                    "진한 초콜릿 칩이 아낌없이 박혀 있는 바삭하고 달콤한 오늘의 추천 쿠키입니다.",
                    cookieTags
            ));
        } else {
            cookie.setTags(cookieTags);
            cookie.setAllergy(cookieAllergy);
            cookie.setCategory("베이커리&구움과자");
            dessertJpaRepository.save(cookie);
        }
    }
}
