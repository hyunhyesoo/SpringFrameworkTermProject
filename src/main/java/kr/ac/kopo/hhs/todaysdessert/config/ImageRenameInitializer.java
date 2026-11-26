package kr.ac.kopo.hhs.todaysdessert.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(1)
public class ImageRenameInitializer implements CommandLineRunner {

    private static final Map<String, String> RENAME_MAP = new HashMap<>();
    private static final Map<String, String> GENERATED_IMAGES_MAP = new HashMap<>();

    static {
        // 홈/테마/소개
        RENAME_MAP.put("이달의테마.png", "theme_banner.png");
        RENAME_MAP.put("추천디저트.png", "recommended_dessert.png");
        RENAME_MAP.put("소개글.png", "intro_bg.png");
        RENAME_MAP.put("로고.jpg", "logo.jpg");

        // 카테고리 아이콘 6종
        RENAME_MAP.put("케이크.png", "category_cake.png");
        RENAME_MAP.put("베이글.png", "category_bagel.png");
        RENAME_MAP.put("베이커리.png", "category_bakery.png");
        RENAME_MAP.put("빙수.png", "category_bingsu.png");
        RENAME_MAP.put("아이스크림.png", "category_icecream.png");
        RENAME_MAP.put("음료.png", "category_drink.png");

        // 기존 디저트 상품 이미지 13종
        RENAME_MAP.put("복숭아그릭모모.png", "peach_greek_momo.png");
        RENAME_MAP.put("복숭아에이드.png", "peach_ade.png");
        RENAME_MAP.put("복숭아케이크.png", "peach_cake.png");
        RENAME_MAP.put("시나몬롤.png", "cinnamon_roll.png");
        RENAME_MAP.put("글레이즈드도넛.png", "glazed_donut.png");
        RENAME_MAP.put("딸기필링도넛.png", "strawberry_donut.png");
        RENAME_MAP.put("레몬필링도넛.png", "lemon_donut.png");
        RENAME_MAP.put("말차크림도넛.png", "matcha_donut.png");
        RENAME_MAP.put("스프링클도넛.png", "sprinkle_donut.png");
        RENAME_MAP.put("오레오크림도넛.png", "oreo_donut.png");
        RENAME_MAP.put("우유크림도넛.png", "milk_donut.png");
        RENAME_MAP.put("카스테라도넛.png", "castella_donut.png");
        RENAME_MAP.put("초코도넛.png", "choco_donut.png");

        // 신규 생성된 디저트 이미지 19종 (아티팩트 폴더 -> 프로젝트 imgs 폴더 자동 복사)
        String artifactDir = "C:\\Users\\AISW-509-192\\.gemini\\antigravity\\brain\\78e7511f-d0fd-4897-bc64-efcf00f29725\\";
        GENERATED_IMAGES_MAP.put(artifactDir + "patbingsu_1795575886571.jpg", "patbingsu.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "watermelon_punch_1795575897584.jpg", "watermelon_punch.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "strawberry_bingsu_1795575908068.jpg", "strawberry_bingsu.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "yogurt_icecream_1795575917634.jpg", "yogurt_icecream.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "ham_cheese_sandwich_1795575927754.jpg", "ham_cheese_sandwich.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "panini_1795575887581.jpg", "panini.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "plain_financiers_1795575900242.jpg", "plain_financiers.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "choco_financiers_1795575910901.jpg", "choco_financiers.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "blueberry_financiers_1795575972490.jpg", "blueberry_financiers.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "fig_financiers_1795575992859.jpg", "fig_financiers.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "lemon_madeleine_1795575893455.jpg", "lemon_madeleine.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "souffle_pancake_1795575903290.jpg", "souffle_pancake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "cream_cake_1795576010702.jpg", "cream_cake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "red_velvet_cake_1795575971664.jpg", "red_velvet_cake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "basque_cheesecake_1795575913957.jpg", "basque_cheesecake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "apple_juice_1795575892363.jpg", "apple_juice.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "tomato_juice_1795575903126.jpg", "tomato_juice.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "mango_smoothie_1795575987430.jpg", "mango_smoothie.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "strawberry_yogurt_smoothie_1795576007832.jpg", "strawberry_yogurt_smoothie.png");

        // 아이스크림&요거트 카테고리 신규 4종
        GENERATED_IMAGES_MAP.put(artifactDir + "berry_greek_yogurt_1795590088466.jpg", "berry_greek_yogurt.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "honeycomb_yogurt_icecream_1795590098905.jpg", "honeycomb_yogurt_icecream.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "matcha_gelato_1795590110378.jpg", "matcha_gelato.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "vanilla_affogato_1795590120739.jpg", "vanilla_affogato.png");

        // 견과류·땅콩·대두·피스타치오 특화 신규 5종
        GENERATED_IMAGES_MAP.put(artifactDir + "walnut_pie_1795590505676.jpg", "walnut_pie.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "chestnut_bread_1795590515133.jpg", "chestnut_bread.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "almond_latte_1795590526319.jpg", "almond_latte.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "pistachio_gelato_1795590538518.jpg", "pistachio_gelato.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "peanut_butter_cookie_1795590547700.jpg", "peanut_butter_cookie.png");

        // 브런치(몬테크리스토·잠봉뵈르), 꿀(말렌카·허니브레드·아몬드크루아상), 과일(바나나·메론·귤) 신규 8종
        GENERATED_IMAGES_MAP.put(artifactDir + "monte_cristo_1795590944943.jpg", "monte_cristo.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "jambon_beurre_1795590954876.jpg", "jambon_beurre.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "marlenka_cake_1795590966010.jpg", "marlenka_cake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "honey_bread_1795590975523.jpg", "honey_bread.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "almond_croissant_1795591850423.jpg", "almond_croissant.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "banana_crepe_1795590956072.jpg", "banana_crepe.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "melon_parfait_1795590966539.jpg", "melon_parfait.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "tangerine_tart_1795590976499.jpg", "tangerine_tart.png");

        // 11월 이달의 테마(포근한 고구마) 배너 및 신규 메뉴 5종
        GENERATED_IMAGES_MAP.put(artifactDir + "sweet_potato_theme_banner_1795593179314.jpg", "sweet_potato_theme_banner.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "sweet_potato_cheesecake_1795593188908.jpg", "sweet_potato_cheesecake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "sweet_potato_brulee_1795593198965.jpg", "sweet_potato_brulee.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "sweet_potato_financiers_1795593181025.jpg", "sweet_potato_financiers.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "sweet_potato_latte_1795593190047.jpg", "sweet_potato_latte.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "cinnamon_apple_tea_1795593199947.jpg", "cinnamon_apple_tea.png");

        // 7월 이달의 테마(복숭아 피크닉) 추가 메뉴 2종 (중복 케이크 교체)
        GENERATED_IMAGES_MAP.put(artifactDir + "peach_tart_1795593966543.jpg", "peach_tart.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "peach_iced_tea_1795593976455.jpg", "peach_iced_tea.png");

        // 11월 테마 전용 '오늘의 추천' 디저트 (밤 몽블랑 타르트)
        GENERATED_IMAGES_MAP.put(artifactDir + "recommended_montblanc_1795594450503.jpg", "recommended_montblanc.png");

        // 6대 카테고리 미니멀 라인 아트(선 일러스트) 로고 아이콘
        GENERATED_IMAGES_MAP.put(artifactDir + "category_cake_line_1795599561133.jpg", "category_cake.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "category_bagel_line_1795599570740.jpg", "category_bagel.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "category_bakery_line_1795599617546.jpg", "category_bakery.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "category_bingsu_line_1795599564129.jpg", "category_bingsu.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "category_icecream_line_1795599572419.jpg", "category_icecream.png");
        GENERATED_IMAGES_MAP.put(artifactDir + "category_drink_line_1795599581894.jpg", "category_drink.png");
    }

    @Override
    public void run(String... args) {
        String[] targetDirs = {
                "src/main/resources/static/imgs",
                "build/resources/main/static/imgs"
        };

        for (String dirPath : targetDirs) {
            File dir = new File(dirPath);
            if (!dir.exists() || !dir.isDirectory()) {
                continue;
            }
            // 1. 한글 파일명 -> 영문 파일명 변경
            for (Map.Entry<String, String> entry : RENAME_MAP.entrySet()) {
                Path oldFile = dir.toPath().resolve(entry.getKey());
                Path newFile = dir.toPath().resolve(entry.getValue());
                try {
                    if (Files.exists(oldFile)) {
                        Files.move(oldFile, newFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException e) {
                    System.err.println("Failed to rename image: " + oldFile + " -> " + newFile);
                }
            }

            // 2. 신규 생성된 디저트 및 카테고리 라인 아트 이미지 복사 (기존 파일 덮어쓰기)
            for (Map.Entry<String, String> entry : GENERATED_IMAGES_MAP.entrySet()) {
                Path srcFile = Path.of(entry.getKey());
                Path destFile = dir.toPath().resolve(entry.getValue());
                try {
                    if (Files.exists(srcFile)) {
                        Files.copy(srcFile, destFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException e) {
                    System.err.println("Failed to copy generated image: " + srcFile + " -> " + destFile);
                }
            }
            // 3. 제외된 꿀타래 이미지가 남아있다면 정리
            try {
                Files.deleteIfExists(dir.toPath().resolve("kkultarae.png"));
            } catch (IOException ignored) {}
        }
    }
}
