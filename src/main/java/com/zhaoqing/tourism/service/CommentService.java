package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.AttractionComment;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.messaging.MessageBus;
import com.zhaoqing.tourism.repository.AttractionCommentRepository;
import com.zhaoqing.tourism.repository.AttractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final AttractionCommentRepository commentRepository;
    private final AttractionRepository attractionRepository;
    private final MessageBus messageBus;

    public CommentService(AttractionCommentRepository commentRepository,
                          AttractionRepository attractionRepository,
                          MessageBus messageBus) {
        this.commentRepository = commentRepository;
        this.attractionRepository = attractionRepository;
        this.messageBus = messageBus;
    }

    @Transactional(readOnly = true)
    public List<AttractionComment> listApproved(Long attractionId) {
        return commentRepository.findByAttractionIdAndStatusOrderByCreatedAtDesc(attractionId, "APPROVED");
    }

    @Transactional(readOnly = true)
    public List<AttractionComment> listByStatus(String status) {
        return commentRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public List<AttractionComment> listByUser(Long userId) {
        return commentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public AttractionComment publish(Long attractionId, SysUser user, String content, Integer rating) {
        if (content == null || content.isBlank() || content.length() > 1000) {
            throw new IllegalArgumentException("评论内容不能为空且不超过 1000 字");
        }
        Attraction spot = attractionRepository.findById(attractionId)
                .orElseThrow(() -> new IllegalArgumentException("景点不存在"));
        AttractionComment comment = new AttractionComment();
        comment.setAttractionId(attractionId);
        comment.setUser(user);
        comment.setContent(content.trim());
        comment.setRating(rating == null || rating < 1 || rating > 5 ? 5 : rating);
        comment.setStatus("PENDING");
        comment = commentRepository.save(comment);

        messageBus.publish("comment.created", String.format(
                "{\"userId\":%d,\"spotName\":\"%s\",\"commentId\":%d}", user.getId(), spot.getName(), comment.getId()));
        return comment;
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        AttractionComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
        comment.setStatus(status);
        commentRepository.save(comment);
    }

    @Transactional
    public void delete(Long id) {
        commentRepository.deleteById(id);
    }
}
