$(document).ready(function () {
    const currentDessertId = $(".product").data("dessert-id") || $("#favoriteBtn").data("dessert-id") || null;
    const currentProductName = $(".productName").text().trim();

    // 1. 좋아요(추천하기) 기능 (회원 아이디당 디저트별 1회 제한 및 DB 영속 저장)
    $('.likeBtn').click(function () {
      let countSpan = $(this).find('.likeCount');
      $.ajax({
        url: "/api/desserts/like",
        type: "POST",
        data: { dessertId: currentDessertId, name: currentProductName },
        success: function (res) {
          if (res && typeof res.likeCount === 'number') {
            countSpan.text(res.likeCount);
            $.get("/api/demo/db-snapshot", function (db) {
              if (db && db.desserts && db.desserts.length > 0) {
                const $topList = $(".top-desserts-sidebar");
                if ($topList.length > 0) {
                  $topList.empty();
                  db.desserts.slice(0, 5).forEach(function (d, idx) {
                    $topList.append(`<li><a href="/detail?name=${encodeURIComponent(d.name)}">${idx + 1}위 ${d.name}</a></li>`);
                  });
                }
              }
            });
            alert("이 디저트를 추천했습니다!");
          }
        },
        error: function (xhr) {
          if (xhr.status === 401) {
            alert("로그인이 필요한 기능입니다. 로그인 페이지로 이동합니다.");
            window.location.href = "/login";
          } else if (xhr.status === 409) {
            alert(xhr.responseText || "이미 추천하신 디저트입니다.");
          } else {
            alert("추천 처리 중 오류가 발생했습니다.");
          }
        }
      });
    });

    // 2. 즐겨찾기 기능 (기획서 흐름도: 로그인 확인 -> DB is_selected 1/0 토글)
    $.ajax({
      url: "/api/favorites/status",
      type: "GET",
      data: { dessertId: currentDessertId, name: currentProductName },
      success: function (res) {
        if (res && res.isSelected === 1) {
          $("#favoriteBtn").text("star");
        } else {
          $("#favoriteBtn").text("star_border");
        }
      }
    });

    $("#favoriteBtn").click(function () {
      const $btn = $(this);
      $.ajax({
        url: "/api/favorites/toggle",
        type: "POST",
        data: { dessertId: currentDessertId, name: currentProductName },
        success: function (res) {
          if (res.isSelected === 1) {
            $btn.text("star");
            alert("먹고 싶어요 목록에 추가되었습니다!");
          } else {
            $btn.text("star_border");
            alert("먹고 싶어요 목록에서 해제되었습니다.");
          }
        },
        error: function (xhr) {
          if (xhr.status === 401) {
            alert("로그인이 필요한 기능입니다. 로그인 페이지로 이동합니다.");
            window.location.href = "/login";
          } else {
            alert("즐겨찾기 처리 중 오류가 발생했습니다.");
          }
        }
      });
    });

    // 3. 댓글 CRUD (해당 디저트 댓글 조회 / 로그인 확인 후 작성 / 작성자 본인 인라인 수정·삭제)
    function renderComments(comments) {
      // 중복으로 쌓인 동일 텍스트 시연 댓글 제거 및 '(시연계정)' 표기 정리
      const uniqueComments = [];
      const seenTexts = new Set();
      (comments || []).forEach(function (c) {
        if (c.user) {
          c.user = c.user.replace("(시연계정)", "");
        }
        const key = (c.user || "") + "::" + (c.text || "");
        if (!seenTexts.has(key)) {
          seenTexts.add(key);
          uniqueComments.push(c);
        }
      });
      // 만약 시연 댓글('고구마 무스랑 바스크 치즈 조합이...')이 여러 개 남아있으면 가장 마지막 1개만 유지
      const demoFiltered = [];
      let lastDemoComment = null;
      uniqueComments.forEach(function (c) {
        if (c.text && c.text.indexOf("고구마 무스랑 바스크 치즈 조합이") !== -1) {
          lastDemoComment = c;
        } else {
          demoFiltered.push(c);
        }
      });
      if (lastDemoComment) {
        demoFiltered.push(lastDemoComment);
      }
      comments = demoFiltered;

      $(".commentCount").text(`(${comments.length})`);
      const listContainer = $("#commentList");
      listContainer.empty();

      // 이미 댓글이 1개 이상 달려 있으면 새로고침이나 새 탭으로 들어와도 댓글창이 바로 보이도록 자동 펼침
      if (comments.length > 0) {
        $(".commentSection").removeClass("hidden");
      }

      if (comments.length === 0) {
        listContainer.append('<p class="noComments" style="text-align: center; color: #aaa; margin: 20px 0;">첫 번째 댓글을 남겨보세요!</p>');
        return;
      }

      comments.forEach(function (comment) {
        const dateStr = new Date(comment.date).toLocaleString('ko-KR', {
          year: 'numeric', month: '2-digit', day: '2-digit',
          hour: '2-digit', minute: '2-digit'
        }) + (comment.updated ? " (수정됨)" : "");

        const actionButtons = comment.isOwner ? `
          <button class="commentEditBtn" data-id="${comment.id}">수정</button>
          <button class="commentDeleteBtn" data-id="${comment.id}">삭제</button>
        ` : '';

        const commentHtml = `
          <div class="commentItem" data-id="${comment.id}">
            <div class="commentHeader">
              <span class="commentUser">${comment.user}</span>
              <div class="commentHeaderRight">
                <span class="commentDate">${dateStr}</span>
                ${actionButtons}
              </div>
            </div>
            <div class="commentText">${comment.text}</div>
          </div>
        `;
        listContainer.append(commentHtml);
      });
    }

    function loadComments() {
      $.ajax({
        url: "/api/comments",
        type: "GET",
        data: { dessertId: currentDessertId, dessertName: currentProductName },
        success: function (data) {
          renderComments(data);
        },
        error: function () {
          console.error("댓글을 불러오는데 실패했습니다.");
        }
      });
    }

    // 댓글 등록 버튼 클릭
    $("#submitComment").click(function () {
      const text = $("#commentInput").val().trim();
      if (!text) {
        alert("댓글 내용을 입력해주세요.");
        return;
      }

      $.ajax({
        url: "/api/comments",
        type: "POST",
        data: {
          dessertId: currentDessertId,
          dessertName: currentProductName,
          text: text
        },
        success: function (data) {
          $("#commentInput").val("");
          renderComments(data);
        },
        error: function (xhr) {
          if (xhr.status === 401) {
            alert("로그인이 필요한 기능입니다. 로그인 페이지로 이동합니다.");
            window.location.href = "/login";
          } else {
            alert(xhr.responseText || "댓글 등록에 실패했습니다.");
          }
        }
      });
    });

    // 댓글 인라인 수정: '수정' 클릭 시 팝업(prompt) 대신 그 자리 그대로 입력창으로 전환
    $(document).on("click", ".commentEditBtn", function () {
      const commentId = $(this).data("id");
      const $item = $(this).closest(".commentItem");

      // 이미 수정 중이면 중복 생성 방지
      if ($item.find(".inlineEditBox").length > 0) {
        return;
      }

      const $textDiv = $item.find(".commentText");
      const currentText = $textDiv.text();

      $textDiv.hide();
      $(this).hide();

      const editBoxHtml = `
        <div class="inlineEditBox">
          <textarea class="inlineEditTextarea" maxlength="500"></textarea>
          <div class="inlineEditActions">
            <button type="button" class="inlineCancelBtn">취소</button>
            <button type="button" class="inlineSaveBtn" data-id="${commentId}">저장</button>
          </div>
        </div>
      `;
      $item.append(editBoxHtml);
      $item.find(".inlineEditTextarea").val(currentText).focus();
    });

    // 인라인 수정 '취소' 클릭
    $(document).on("click", ".inlineCancelBtn", function () {
      const $item = $(this).closest(".commentItem");
      $item.find(".inlineEditBox").remove();
      $item.find(".commentText").show();
      $item.find(".commentEditBtn").show();
    });

    // 인라인 수정 '저장' 클릭
    $(document).on("click", ".inlineSaveBtn", function () {
      const commentId = $(this).data("id");
      const $item = $(this).closest(".commentItem");
      const newText = $item.find(".inlineEditTextarea").val().trim();

      if (!newText) {
        alert("댓글 내용을 입력해주세요.");
        return;
      }

      $.ajax({
        url: "/api/comments/" + commentId,
        type: "PUT",
        data: { text: newText },
        success: function (data) {
          renderComments(data);
        },
        error: function (xhr) {
          alert(xhr.responseText || "댓글 수정에 실패했습니다.");
        }
      });
    });

    // 댓글 삭제 클릭 (작성자 본인)
    $(document).on("click", ".commentDeleteBtn", function () {
      const commentId = $(this).data("id");
      if (!confirm("이 댓글을 삭제하시겠습니까?")) {
        return;
      }

      $.ajax({
        url: "/api/comments/" + commentId,
        type: "DELETE",
        success: function (data) {
          renderComments(data);
        },
        error: function (xhr) {
          alert(xhr.responseText || "댓글 삭제에 실패했습니다.");
        }
      });
    });

    // 말풍선 아이콘 클릭 시 댓글 영역 보이기/숨기기 토글
    $(".commentBtn").click(function () {
      const $section = $(".commentSection");
      $section.toggleClass("hidden");
      if (!$section.hasClass("hidden")) {
        $('html, body').animate({
          scrollTop: $section.offset().top - 20
        }, 300);
      }
    });

    // 초기 댓글 로딩
    loadComments();

    // 4. 최근 본 상품 로컬스토리지 저장
    function saveRecentView() {
      const productName = $(".productName").text();
      const productImg = $(".productImage").attr("src");
      const url = window.location.href;

      let recentViews = JSON.parse(localStorage.getItem('recentViews') || '[]');
      recentViews = recentViews.filter(item => item.name !== productName);
      recentViews.unshift({
        name: productName,
        img: productImg,
        url: url
      });

      if (recentViews.length > 3) {
        recentViews.pop();
      }

      localStorage.setItem('recentViews', JSON.stringify(recentViews));
      if (typeof window.renderRecentViews === 'function') {
        window.renderRecentViews();
      }
    }
    saveRecentView();
});
