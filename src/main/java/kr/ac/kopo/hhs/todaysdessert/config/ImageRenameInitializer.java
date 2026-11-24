package kr.ac.kopo.hhs.todaysdessert.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@Component
public class ImageRenameInitializer implements CommandLineRunner {

    private static final Map<String, String> RENAME_MAP = new HashMap<>();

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

        // 디저트 상품 이미지 13종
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
        }
    }
}
