package com.example.redditvault.redditPost;

import com.example.redditvault.subreddit.Subreddit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RedditPostServiceTests {
    @Mock
    private RedditPostRepository redditPostRepository;
    //When using Mockito Use @InjectMocks to inject Mocked beans to following class
    @InjectMocks
    private RedditPostService redditPostService;

    @Test
    void getAllPosts() {
        Subreddit subreddit = new Subreddit("subreddit1");
        RedditPost post1 = new RedditPost("1", "test33", "title1", "url1", subreddit, "test33");
        RedditPost post2 = new RedditPost("2", "test33", "title1", "url1", subreddit, "test33");
        given(redditPostRepository.findAll()).willReturn(List.of(post1, post2));
        List<RedditPost> postList = redditPostService.getPosts();
        assertThat(postList).isNotNull();
        assertThat(postList.size()).isEqualTo(2);
        assertThat(postList).containsExactly(post1, post2);
        verify(redditPostRepository).findAll(); // Optional but recommended
    }

    @Test
    void userCanQueryOnlyItsOwnPost(){
        Subreddit subreddit = new Subreddit("subreddit1");
        RedditPost post1 = new RedditPost("1", "author1", "title1", "url1", subreddit, "test33");
        RedditPost post2 = new RedditPost("2", "author2", "title1", "url1", subreddit, "test44");
        given(redditPostRepository.findPostsByRedditUsername("test33"))
                .willReturn(List.of(Optional.of(post1), Optional.of(post2))); //This means the mocked repository will return a list containing:
                                                                                // Optional.of(post1) Optional.of(post2)
        List<Optional<RedditPost>> postList = redditPostService.getUserPosts("test33");
        assertThat(postList).isNotNull();
        assertThat(postList.size()).isEqualTo(1);
        assertThat(postList).containsExactly(Optional.of(post1));
    }
}
