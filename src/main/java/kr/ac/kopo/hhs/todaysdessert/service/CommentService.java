package kr.ac.kopo.hhs.todaysdessert.service;

import kr.ac.kopo.hhs.todaysdessert.domain.Comment;
import kr.ac.kopo.hhs.todaysdessert.domain.Dessert;
import kr.ac.kopo.hhs.todaysdessert.domain.Member;

import java.util.List;

public interface CommentService {
    List<Comment> getAllComments();
    List<Comment> getCommentsByDessert(Dessert dessert);
    List<Comment> addComment(String user, String text, String password);
    List<Comment> addComment(Member member, Dessert dessert, String content);
    List<Comment> updateComment(Long commentId, Member member, String content) throws IllegalArgumentException;
    List<Comment> deleteComment(int index, String password) throws IllegalArgumentException;
    List<Comment> deleteCommentById(Long commentId, Member member, String password) throws IllegalArgumentException;
}
