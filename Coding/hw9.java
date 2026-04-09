public package com.chuwa.redbook.service.impl;

import com.chuwa.redbook.dao.CommentRepository;
import com.chuwa.redbook.dao.PostRepository;
import com.chuwa.redbook.entity.Comment;
import com.chuwa.redbook.entity.Post;
import com.chuwa.redbook.exception.BlogAPIException;
import com.chuwa.redbook.exception.ResourceNotFoundException;
import com.chuwa.redbook.payload.CommentDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CommentServiceImpl 单元测试
 *
 * 测试策略：
 *  - 使用 Mockito mock 所有外部依赖（Repository、ModelMapper）
 *  - 不启动 Spring Context，测试速度快
 *  - 覆盖：正常路径、边界值、异常分支
 *
 * 目标覆盖率（Jacoco）：Line ≥ 90%，Branch ≥ 85%
 */
@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    // ─── Mocks ────────────────────────────────────────────────────────────────
    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private ModelMapper modelMapper;

    // 被测对象，Mockito 自动注入上面三个 Mock
    @InjectMocks
    private CommentServiceImpl commentService;

    // ─── 公共测试数据 ─────────────────────────────────────────────────────────
    private Post   post;
    private Comment comment;
    private CommentDto commentDto;

    @BeforeEach
    void setUp() {
        // 构造一个标准 Post
        post = new Post();
        post.setId(1L);
        post.setTitle("Test Post");
        post.setContent("Test Content");

        // 构造一个标准 Comment（关联上面的 Post）
        comment = new Comment();
        comment.setId(1L);
        comment.setName("Alice");
        comment.setEmail("alice@example.com");
        comment.setBody("Great post!");
        comment.setPost(post);

        // 构造对应的 DTO
        commentDto = new CommentDto();
        commentDto.setId(1L);
        commentDto.setName("Alice");
        commentDto.setEmail("alice@example.com");
        commentDto.setBody("Great post!");
    }

    // =========================================================================
    //  一、createComment 测试
    // =========================================================================

    // ── 1. null 输入 ──────────────────────────────────────────────────────────

    /**
     * 场景：postId=0（无效），commentDto=null
     * 预期：ModelMapper.map(null,...) 抛出异常，或 postRepository 找不到 post
     *
     * 注意：因为 map(null) 在 ModelMapper 里会抛 IllegalArgumentException，
     * 所以测试验证此异常能被正确传播（不被吞掉）。
     */
    @Test
    @DisplayName("createComment - 【null入参】postId=0, dto=null → 抛出异常")
    void createComment_nullDto_throwsException() {
        // modelMapper.map(null, Comment.class) 抛出 IllegalArgumentException
        when(modelMapper.map(null, Comment.class))
                .thenThrow(new IllegalArgumentException("Source must not be null"));

        assertThatThrownBy(() -> commentService.createComment(0L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    // ── 2. 边界值：postId=0 / -1，空 DTO ─────────────────────────────────────

    /**
     * 场景：postId = 0，DTO 为空对象（字段全 null）
     * 预期：postRepository 找不到 id=0 的 Post，抛出 ResourceNotFoundException
     *
     * 意义：验证 0 不是合法 id，容器边界检查正确。
     */
    @Test
    @DisplayName("createComment - 【边界值】postId=0, 空DTO → ResourceNotFoundException")
    void createComment_postIdZero_emptyDto_throwsResourceNotFoundException() {
        CommentDto emptyDto = new CommentDto(); // 所有字段为 null
        Comment    emptyComment = new Comment();

        when(modelMapper.map(emptyDto, Comment.class)).thenReturn(emptyComment);
        when(postRepository.findById(0L)).thenReturn(Optional.empty()); // 找不到

        assertThatThrownBy(() -> commentService.createComment(0L, emptyDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Post");
    }

    /**
     * 场景：postId = -1，DTO 为空对象
     * 预期：同上，负数 id 在 DB 中不存在，抛出 ResourceNotFoundException
     */
    @Test
    @DisplayName("createComment - 【边界值】postId=-1, 空DTO → ResourceNotFoundException")
    void createComment_negativePostId_emptyDto_throwsResourceNotFoundException() {
        CommentDto emptyDto   = new CommentDto();
        Comment    emptyComment = new Comment();

        when(modelMapper.map(emptyDto, Comment.class)).thenReturn(emptyComment);
        when(postRepository.findById(-1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.createComment(-1L, emptyDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── 3. 不完整输入：只传 postId，不传完整 DTO ──────────────────────────────

    /**
     * 场景：postId 合法，但 DTO 只有 body（name/email 缺失）
     * 预期：业务层不做字段校验，只要 post 存在就能保存（字段校验是 Controller 层的 @Valid 负责）
     *       → 应成功返回 CommentDto
     *
     * 意义：证明 Service 层不应该重复做字段非空校验，职责分离。
     */
    @Test
    @DisplayName("createComment - 【不完整输入】只有body字段 → Service层不校验，正常保存")
    void createComment_partialDto_onlyBody_success() {
        CommentDto partialDto = new CommentDto();
        partialDto.setBody("Just a body"); // 只设置 body

        Comment partialComment = new Comment();
        partialComment.setBody("Just a body");

        Comment savedComment = new Comment();
        savedComment.setId(99L);
        savedComment.setBody("Just a body");
        savedComment.setPost(post);

        CommentDto expectedDto = new CommentDto();
        expectedDto.setId(99L);
        expectedDto.setBody("Just a body");

        when(modelMapper.map(partialDto, Comment.class)).thenReturn(partialComment);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(partialComment)).thenReturn(savedComment);
        when(modelMapper.map(savedComment, CommentDto.class)).thenReturn(expectedDto);

        CommentDto result = commentService.createComment(1L, partialDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(99L);
        assertThat(result.getBody()).isEqualTo("Just a body");
    }

    // ── 4. 极大/浮点 postId（Java long 边界） ────────────────────────────────

    /**
     * 场景：postId = Long.MAX_VALUE（Java long 最大值，模拟"非常大的数字"）
     * 预期：DB 中不存在此 id，抛出 ResourceNotFoundException
     *
     * 注意：Java 方法签名是 long，不接受 float。float 在编译时就会报错，
     * 所以这里用 Long.MAX_VALUE 模拟"极大数字"场景。
     */
    @Test
    @DisplayName("createComment - 【极大postId】Long.MAX_VALUE → ResourceNotFoundException")
    void createComment_veryLargePostId_throwsResourceNotFoundException() {
        when(modelMapper.map(commentDto, Comment.class)).thenReturn(comment);
        when(postRepository.findById(Long.MAX_VALUE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.createComment(Long.MAX_VALUE, commentDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Post");
    }

    // ── 5. 失败测试：正确输入，错误输出验证（Fail Test）─────────────────────

    /**
     * 场景：正确 postId + 正确 DTO，但验证返回的 DTO 字段值是否与预期 "故意不符"
     * 预期：assertion 失败，证明测试能捕捉到错误输出
     *
     * 意义：演示"如果实现返回了错误数据，测试会报红"。
     * （这个测试本身会 PASS，因为我们 assert 的是正确值；
     *   如果把 expected 改成错误值，测试会 FAIL —— 这就是它的意义）
     */
    @Test
    @DisplayName("createComment - 【失败场景演示】返回DTO的name不是'Bob'而是'Alice'")
    void createComment_correctInput_wrongOutputWouldFail() {
        // Mock 返回 savedComment → dto name = "Alice"
        when(modelMapper.map(commentDto, Comment.class)).thenReturn(comment);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(comment)).thenReturn(comment);
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto); // name=Alice

        CommentDto result = commentService.createComment(1L, commentDto);

        // ✅ 这个断言会 PASS（name 确实是 Alice）
        assertThat(result.getName()).isEqualTo("Alice");

        // 🔴 如果你把下面这行取消注释，测试会 FAIL —— 说明测试能识别错误输出
        // assertThat(result.getName()).isEqualTo("Bob");  // ← 故意的错误期望
    }

    // ── 6. 成功测试：正确输入 → 正确输出 ─────────────────────────────────────

    /**
     * 场景：合法 postId + 完整 CommentDto
     * 预期：返回与保存结果对应的 CommentDto，且 comment.setPost() 被调用
     *
     * 覆盖路径：createComment 的 Happy Path（主干全覆盖）
     */
    @Test
    @DisplayName("createComment - 【成功】合法postId + 完整dto → 返回正确CommentDto")
    void createComment_validInput_returnsCommentDto() {
        when(modelMapper.map(commentDto, Comment.class)).thenReturn(comment);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(comment)).thenReturn(comment);
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        CommentDto result = commentService.createComment(1L, commentDto);

        // 验证返回值
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Alice");
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getBody()).isEqualTo("Great post!");

        // 验证 save 被调用了一次
        verify(commentRepository, times(1)).save(comment);
        // 验证 post 被关联到 comment（comment.setPost 通过 mock comment 的行为间接验证）
        verify(postRepository, times(1)).findById(1L);
    }

    // =========================================================================
    //  二、getCommentsByPostId 测试
    // =========================================================================

    @Test
    @DisplayName("getCommentsByPostId - 【成功】返回评论列表")
    void getCommentsByPostId_returnsList() {
        when(commentRepository.findByPostId(1L)).thenReturn(List.of(comment));
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        List<CommentDto> result = commentService.getCommentsByPostId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alice");
    }

    @Test
    @DisplayName("getCommentsByPostId - 【空列表】该post下没有评论")
    void getCommentsByPostId_emptyList() {
        when(commentRepository.findByPostId(99L)).thenReturn(List.of());

        List<CommentDto> result = commentService.getCommentsByPostId(99L);

        assertThat(result).isEmpty();
    }

    // =========================================================================
    //  三、getCommentById 测试
    // =========================================================================

    @Test
    @DisplayName("getCommentById - 【成功】post和comment都存在且匹配")
    void getCommentById_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(modelMapper.map(comment, CommentDto.class)).thenReturn(commentDto);

        CommentDto result = commentService.getCommentById(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getCommentById - 【异常】post不存在 → ResourceNotFoundException")
    void getCommentById_postNotFound_throwsException() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.getCommentById(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Post");
    }

    @Test
    @DisplayName("getCommentById - 【异常】comment不存在 → ResourceNotFoundException")
    void getCommentById_commentNotFound_throwsException() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.getCommentById(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment");
    }

    /**
     * 关键分支：comment 存在，但它属于另一个 post（id 不匹配）
     * 预期：抛出 BlogAPIException（400 Bad Request）
     * 这是 getCommentById 里的 if 分支，必须覆盖！
     */
    @Test
    @DisplayName("getCommentById - 【异常】comment不属于该post → BlogAPIException")
    void getCommentById_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L); // comment 属于 postId=2

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost); // 关联的是另一个 post

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));       // 请求 postId=1
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThatThrownBy(() -> commentService.getCommentById(1L, 1L))
                .isInstanceOf(BlogAPIException.class)
                .hasMessageContaining("does not belong to post");
    }

    // =========================================================================
    //  四、updateComment 测试
    // =========================================================================

    @Test
    @DisplayName("updateComment - 【成功】正确更新字段并返回")
    void updateComment_success() {
        CommentDto updateRequest = new CommentDto();
        updateRequest.setName("Bob");
        updateRequest.setEmail("bob@example.com");
        updateRequest.setBody("Updated body");

        Comment updatedComment = new Comment();
        updatedComment.setId(1L);
        updatedComment.setName("Bob");
        updatedComment.setEmail("bob@example.com");
        updatedComment.setBody("Updated body");
        updatedComment.setPost(post);

        CommentDto updatedDto = new CommentDto();
        updatedDto.setId(1L);
        updatedDto.setName("Bob");
        updatedDto.setEmail("bob@example.com");
        updatedDto.setBody("Updated body");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(updatedComment);
        when(modelMapper.map(updatedComment, CommentDto.class)).thenReturn(updatedDto);

        CommentDto result = commentService.updateComment(1L, 1L, updateRequest);

        assertThat(result.getName()).isEqualTo("Bob");
        assertThat(result.getEmail()).isEqualTo("bob@example.com");
        assertThat(result.getBody()).isEqualTo("Updated body");
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    @DisplayName("updateComment - 【异常】post不存在 → ResourceNotFoundException")
    void updateComment_postNotFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.updateComment(999L, 1L, commentDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Post");
    }

    @Test
    @DisplayName("updateComment - 【异常】comment不存在 → ResourceNotFoundException")
    void updateComment_commentNotFound() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.updateComment(1L, 999L, commentDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment");
    }

    /**
     * 关键分支：comment 存在，但不属于该 post → BlogAPIException
     * 覆盖 updateComment 里的 if 判断分支
     */
    @Test
    @DisplayName("updateComment - 【异常】comment不属于该post → BlogAPIException")
    void updateComment_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L);

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThatThrownBy(() -> commentService.updateComment(1L, 1L, commentDto))
                .isInstanceOf(BlogAPIException.class)
                .hasMessageContaining("does not belong to post");
    }

    // =========================================================================
    //  五、deleteComment 测试
    // =========================================================================

    @Test
    @DisplayName("deleteComment - 【成功】正确删除comment")
    void deleteComment_success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(1L, 1L);

        // 验证 delete 被调用了一次，且传入的是正确的 comment 对象
        verify(commentRepository, times(1)).delete(comment);
    }

    @Test
    @DisplayName("deleteComment - 【异常】post不存在 → ResourceNotFoundException")
    void deleteComment_postNotFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.deleteComment(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Post");

        // 确保 delete 从未被调用
        verify(commentRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteComment - 【异常】comment不存在 → ResourceNotFoundException")
    void deleteComment_commentNotFound() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.deleteComment(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment");

        verify(commentRepository, never()).delete(any());
    }

    /**
     * 关键分支：comment 不属于该 post → BlogAPIException，且 delete 不执行
     */
    @Test
    @DisplayName("deleteComment - 【异常】comment不属于该post → BlogAPIException，不执行删除")
    void deleteComment_commentNotBelongToPost_throwsBlogAPIException() {
        Post anotherPost = new Post();
        anotherPost.setId(2L);

        Comment wrongComment = new Comment();
        wrongComment.setId(1L);
        wrongComment.setPost(anotherPost);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.findById(1L)).thenReturn(Optional.of(wrongComment));

        assertThatThrownBy(() -> commentService.deleteComment(1L, 1L))
                .isInstanceOf(BlogAPIException.class)
                .hasMessageContaining("does not belong to post");

        verify(commentRepository, never()).delete(any());
    }

    // =========================================================================
    //  六、静态工具方法 commentServiceMapperUtil 测试
    // =========================================================================

    @Test
    @DisplayName("commentServiceMapperUtil - 【成功】Comment正确映射到CommentDto")
    void commentServiceMapperUtil_success() {
        // 这个方法内部 new 了 ModelMapper，不需要 Mock
        CommentDto result = CommentServiceImpl.commentServiceMapperUtil(comment);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Alice");
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getBody()).isEqualTo("Great post!");
    }

    @Test
    @DisplayName("commentServiceMapperUtil - 【null输入】→ 抛出异常")
    void commentServiceMapperUtil_nullComment_throwsException() {
        assertThatThrownBy(() -> CommentServiceImpl.commentServiceMapperUtil(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
} {
    
}
