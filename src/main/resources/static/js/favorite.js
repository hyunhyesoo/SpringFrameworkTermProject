$(document).ready(function () {
  // 1. 카드 클릭 시 상세 페이지로 이동 (단, 체크 아이콘 클릭 시에는 이동 방지)
  $(document).on("click", ".card", function (e) {
    if ($(e.target).hasClass("checkIcon")) {
      return;
    }
    let name = $(this).find("h3").text().trim();
    let img = $(this).find("img").attr("src");
    window.location.href = `/detail?name=${encodeURIComponent(name)}&img=${encodeURIComponent(img)}`;
  });

  // 2. 체크 아이콘 클릭 시 선택/해제 토글
  $(document).on("click", ".checkIcon", function (e) {
    e.stopPropagation();
    $(this).toggleClass("active");
    $(this).closest(".card").toggleClass("selected");
  });

  // 3. 삭제 버튼 클릭 시 선택된 항목들을 DB에서 is_selected = 0 (선택 해제)으로 갱신
  $(".wishlistDelete").click(function () {
    const selectedCards = $(".card.selected");

    if (selectedCards.length === 0) {
      alert("삭제할 항목을 선택하세요.");
      return;
    }

    if (confirm("선택한 " + selectedCards.length + "개의 항목을 삭제하시겠습니까?")) {
      const namesToDeselect = [];
      selectedCards.each(function () {
        const nameToRemove = $(this).find("h3").text().trim();
        namesToDeselect.push(nameToRemove);
      });

      $.ajax({
        url: "/api/favorites/deselect",
        type: "POST",
        traditional: true,
        data: { names: namesToDeselect },
        success: function () {
          selectedCards.remove();
          if ($(".cardGrid .card").length === 0) {
            $(".cardGrid").html("<p style='text-align:center; grid-column: 1 / -1; margin-top:50px; color:#888; font-size:18px;'>먹고싶어요 목록이 비어있습니다. 디저트 상세 페이지에서 별(★)을 눌러 추가해 보세요!</p>");
          }
        },
        error: function () {
          alert("삭제 처리 중 오류가 발생했습니다.");
        }
      });
    }
  });
});
