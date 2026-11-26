package kr.ac.kopo.hhs.todaysdessert.service;

import kr.ac.kopo.hhs.todaysdessert.domain.Comment;
import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;
import kr.ac.kopo.hhs.todaysdessert.repository.CommentJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentJpaRepository commentJpaRepository;

    @Autowired
    public CommentServiceImpl(CommentJpaRepository commentJpaRepository) {
        this.commentJpaRepository = commentJpaRepository;
    }

    @Override
    public List<Comment> getAllComments() {
        return commentJpaRepository.findAll();
    }

    @Override
    public List<Comment> getCommentsByDessert(Dessert dessert) {
        if (dessert == null) {
            return commentJpaRepository.findAll();
        }
        return commentJpaRepository.findByDessertOrderByCreatedAtAsc(dessert);
    }

    @Override
    @Transactional
    public List<Comment> addComment(String user, String text, String password) {
        Comment comment = new Comment();
        comment.setUser(user != null && !user.trim().isEmpty() ? user : "방문자");
        comment.setContent(text);
        comment.setPassword(password);
        comment.setDate(System.currentTimeMillis());
        comment.setCreatedAt(LocalDateTime.now());
        commentJpaRepository.save(comment);
        return commentJpaRepository.findAll();
    }

    @Override
    @Transactional
    public List<Comment> addComment(Member member, Dessert dessert, String content) {
        Comment comment = new Comment(member, dessert, content);
        commentJpaRepository.save(comment);
        return getCommentsByDessert(dessert);
    }

    @Override
    @Transactional
    public List<Comment> updateComment(Long commentId, Member member, String content) throws IllegalArgumentException {
        Comment comment = commentJpaRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글이 존재하지 않습니다."));

        // 작성자 본인 검증
        if (member == null || comment.getMember() == null || !comment.getMember().getId().equals(member.getId())) {
            throw new IllegalArgumentException("작성자 본인만 댓글을 수정할 수 있습니다.");
        }

        comment.setContent(content);
        comment.setUpdatedAt(LocalDateTime.now());
        commentJpaRepository.save(comment);

        return getCommentsByDessert(comment.getDessert());
    }

    @Override
    @Transactional
    public List<Comment> deleteComment(int index, String password) throws IllegalArgumentException {
        List<Comment> currentComments = commentJpaRepository.findAll();
        if (index < 0 || index >= currentComments.size()) {
            throw new IllegalArgumentException("댓글이 존재하지 않습니다.");
        }
        Comment target = currentComments.get(index);
        if (target.getPassword() != null && target.getPassword().equals(password)) {
            commentJpaRepository.delete(target);
            return commentJpaRepository.findAll();
        }
        throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
    }

    @Override
    @Transactional
    public List<Comment> deleteCommentById(Long commentId, Member member, String password) throws IllegalArgumentException {
        Comment comment = commentJpaRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글이 존재하지 않습니다."));

        Dessert dessert = comment.getDessert();

        // 1. 회원 작성 댓글인 경우: 작성자 본인인지 확인
        if (comment.getMember() != null) {
            if (member == null || !comment.getMember().getId().equals(member.getId())) {
                throw new IllegalArgumentException("작성자 본인만 댓글을 삭제할 수 있습니다.");
            }
            commentJpaRepository.delete(comment);
            return getCommentsByDessert(dessert);
        }

        // 2. 비회원(기존 방식) 댓글인 경우: 비밀번호 확인
        if (comment.getPassword() != null && comment.getPassword().equals(password)) {
            commentJpaRepository.delete(comment);
            return getCommentsByDessert(dessert);
        }

        throw new IllegalArgumentException("삭제 권한이 없거나 비밀번호가 일치하지 않습니다.");
    }
}
