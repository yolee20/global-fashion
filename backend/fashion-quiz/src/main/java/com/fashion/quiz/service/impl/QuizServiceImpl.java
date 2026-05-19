package com.fashion.quiz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fashion.common.exception.BusinessException;
import com.fashion.quiz.dto.request.CompleteQuizRequest;
import com.fashion.quiz.dto.request.StartQuizRequest;
import com.fashion.quiz.dto.request.SubmitAnswerRequest;
import com.fashion.quiz.dto.response.*;
import com.fashion.quiz.entity.QuizAnswer;
import com.fashion.quiz.entity.QuizResult;
import com.fashion.quiz.mapper.QuizAnswerMapper;
import com.fashion.quiz.mapper.QuizResultMapper;
import com.fashion.quiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Quiz服务实现类
 * 实现Quiz流程的核心业务逻辑
 *
 * @author Fashion Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizResultMapper quizResultMapper;
    private final QuizAnswerMapper quizAnswerMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String QUIZ_CACHE_KEY = "quiz:cache:";
    private static final String QUIZ_QUESTIONS_KEY = "quiz:questions:";

    @Override
    @Transactional
    public StartQuizResponse startQuiz(Long userId, StartQuizRequest request) {
        // 检查是否有进行中的Quiz
        QuizResult existingResult = getInProgressQuiz(userId, request.getQuizType());
        if (existingResult != null) {
            return buildStartQuizResponse(existingResult);
        }

        // 创建新的Quiz结果记录
        QuizResult quizResult = new QuizResult();
        quizResult.setUserId(userId);
        quizResult.setQuizType(request.getQuizType());
        quizResult.setStep(1);
        quizResult.setStatus("in_progress");
        quizResult.setCreateTime(LocalDateTime.now());
        quizResult.setUpdateTime(LocalDateTime.now());
        quizResult.setIsDelete(0);

        quizResultMapper.insert(quizResult);
        log.info("创建新Quiz: userId={}, quizType={}, quizResultId={}",
                userId, request.getQuizType(), quizResult.getId());

        return buildStartQuizResponse(quizResult);
    }

    @Override
    @Transactional
    public QuizResultResponse submitAnswer(Long userId, SubmitAnswerRequest request) {
        // 查询Quiz结果
        QuizResult quizResult = quizResultMapper.selectById(request.getQuizResultId());
        if (quizResult == null) {
            throw new BusinessException(404, "Quiz结果不存在");
        }

        // 验证用户权限
        if (!quizResult.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问此Quiz");
        }

        // 保存答案
        QuizAnswer answer = new QuizAnswer();
        answer.setQuizResultId(request.getQuizResultId());
        answer.setUserId(userId);
        answer.setQuestionId(request.getQuestionId());
        answer.setAnswer(request.getAnswer());
        answer.setAnswerType(request.getAnswerType() != null ? request.getAnswerType() : "single");
        answer.setCreateTime(LocalDateTime.now());
        quizAnswerMapper.insert(answer);

        // 更新Quiz步骤
        quizResult.setStep(request.getStep() + 1);
        quizResult.setUpdateTime(LocalDateTime.now());

        // 更新答案列表
        updateQuizAnswers(quizResult, request.getQuestionId(), request.getAnswer());

        quizResultMapper.updateById(quizResult);
        log.info("提交Quiz答案: userId={}, quizResultId={}, step={}, questionId={}",
                userId, request.getQuizResultId(), request.getStep(), request.getQuestionId());

        return buildQuizResultResponse(quizResult);
    }

    @Override
    @Transactional
    public QuizResultResponse completeQuiz(Long userId, CompleteQuizRequest request) {
        // 查询Quiz结果
        QuizResult quizResult = quizResultMapper.selectById(request.getQuizResultId());
        if (quizResult == null) {
            throw new BusinessException(404, "Quiz结果不存在");
        }

        // 验证用户权限
        if (!quizResult.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问此Quiz");
        }

        // 生成分析结果
        Map<String, Object> result = generateAnalysisResult(quizResult);

        // 更新Quiz状态
        quizResult.setStatus("completed");
        quizResult.setResult(toJson(result));
        quizResult.setCompletedTime(LocalDateTime.now());
        quizResult.setUpdateTime(LocalDateTime.now());

        quizResultMapper.updateById(quizResult);
        log.info("完成Quiz: userId={}, quizResultId={}, quizType={}",
                userId, request.getQuizResultId(), quizResult.getQuizType());

        return buildQuizResultResponse(quizResult);
    }

    @Override
    public QuizResultResponse getQuizResult(Long userId, Long quizResultId) {
        QuizResult quizResult = quizResultMapper.selectById(quizResultId);
        if (quizResult == null) {
            throw new BusinessException(404, "Quiz结果不存在");
        }

        if (!quizResult.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问此Quiz");
        }

        return buildQuizResultResponse(quizResult);
    }

    @Override
    public Object getQuizHistory(Long userId, int page, int size) {
        Page<QuizResult> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<QuizResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getIsDelete, 0)
                .orderByDesc(QuizResult::getCreateTime);

        Page<QuizResult> resultPage = quizResultMapper.selectPage(pageResult, wrapper);

        List<QuizResultResponse> responses = new ArrayList<>();
        for (QuizResult qr : resultPage.getRecords()) {
            responses.add(buildQuizResultResponse(qr));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("records", responses);
        response.put("total", resultPage.getTotal());
        response.put("pages", resultPage.getPages());
        response.put("current", resultPage.getCurrent());
        response.put("size", resultPage.getSize());

        return response;
    }

    @Override
    public QuizResultResponse getQuizProgress(Long userId, String quizType) {
        QuizResult quizResult = getInProgressQuiz(userId, quizType);
        if (quizResult == null) {
            return null;
        }
        return buildQuizResultResponse(quizResult);
    }

    /**
     * 获取进行中的Quiz
     */
    private QuizResult getInProgressQuiz(Long userId, String quizType) {
        LambdaQueryWrapper<QuizResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getQuizType, quizType)
                .eq(QuizResult::getStatus, "in_progress")
                .eq(QuizResult::getIsDelete, 0)
                .orderByDesc(QuizResult::getCreateTime)
                .last("LIMIT 1");
        return quizResultMapper.selectOne(wrapper);
    }

    /**
     * 更新Quiz答案列表
     */
    private void updateQuizAnswers(QuizResult quizResult, String questionId, String answer) {
        Map<String, String> answers;
        if (quizResult.getAnswers() != null) {
            try {
                answers = fromJson(quizResult.getAnswers(), new TypeReference<Map<String, String>>() {});
            } catch (Exception e) {
                answers = new HashMap<>();
            }
        } else {
            answers = new HashMap<>();
        }
        answers.put(questionId, answer);
        quizResult.setAnswers(toJson(answers));
    }

    /**
     * 生成分析结果
     * 根据Quiz类型生成相应的分析结果
     */
    private Map<String, Object> generateAnalysisResult(QuizResult quizResult) {
        Map<String, Object> result = new HashMap<>();

        switch (quizResult.getQuizType()) {
            case "body_type":
                result.put("bodyType", analyzeBodyType(quizResult));
                result.put("description", "根据您的身体特征，我们推荐以下穿搭方案");
                break;
            case "style":
                result.put("stylePreferences", analyzeStylePreferences(quizResult));
                result.put("recommendedStyles", Arrays.asList("Casual", "Minimalist", "Modern"));
                break;
            case "scene":
                result.put("scenePreferences", analyzeScenePreferences(quizResult));
                result.put("recommendations", generateSceneRecommendations(quizResult));
                break;
            default:
                result.put("message", "Quiz完成，感谢您的参与");
        }

        result.put("completedAt", LocalDateTime.now().toString());
        return result;
    }

    /**
     * 分析体型类型
     */
    private String analyzeBodyType(QuizResult quizResult) {
        // 简单的体型分析逻辑，实际项目中应调用AI服务
        Map<String, String> answers = getAnswersMap(quizResult);
        String shoulder = answers.get("shoulder_width");
        String waist = answers.get("waist_width");
        String hip = answers.get("hip_width");

        if (shoulder != null && waist != null && hip != null) {
            if (Integer.parseInt(shoulder) > Integer.parseInt(hip)) {
                return "Inverted Triangle";
            } else if (Integer.parseInt(waist) < Integer.parseInt(hip) * 0.9) {
                return "Hourglass";
            } else if (Integer.parseInt(hip) > Integer.parseInt(shoulder)) {
                return "Pear";
            } else {
                return "Rectangle";
            }
        }
        return "Apple";
    }

    /**
     * 分析风格偏好
     */
    private List<String> analyzeStylePreferences(QuizResult quizResult) {
        // 简化逻辑，实际应调用AI服务
        Map<String, String> answers = getAnswersMap(quizResult);
        List<String> styles = new ArrayList<>();

        String style1 = answers.get("style_preference_1");
        if (style1 != null) {
            styles.add(style1);
        }

        return styles;
    }

    /**
     * 分析场景偏好
     */
    private List<String> analyzeScenePreferences(QuizResult quizResult) {
        Map<String, String> answers = getAnswersMap(quizResult);
        List<String> scenes = new ArrayList<>();

        String daily = answers.get("scene_daily");
        if ("true".equals(daily)) {
            scenes.add("日常场景");
        }
        String work = answers.get("scene_work");
        if ("true".equals(work)) {
            scenes.add("工作场景");
        }
        String date = answers.get("scene_date");
        if ("true".equals(date)) {
            scenes.add("约会场景");
        }

        return scenes;
    }

    /**
     * 生成场景推荐
     */
    private Map<String, List<String>> generateSceneRecommendations(QuizResult quizResult) {
        Map<String, List<String>> recommendations = new HashMap<>();
        recommendations.put("daily", Arrays.asList("休闲T恤", "牛仔裤", "运动鞋"));
        recommendations.put("work", Arrays.asList("衬衫", "西装裤", "乐福鞋"));
        recommendations.put("date", Arrays.asList("连衣裙", "高跟鞋", "手拿包"));
        return recommendations;
    }

    /**
     * 获取答案Map
     */
    private Map<String, String> getAnswersMap(QuizResult quizResult) {
        if (quizResult.getAnswers() == null) {
            return new HashMap<>();
        }
        try {
            return fromJson(quizResult.getAnswers(), new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    /**
     * 构建开始Quiz响应
     */
    private StartQuizResponse buildStartQuizResponse(QuizResult quizResult) {
        QuestionDTO firstQuestion = getQuestionByStep(quizResult.getQuizType(), 1);

        return StartQuizResponse.builder()
                .quizResultId(quizResult.getId())
                .step(quizResult.getStep())
                .totalSteps(getTotalSteps(quizResult.getQuizType()))
                .currentQuestion(firstQuestion)
                .build();
    }

    /**
     * 构建Quiz结果响应
     */
    private QuizResultResponse buildQuizResultResponse(QuizResult quizResult) {
        List<Map<String, Object>> answersList = new ArrayList<>();
        if (quizResult.getAnswers() != null) {
            try {
                Map<String, String> answers = fromJson(quizResult.getAnswers(),
                        new TypeReference<Map<String, String>>() {});
                for (Map.Entry<String, String> entry : answers.entrySet()) {
                    Map<String, Object> answerMap = new HashMap<>();
                    answerMap.put("questionId", entry.getKey());
                    answerMap.put("answer", entry.getValue());
                    answersList.add(answerMap);
                }
            } catch (Exception e) {
                log.warn("解析Quiz答案失败: {}", e.getMessage());
            }
        }

        Map<String, Object> resultMap = null;
        if (quizResult.getResult() != null) {
            try {
                resultMap = fromJson(quizResult.getResult(),
                        new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.warn("解析Quiz结果失败: {}", e.getMessage());
            }
        }

        return QuizResultResponse.builder()
                .id(quizResult.getId())
                .userId(quizResult.getUserId())
                .quizType(quizResult.getQuizType())
                .step(quizResult.getStep())
                .totalSteps(getTotalSteps(quizResult.getQuizType()))
                .status(quizResult.getStatus())
                .answers(answersList)
                .result(resultMap)
                .completedTime(quizResult.getCompletedTime())
                .createTime(quizResult.getCreateTime())
                .build();
    }

    /**
     * 根据步骤获取问题
     */
    private QuestionDTO getQuestionByStep(String quizType, int step) {
        List<QuestionDTO> questions = getQuestionsByQuizType(quizType);
        if (step <= questions.size()) {
            return questions.get(step - 1);
        }
        return null;
    }

    /**
     * 获取Quiz类型对应的所有问题
     */
    private List<QuestionDTO> getQuestionsByQuizType(String quizType) {
        List<QuestionDTO> questions = new ArrayList<>();

        switch (quizType) {
            case "body_type":
                questions.add(createQuestion("q1", "您的肩宽相对于臀部？", "single",
                        Arrays.asList(
                                createOption("narrower", "肩窄", null, "肩部比臀部窄"),
                                createOption("same", "差不多", null, "肩部和臀部差不多宽"),
                                createOption("wider", "肩宽", null, "肩部比臀部宽")
                        ), true, "测量您的肩宽和臀宽"));
                questions.add(createQuestion("q2", "您的腰型？", "single",
                        Arrays.asList(
                                createOption("thin", "细腰", null, "有明显腰线"),
                                createOption("average", "标准", null, "腰线不明显"),
                                createOption("thick", "粗腰", null, "腰部较粗")
                        ), true, "描述您的腰型"));
                questions.add(createQuestion("q3", "您的整体身形更接近？", "image",
                        Arrays.asList(
                                createOption("apple", "苹果型", null, null),
                                createOption("pear", "梨形", null, null),
                                createOption("hourglass", "沙漏型", null, null),
                                createOption("rectangle", "矩形", null, null),
                                createOption("inverted_triangle", "倒三角", null, null)
                        ), true, "选择最接近您身形的一张图"));
                break;

            case "style":
                questions.add(createQuestion("q1", "您喜欢哪种风格？", "image",
                        Arrays.asList(
                                createOption("casual", "休闲", null, null),
                                createOption("bohemian", "波西米亚", null, null),
                                createOption("minimalist", "极简", null, null),
                                createOption("vintage", "复古", null, null),
                                createOption("street", "街头", null, null)
                        ), true, "选择您最喜欢的风格"));
                questions.add(createQuestion("q2", "您偏好什么颜色的服装？", "multiple",
                        Arrays.asList(
                                createOption("black", "黑色", null, null),
                                createOption("white", "白色", null, null),
                                createOption("neutral", "中性色", null, null),
                                createOption("bright", "亮色", null, null),
                                createOption("pastel", "马卡龙色", null, null)
                        ), true, "可多选"));
                break;

            case "scene":
                questions.add(createQuestion("q1", "您需要穿搭的场景？", "multiple",
                        Arrays.asList(
                                createOption("daily", "日常", null, "日常生活"),
                                createOption("work", "工作", null, "职场办公"),
                                createOption("date", "约会", null, "约会聚会"),
                                createOption("special", "特殊场合", null, "婚礼/晚宴等")
                        ), true, "可多选"));
                questions.add(createQuestion("q2", "您希望服装给您带来什么感觉？", "single",
                        Arrays.asList(
                                createOption("confident", "自信", null, "让自己感觉更有自信"),
                                createOption("comfortable", "舒适", null, "穿着舒适轻松"),
                                createOption("elegant", "优雅", null, "展现优雅气质"),
                                createOption("trendy", "时尚", null, "紧跟潮流")
                        ), true, "选择最重要的"));
                break;
        }

        return questions;
    }

    /**
     * 创建问题
     */
    private QuestionDTO createQuestion(String questionId, String content, String type,
                                       List<OptionDTO> options, boolean required, String hint) {
        return QuestionDTO.builder()
                .questionId(questionId)
                .content(content)
                .type(type)
                .options(options)
                .required(required)
                .hint(hint)
                .build();
    }

    /**
     * 创建选项
     */
    private OptionDTO createOption(String optionId, String content, String imageUrl, String description) {
        return OptionDTO.builder()
                .optionId(optionId)
                .content(content)
                .imageUrl(imageUrl)
                .description(description)
                .build();
    }

    /**
     * 获取总步骤数
     */
    private int getTotalSteps(String quizType) {
        switch (quizType) {
            case "body_type":
                return 3;
            case "style":
                return 2;
            case "scene":
                return 2;
            default:
                return 5;
        }
    }

    /**
     * JSON序列化
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
            return null;
        }
    }

    /**
     * JSON反序列化
     */
    private <T> T fromJson(String json, TypeReference<T> typeRef) throws JsonProcessingException {
        return objectMapper.readValue(json, typeRef);
    }
}