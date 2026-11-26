$(document).ready(function () {
  const $section = $("#monthThemeSection");
  const $title = $("#monthThemeTitle");
  const $sweetPotatoCards = $("#sweetPotatoThemeCards");
  const $peachCards = $("#peachThemeCards");
  const $switchBtn = $("#monthSwitchBtn");

  function applyMonthTheme(mode) {
    localStorage.setItem("monthlyThemeMode", mode);
    if (window.syncGlobalThemeColor) {
      window.syncGlobalThemeColor();
    }
    if (mode === "peach") {
      $section.addClass("peach-mode");
      $title.html("🍑 7월 이달의 테마: 복숭아 피크닉");
      $title.css("color", "#d9534f");
      $sweetPotatoCards.hide();
      $peachCards.fadeIn(250);
    } else {
      $section.removeClass("peach-mode");
      $title.html("🍠 11월 이달의 테마: 포근한 고구마 & 따뜻한 티타임");
      $title.css("color", "#7a4b2a");
      $peachCards.hide();
      $sweetPotatoCards.fadeIn(250);
    }
  }

  const urlParams = new URLSearchParams(window.location.search);
  const initialMode = urlParams.get("theme") || localStorage.getItem("monthlyThemeMode") || "sweet_potato";
  applyMonthTheme(initialMode);

  $switchBtn.click(function () {
    const current = localStorage.getItem("monthlyThemeMode") || "sweet_potato";
    const next = current === "sweet_potato" ? "peach" : "sweet_potato";
    applyMonthTheme(next);
  });

  // 키보드 단축키 (1 = 복숭아, 2 = 11월 고구마)
  $(document).on("keydown", function (e) {
    if ($(e.target).is("input, textarea")) return;
    if (e.key === "1") applyMonthTheme("peach");
    if (e.key === "2") applyMonthTheme("sweet_potato");
  });

  $(document).on("click", ".dessertCard", function () {
    let name = $(this).find("h3").text().trim();
    let img = $(this).find("img").attr("src");
    window.location.href = `/detail?name=${encodeURIComponent(name)}&img=${encodeURIComponent(img)}`;
  });
});
