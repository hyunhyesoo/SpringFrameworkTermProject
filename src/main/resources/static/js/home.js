$(document).ready(function () {
  const $themeBanner = $(".theme");
  const $switchBtn = $("#themeSwitchBtn");

  // 현재 선택된 테마 상태 (기본값: 11월 고구마 테마 'sweet_potato', 여름 복숭아 테마 'peach')
  function applyHomeTheme(themeMode, withFade) {
    localStorage.setItem("monthlyThemeMode", themeMode);
    if (window.syncGlobalThemeColor) {
      window.syncGlobalThemeColor();
    }
    const updateBg = function () {
      if (themeMode === "peach") {
        $themeBanner.addClass("peach-mode");
        $switchBtn.html("🍑 7월 테마 (복숭아) ⇄ 🍠 11월 테마 (고구마)");
      } else {
        $themeBanner.removeClass("peach-mode");
        $switchBtn.html("🍠 11월 테마 (고구마) ⇄ 🍑 7월 테마 (복숭아)");
      }
    };

    if (withFade) {
      $themeBanner.css("opacity", "0.25");
      setTimeout(function () {
        updateBg();
        $themeBanner.css("opacity", "1");
      }, 220);
    } else {
      updateBg();
    }
  }

  // 초기 진입 시 저장된 테마(없으면 기본 11월 고구마 테마) 적용
  const savedMode = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
  applyHomeTheme(savedMode, false);

  // 시연용 테마 전환 버튼 클릭 (배너 페이지 이동으로 이벤트 전파 방지)
  $switchBtn.click(function (e) {
    e.stopPropagation();
    const current = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
    const next = current === "sweet_potato" ? "peach" : "sweet_potato";
    applyHomeTheme(next, true);
  });

  // 키보드 단축키 지원 (검색창 입력 중이 아닐 때 숫자 '1' = 복숭아 테마, '2' = 11월 고구마 테마)
  $(document).on("keydown", function (e) {
    if ($(e.target).is("input, textarea")) return;
    if (e.key === "1") {
      applyHomeTheme("peach", true);
    } else if (e.key === "2") {
      applyHomeTheme("sweet_potato", true);
    }
  });

  // 이달의 테마 배너 클릭 시 month.html로 이동
  $themeBanner.click(function () {
    const current = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
    window.location.href = "/month?theme=" + encodeURIComponent(current);
  });

  // 오늘의 추천 디저트 클릭 시 현재 테마에 맞는 추천 디저트의 detail.html로 이동
  $(".recommended").click(function () {
    const current = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
    if (current === "peach") {
      window.location.href = "/detail?name=" + encodeURIComponent("초코칩 쿠키") + "&img=" + encodeURIComponent("imgs/recommended_dessert.png");
    } else {
      window.location.href = "/detail?name=" + encodeURIComponent("밤 몽블랑 타르트") + "&img=" + encodeURIComponent("imgs/recommended_montblanc.png");
    }
  });

  // 이달의 테마 디저트 댓글 이벤트 배너 클릭 시 이달의 테마 페이지(/month)로 이동
  $(".comment-event").click(function () {
    const current = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
    window.location.href = "/month?theme=" + encodeURIComponent(current);
  });
});
