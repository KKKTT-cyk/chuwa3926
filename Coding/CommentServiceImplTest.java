package com.chuwa.redbook.service.impl;

import com.chuwa.redbook.dao.CommentRepository;
import com.chuwa.redbook.dao.PostRepository;
import com.chuwa.redbook.entity.Comment;
import com.chuwa.redbook.entity.Post;
import com.chuwa.redbook.exception.BlogAPIException;
import com.chuwa.redbook.exception.ResourceNotFoundException;
import com.chuwa.redbook.payload.CommentDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Post post;
    private Comment comment;
    private CommentDto commentDto;

    @BeforeEach
    void setUp() {
        post = new Post();
        post.setId(1L);
        post.setTitle("Test Post");

        comment = new Comment();
        comment.setId(1L);
        comment.setName("Alice");
        comment.setEmail("alice@test.com");
        comment.setBody("Hello!");
        comment.setPost(post);

        commentDto = new CommentDto();
        commentDto.setId(1L);
        commentDto.setName("Alice");
        commentDto.setEmail("alice@test.com");
        commentDto.setBody("Hello!");
    }

    @Test
    void createComment_success() {
        when(modelMapper.map(commentDto, Comment.class)).thenReturn(comment);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(comment)).thenReturn(comment);
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        CommentDto result = commentService.createComment(1L, commentDto);

        assertNotNull(result);
        assertEquals("Alice", result.getName());
        assertEquals("alice@test.com", result.getEmail());
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    void createComment_postNotFound_throwsException() {
        when(modelMapper.map(commentDto, Comment.class)).thenReturn(comment);
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> commentService.createComment(99L, commentDto));
    }

    @Test
    void getCommentsByPostId_success() {
        when(commentRepository.findByPostId(1L)).thenReturn(List.of(comment));
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        List<CommentDto> result = commentService.getCommentsByPostId(1L);

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getName());
    }

    @Test
    void getCommentById_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        CommentDto result = commentService.getCommentById(1L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getCommentById_postNotFound_throwsException() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> commentService.getCommentById(99L, 1L));
    }

    @Test
    void getCommentById_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L);

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThrows(BlogAPIException.class,
                () -> commentService.getCommentById(1L, 1L));
    }

    @Test
    void updateComment_success() {
        CommentDto updateRequest = new CommentDto();
        updateRequest.setName("Bob");
        updateRequest.setEmail("bob@test.com");
        updateRequest.setBody("Updated!");

        Comment updatedComment = new Comment();
        updatedComment.setId(1L);
        updatedComment.setName("Bob");
        updatedComment.setEmail("bob@test.com");
        updatedComment.setBody("Updated!");
        updatedComment.setPost(post);

        CommentDto updatedDto = new CommentDto();
        updatedDto.setId(1L);
        updatedDto.setName("Bob");
        updatedDto.setEmail("bob@test.com");
        updatedDto.setBody("Updated!");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(updatedComment);
        when(modelMapper.map(updatedComment, CommentDto.class)).thenReturn(updatedDto);

        CommentDto result = commentService.updateComment(1L, 1L, updateRequest);

        assertEquals("Bob", result.getName());
        assertEquals("Updated!", result.getBody());
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    void updateComment_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L);

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThrows(BlogAPIException.class,
                () -> commentService.updateComment(1L, 1L, commentDto));
    }

    @Test
    void deleteComment_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(1L, 1L);

        verify(commentRepository, times(1)).delete(comment);
    }

    @Test
    void deleteComment_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L);

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThrows(BlogAPIException.class,
                () -> commentService.deleteComment(1L, 1L));

        verify(commentRepository, never()).delete(any());
    }
}
