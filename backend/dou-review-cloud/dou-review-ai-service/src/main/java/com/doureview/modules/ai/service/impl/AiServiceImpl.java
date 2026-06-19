package com.doureview.modules.ai.service.impl;

import com.doureview.common.util.SecurityUtil;
import com.doureview.modules.ai.dto.ModerationSummaryRequest;
import com.doureview.modules.ai.dto.MovieAdviceRequest;
import com.doureview.modules.ai.dto.MovieInsightRequest;
import com.doureview.modules.ai.dto.ReviewAssistRequest;
import com.doureview.modules.ai.service.AiService;
import com.doureview.modules.ai.vo.AiUsageVO;
import com.doureview.modules.ai.vo.ModerationSummaryVO;
import com.doureview.modules.ai.vo.MovieAdviceItemVO;
import com.doureview.modules.ai.vo.MovieAdviceVO;
import com.doureview.modules.ai.vo.MovieInsightVO;
import com.doureview.modules.ai.vo.ReviewAssistVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiServiceImpl implements AiService {

    private static final String MOVIE_ADVICE = "MOVIE_ADVICE";
    private static final String MOVIE_INSIGHT = "MOVIE_INSIGHT";
    private static final String REVIEW_ASSIST = "REVIEW_ASSIST";
    private static final String MODERATION_SUMMARY = "MODERATION_SUMMARY";

    private final AiContextRepository contextRepository;
    private final AiLogRepository logRepository;
    private final DeepSeekClient deepSeekClient;
    private final ObjectMapper objectMapper;

    public AiServiceImpl(AiContextRepository contextRepository,
                         AiLogRepository logRepository,
                         DeepSeekClient deepSeekClient,
                         ObjectMapper objectMapper) {
        this.contextRepository = contextRepository;
        this.logRepository = logRepository;
        this.deepSeekClient = deepSeekClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public MovieAdviceVO movieAdvice(MovieAdviceRequest request) {
        Long userId = SecurityUtil.currentUserId();
        String roleCode = SecurityUtil.currentRoleCode();
        List<AiContextRepository.MovieBrief> candidates = contextRepository.queryCandidateMovies(request.getKeywords(), request.getGenres());
        String inputSummary = "mood=%s, genres=%s, keywords=%s".formatted(safe(request.getMood()), request.getGenres(), safe(request.getKeywords()));
        Instant startedAt = Instant.now();
        try {
            if (!deepSeekClient.available()) {
                MovieAdviceVO fallback = fallbackMovieAdvice(candidates, false);
                log(userId, roleCode, MOVIE_ADVICE, inputSummary, fallback.summary(), "DEGRADED", startedAt, "DeepSeek API key is not configured");
                return fallback;
            }
            String content = deepSeekClient.completeJson(movieAdviceSystemPrompt(), movieAdviceUserPrompt(request, candidates));
            MovieAdviceVO vo = parseMovieAdvice(content, candidates);
            log(userId, roleCode, MOVIE_ADVICE, inputSummary, vo.summary(), "SUCCESS", startedAt, null);
            return vo;
        } catch (Exception ex) {
            MovieAdviceVO fallback = fallbackMovieAdvice(candidates, false);
            log(userId, roleCode, MOVIE_ADVICE, inputSummary, fallback.summary(), "FAILED", startedAt, ex.getMessage());
            return fallback;
        }
    }

    @Override
    public MovieInsightVO movieInsight(MovieInsightRequest request) {
        Long userId = SecurityUtil.currentUserId();
        String roleCode = SecurityUtil.currentRoleCode();
        AiContextRepository.MovieBrief movie = contextRepository.requireMovie(request.getMovieId());
        List<AiContextRepository.ReviewSnippet> reviews = contextRepository.queryPublishedReviewSnippets(movie.id());
        String inputSummary = "movie=%s, focus=%s".formatted(movie.title(), safe(request.getFocus()));
        Instant startedAt = Instant.now();
        try {
            if (!deepSeekClient.available()) {
                MovieInsightVO fallback = fallbackMovieInsight(movie, reviews, false);
                log(userId, roleCode, MOVIE_INSIGHT, inputSummary, fallback.summary(), "DEGRADED", startedAt, "DeepSeek API key is not configured");
                return fallback;
            }
            String content = deepSeekClient.completeJson(movieInsightSystemPrompt(), movieInsightUserPrompt(movie, reviews, request));
            MovieInsightVO vo = parseMovieInsight(content, movie, reviews);
            log(userId, roleCode, MOVIE_INSIGHT, inputSummary, vo.summary(), "SUCCESS", startedAt, null);
            return vo;
        } catch (Exception ex) {
            MovieInsightVO fallback = fallbackMovieInsight(movie, reviews, false);
            log(userId, roleCode, MOVIE_INSIGHT, inputSummary, fallback.summary(), "FAILED", startedAt, ex.getMessage());
            return fallback;
        }
    }

    @Override
    public ReviewAssistVO reviewAssist(ReviewAssistRequest request) {
        Long userId = SecurityUtil.currentUserId();
        String roleCode = SecurityUtil.currentRoleCode();
        AiContextRepository.MovieBrief movie = contextRepository.requireMovie(request.getMovieId());
        String inputSummary = "movie=%s, rating=%s, assistType=%s".formatted(movie.title(), request.getRating(), safe(request.getAssistType()));
        Instant startedAt = Instant.now();
        try {
            if (!deepSeekClient.available()) {
                ReviewAssistVO fallback = fallbackReviewAssist(movie, request, false);
                log(userId, roleCode, REVIEW_ASSIST, inputSummary, fallback.polishedContent(), "DEGRADED", startedAt, "DeepSeek API key is not configured");
                return fallback;
            }
            String content = deepSeekClient.completeJson(reviewAssistSystemPrompt(), reviewAssistUserPrompt(movie, request));
            ReviewAssistVO vo = parseReviewAssist(content);
            log(userId, roleCode, REVIEW_ASSIST, inputSummary, vo.polishedContent(), "SUCCESS", startedAt, null);
            return vo;
        } catch (Exception ex) {
            ReviewAssistVO fallback = fallbackReviewAssist(movie, request, false);
            log(userId, roleCode, REVIEW_ASSIST, inputSummary, fallback.polishedContent(), "FAILED", startedAt, ex.getMessage());
            return fallback;
        }
    }

    @Override
    public ModerationSummaryVO moderationSummary(ModerationSummaryRequest request) {
        Long userId = SecurityUtil.currentUserId();
        String roleCode = SecurityUtil.currentRoleCode();
        AiContextRepository.ReportContext report = request.getReportId() == null ? null : contextRepository.queryReport(request.getReportId());
        Long reviewId = request.getReviewId() != null ? request.getReviewId()
                : report != null && "REVIEW".equalsIgnoreCase(report.targetType()) ? report.targetId() : null;
        AiContextRepository.ReviewContext review = reviewId == null ? null : contextRepository.queryReview(reviewId);
        String inputSummary = "reviewId=%s, reportId=%s".formatted(request.getReviewId(), request.getReportId());
        Instant startedAt = Instant.now();
        try {
            if (!deepSeekClient.available()) {
                ModerationSummaryVO fallback = fallbackModeration(review, report, false);
                log(userId, roleCode, MODERATION_SUMMARY, inputSummary, fallback.summary(), "DEGRADED", startedAt, "DeepSeek API key is not configured");
                return fallback;
            }
            String content = deepSeekClient.completeJson(moderationSystemPrompt(), moderationUserPrompt(review, report));
            ModerationSummaryVO vo = parseModeration(content);
            log(userId, roleCode, MODERATION_SUMMARY, inputSummary, vo.summary(), "SUCCESS", startedAt, null);
            return vo;
        } catch (Exception ex) {
            ModerationSummaryVO fallback = fallbackModeration(review, report, false);
            log(userId, roleCode, MODERATION_SUMMARY, inputSummary, fallback.summary(), "FAILED", startedAt, ex.getMessage());
            return fallback;
        }
    }

    @Override
    public AiUsageVO usage() {
        return logRepository.usageToday();
    }

    private MovieAdviceVO parseMovieAdvice(String content, List<AiContextRepository.MovieBrief> candidates) throws Exception {
        JsonNode root = objectMapper.readTree(content);
        List<MovieAdviceItemVO> items = new ArrayList<>();
        JsonNode recommendations = root.path("recommendations");
        if (recommendations.isArray()) {
            for (JsonNode node : recommendations) {
                items.add(new MovieAdviceItemVO(
                        node.path("movieId").isNumber() ? node.path("movieId").asLong() : null,
                        text(node, "title"),
                        text(node, "reason"),
                        text(node, "fit"),
                        text(node, "confidence")
                ));
            }
        }
        if (items.isEmpty()) {
            return fallbackMovieAdvice(candidates, true);
        }
        return new MovieAdviceVO(true, deepSeekClient.provider(), deepSeekClient.model(), text(root, "summary"), items, stringList(root.path("viewingTips")));
    }

    private MovieInsightVO parseMovieInsight(String content,
                                             AiContextRepository.MovieBrief movie,
                                             List<AiContextRepository.ReviewSnippet> reviews) throws Exception {
        JsonNode root = objectMapper.readTree(content);
        List<String> themes = stringList(root.path("themes"));
        List<String> reviewAngles = stringList(root.path("reviewAngles"));
        List<String> watchTips = stringList(root.path("watchTips"));
        if (themes.isEmpty() && reviewAngles.isEmpty() && watchTips.isEmpty()) {
            return fallbackMovieInsight(movie, reviews, true);
        }
        return new MovieInsightVO(
                true,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                text(root, "summary"),
                themes,
                reviewAngles,
                watchTips,
                text(root, "spoilerWarning")
        );
    }

    private ReviewAssistVO parseReviewAssist(String content) throws Exception {
        JsonNode root = objectMapper.readTree(content);
        return new ReviewAssistVO(
                true,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                stringList(root.path("titleSuggestions")),
                stringList(root.path("outline")),
                text(root, "polishedContent"),
                stringList(root.path("riskTips"))
        );
    }

    private ModerationSummaryVO parseModeration(String content) throws Exception {
        JsonNode root = objectMapper.readTree(content);
        return new ModerationSummaryVO(
                true,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                text(root, "summary"),
                text(root, "riskLevel"),
                stringList(root.path("riskReasons")),
                text(root, "suggestedAction"),
                text(root, "adminNote")
        );
    }

    private MovieAdviceVO fallbackMovieAdvice(List<AiContextRepository.MovieBrief> candidates, boolean available) {
        List<MovieAdviceItemVO> items = candidates.stream()
                .limit(3)
                .map(movie -> new MovieAdviceItemVO(
                        movie.id(),
                        movie.title(),
                        "根据评分、类型和现有内容热度生成的本地推荐。",
                        taxonomy(movie),
                        "medium"
                ))
                .toList();
        return new MovieAdviceVO(
                available,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                available ? "智能生成返回内容不完整，已用候选电影补齐推荐。" : "智能生成响应较慢，已展示基于站内数据的备选推荐。",
                items,
                List.of("可继续调整类型和关键词缩小范围。", "普通搜索和推荐仍然可以正常使用。")
        );
    }

    private MovieInsightVO fallbackMovieInsight(AiContextRepository.MovieBrief movie,
                                                List<AiContextRepository.ReviewSnippet> reviews,
                                                boolean available) {
        List<String> taxonomy = new ArrayList<>();
        taxonomy.addAll(movie.categories());
        taxonomy.addAll(movie.tags());
        List<String> themes = taxonomy.stream()
                .filter(StringUtils::hasText)
                .distinct()
                .limit(4)
                .map(name -> "从“" + name + "”观察影片的类型表达和情绪走向。")
                .collect(Collectors.toCollection(ArrayList::new));
        if (themes.isEmpty()) {
            themes.add("从人物选择、叙事节奏和情绪转折观察影片。");
            themes.add("结合评分和简介判断影片的核心看点。");
        }
        List<String> reviewAngles = new ArrayList<>();
        reviewAngles.add("选择一个具体镜头，说明它如何改变你对角色或主题的理解。");
        reviewAngles.add("比较影片前后段的情绪变化，写清楚它带来的观感差异。");
        if (!reviews.isEmpty()) {
            reviewAngles.add("结合近期影评里的高频反馈，说明你赞同或不赞同的理由。");
        }
        return new MovieInsightVO(
                available,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                available ? "智能生成返回内容不完整，已用电影资料和站内影评补齐解读。" : "智能生成响应较慢，已生成基于电影资料和站内影评的站内解读。",
                themes,
                reviewAngles,
                List.of("先看人物关系和情绪转折，再判断影片是否符合你的观影预期。", "写影评时尽量用具体片段支撑观点。"),
                "当前解读不主动展开关键结局；如果影评涉及反转或结尾，请发布时勾选剧透。"
        );
    }

    private ReviewAssistVO fallbackReviewAssist(AiContextRepository.MovieBrief movie, ReviewAssistRequest request, boolean available) {
        String draft = StringUtils.hasText(request.getDraftContent()) ? request.getDraftContent().trim() : "可以从一个具体镜头、人物选择和观后感受开始写。";
        return new ReviewAssistVO(
                available,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                List.of(movie.title() + "：一次值得回看的观影体验", "从细节看《" + movie.title() + "》的情绪表达"),
                List.of("先说明整体评价", "选一个具体镜头展开", "解释它如何影响你对角色或主题的理解", "最后给出推荐人群"),
                draft,
                List.of("请确认是否包含关键剧情反转。", "提交前建议补充更具体的电影细节。")
        );
    }

    private ModerationSummaryVO fallbackModeration(AiContextRepository.ReviewContext review,
                                                   AiContextRepository.ReportContext report,
                                                   boolean available) {
        String summary = review == null ? "未找到可分析的影评内容。" : "本地摘要：影评来自《%s》，评分 %s，当前状态 %s。".formatted(review.movieTitle(), review.rating(), review.status());
        List<String> reasons = new ArrayList<>();
        if (review != null && review.spoiler()) {
            reasons.add("该影评已标记为包含剧透。");
        }
        if (report != null && StringUtils.hasText(report.reason())) {
            reasons.add("举报原因：" + report.reason());
        }
        if (reasons.isEmpty()) {
            reasons.add("未发现明确自动化风险，需要人工复核。");
        }
        return new ModerationSummaryVO(
                available,
                deepSeekClient.provider(),
                deepSeekClient.model(),
                summary,
                "MEDIUM",
                reasons,
                "人工复核",
                available ? "智能摘要返回内容不完整，已回退为本地摘要。" : "智能摘要响应较慢，管理员仍可直接通过现有审核按钮处理。"
        );
    }

    private String movieAdviceSystemPrompt() {
        return """
                你是一个克制、专业的电影社区 AI 选片顾问。只从用户提供的候选电影里推荐，不要编造不存在的电影。
                返回严格 JSON：summary:string, recommendations:[{movieId:number,title:string,reason:string,fit:string,confidence:string}], viewingTips:string[]。
                中文输出，理由要具体、短、可用于产品卡片。
                """;
    }

    private String movieAdviceUserPrompt(MovieAdviceRequest request, List<AiContextRepository.MovieBrief> candidates) {
        return """
                用户需求：
                心情：%s
                类型偏好：%s
                关键词：%s
                时长偏好：%s
                观看对象：%s

                候选电影：
                %s
                """.formatted(
                safe(request.getMood()),
                request.getGenres(),
                safe(request.getKeywords()),
                safe(request.getDurationPreference()),
                safe(request.getAudience()),
                candidates.stream().map(this::movieLine).collect(Collectors.joining("\n"))
        );
    }

    private String movieInsightSystemPrompt() {
        return """
                你是电影社区的 AI 影片解读助手。只基于用户提供的电影资料和站内影评摘要分析，不编造剧情细节。
                返回严格 JSON：summary:string, themes:string[], reviewAngles:string[], watchTips:string[], spoilerWarning:string。
                中文输出，避免剧透关键结局。themes、reviewAngles、watchTips 每组 2 到 4 条，短而具体。
                """;
    }

    private String movieInsightUserPrompt(AiContextRepository.MovieBrief movie,
                                          List<AiContextRepository.ReviewSnippet> reviews,
                                          MovieInsightRequest request) {
        return """
                解读重点：%s

                电影资料：
                %s

                近期已发布影评：
                %s
                """.formatted(
                safe(request.getFocus()),
                movieLine(movie),
                reviews.isEmpty() ? "暂无站内影评" : reviews.stream().map(this::reviewLine).collect(Collectors.joining("\n"))
        );
    }

    private String reviewAssistSystemPrompt() {
        return """
                你是电影社区的 AI 影评编辑助手。你的目标是帮助用户表达更清楚，但不能代替用户捏造观影体验。
                返回严格 JSON：titleSuggestions:string[], outline:string[], polishedContent:string, riskTips:string[]。
                保持中文，语气高级、克制、自然，避免营销腔。
                """;
    }

    private String reviewAssistUserPrompt(AiContextRepository.MovieBrief movie, ReviewAssistRequest request) {
        return """
                电影：%s
                类型和标签：%s
                简介：%s
                用户评分：%s
                辅助类型：%s
                用户草稿：%s
                """.formatted(movie.title(), taxonomy(movie), safe(movie.summary()), request.getRating(), safe(request.getAssistType()), safe(request.getDraftContent()));
    }

    private String moderationSystemPrompt() {
        return """
                你是内容审核辅助系统。只做摘要和风险提示，不做最终处罚决定。
                返回严格 JSON：summary:string, riskLevel:string, riskReasons:string[], suggestedAction:string, adminNote:string。
                riskLevel 只能是 LOW、MEDIUM、HIGH。suggestedAction 用“通过”“驳回”“人工复核”之一。
                """;
    }

    private String moderationUserPrompt(AiContextRepository.ReviewContext review, AiContextRepository.ReportContext report) {
        return """
                影评上下文：
                %s

                举报上下文：
                %s
                """.formatted(review == null ? "无" : review, report == null ? "无" : report);
    }

    private String movieLine(AiContextRepository.MovieBrief movie) {
        return "movieId=%s, title=%s, score=%s, duration=%s, taxonomy=%s, summary=%s"
                .formatted(movie.id(), movie.title(), movie.score(), movie.durationMinutes(), taxonomy(movie), safe(movie.summary()));
    }

    private String reviewLine(AiContextRepository.ReviewSnippet review) {
        return "reviewId=%s, rating=%s, spoiler=%s, content=%s"
                .formatted(review.reviewId(), review.rating(), review.spoiler(), safe(review.content()));
    }

    private String taxonomy(AiContextRepository.MovieBrief movie) {
        List<String> rows = new ArrayList<>();
        rows.addAll(movie.categories());
        rows.addAll(movie.tags());
        return rows.isEmpty() ? "未分类" : String.join(" / ", rows);
    }

    private List<String> stringList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        List<String> rows = new ArrayList<>();
        for (JsonNode item : node) {
            if (StringUtils.hasText(item.asText())) {
                rows.add(item.asText());
            }
        }
        return rows;
    }

    private String text(JsonNode root, String field) {
        String value = root.path(field).asText("");
        return StringUtils.hasText(value) ? value : "";
    }

    private String safe(String value) {
        return StringUtils.hasText(value) ? value.trim() : "未填写";
    }

    private void log(Long userId, String roleCode, String scenario, String input, String output, String status, Instant startedAt, String error) {
        long latencyMs = Duration.between(startedAt, Instant.now()).toMillis();
        logRepository.save(userId, roleCode, scenario, input, output, status, latencyMs, error);
    }
}
