package com.doureview.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.modules.content.dto.MovieUpsertDTO;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.content.service.MovieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Order(2)
public class DemoMovieInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoMovieInitializer.class);
    private static final int NOT_DELETED = 0;

    private final MovieMapper movieMapper;
    private final MovieService movieService;

    public DemoMovieInitializer(MovieMapper movieMapper, MovieService movieService) {
        this.movieMapper = movieMapper;
        this.movieService = movieService;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Long count = movieMapper.selectCount(new LambdaQueryWrapper<Movie>().eq(Movie::getIsDeleted, NOT_DELETED));
            if (count != null && count > 0) {
                return;
            }
            for (DemoMovie movie : demoMovies()) {
                movieService.createMovie(toDto(movie));
            }
        } catch (Exception ex) {
            log.warn("Demo movies were not initialized. Please ensure database schema is ready: {}", ex.getMessage());
        }
    }

    private MovieUpsertDTO toDto(DemoMovie movie) {
        MovieUpsertDTO dto = new MovieUpsertDTO();
        dto.setTitle(movie.title());
        dto.setSummary(movie.summary());
        dto.setReleaseDate(movie.releaseDate());
        dto.setDurationMinutes(movie.durationMinutes());
        dto.setScore(movie.score());
        dto.setStatus(1);
        dto.setCategories(movie.categories());
        dto.setTags(movie.tags());
        dto.setDirectors(movie.directors());
        dto.setActors(movie.actors());
        return dto;
    }

    private List<DemoMovie> demoMovies() {
        return List.of(
                new DemoMovie(
                        "星际穿越",
                        "一支探索队穿越虫洞寻找人类新家园，也在时间与亲情之间完成一次漫长回望。",
                        LocalDate.of(2014, 11, 7),
                        169,
                        9.4,
                        List.of("科幻", "剧情"),
                        List.of("太空", "亲情", "时间"),
                        List.of("克里斯托弗·诺兰"),
                        List.of("马修·麦康纳", "安妮·海瑟薇")
                ),
                new DemoMovie(
                        "千与千寻",
                        "少女误入神灵世界，在陌生秩序中找回名字、勇气和回家的路。",
                        LocalDate.of(2001, 7, 20),
                        125,
                        9.3,
                        List.of("动画", "奇幻"),
                        List.of("成长", "治愈", "宫崎骏"),
                        List.of("宫崎骏"),
                        List.of("柊瑠美", "入野自由")
                ),
                new DemoMovie(
                        "寄生虫",
                        "两个家庭在阶层缝隙里短暂相遇，黑色幽默逐步滑向无法回避的现实。",
                        LocalDate.of(2019, 5, 30),
                        132,
                        8.8,
                        List.of("剧情", "悬疑"),
                        List.of("阶层", "黑色幽默", "韩国电影"),
                        List.of("奉俊昊"),
                        List.of("宋康昊", "崔宇植")
                ),
                new DemoMovie(
                        "爱乐之城",
                        "爵士乐手与演员在洛杉矶追逐梦想，爱情与选择被谱成一场明亮又遗憾的歌舞。",
                        LocalDate.of(2016, 12, 9),
                        128,
                        8.4,
                        List.of("爱情", "歌舞"),
                        List.of("梦想", "音乐", "洛杉矶"),
                        List.of("达米恩·查泽雷"),
                        List.of("瑞恩·高斯林", "艾玛·斯通")
                )
        );
    }

    private record DemoMovie(String title,
                             String summary,
                             LocalDate releaseDate,
                             Integer durationMinutes,
                             Double score,
                             List<String> categories,
                             List<String> tags,
                             List<String> directors,
                             List<String> actors) {
    }
}
