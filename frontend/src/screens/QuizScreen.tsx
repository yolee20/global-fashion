import React, {useState, useEffect} from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
} from 'react-native';
import Icon from 'react-native-vector-icons/Ionicons';
import {apiClient} from '../utils/apiClient';
import {ApiEndpoints} from '../config/api';

export interface QuestionDTO {
  id: string;
  question: string;
  options: {id: string; text: string}[];
  icon: string;
}

export interface StartQuizResponse {
  quizId: string;
  currentQuestionIndex: number;
  question: QuestionDTO;
  totalQuestions: number;
}

export interface SubmitAnswerResponse {
  quizId: string;
  currentQuestionIndex: number;
  question: QuestionDTO | null;
  isComplete: boolean;
}

export interface QuizResultResponse {
  quizId: string;
  bodyType: string;
  skinTone: string;
  stylePreferences: string;
  createdAt: string;
}

export const QuizScreen: React.FC = () => {
  const [isLoading, setIsLoading] = useState(true);
  const [quizStarted, setQuizStarted] = useState(false);
  const [quizId, setQuizId] = useState<string | null>(null);
  const [currentStep, setCurrentStep] = useState(0);
  const [totalQuestions, setTotalQuestions] = useState(0);
  const [currentQuestion, setCurrentQuestion] = useState<QuestionDTO | null>(null);
  const [answers, setAnswers] = useState<Record<string, string>>({});
  const [showResult, setShowResult] = useState(false);
  const [result, setResult] = useState<QuizResultResponse | null>(null);

  useEffect(() => {
    checkQuizProgress();
  }, []);

  const checkQuizProgress = async () => {
    try {
      const progress = await apiClient.get<{quizId: string; currentQuestionIndex: number; completed: boolean}>(ApiEndpoints.QUIZ.PROGRESS);
      
      if (progress.quizId && !progress.completed) {
        setQuizId(progress.quizId);
        setCurrentStep(progress.currentQuestionIndex);
        await loadQuestion(progress.quizId, progress.currentQuestionIndex);
      } else if (progress.completed) {
        await loadResult(progress.quizId);
      } else {
        setQuizStarted(false);
      }
    } catch (e) {
      console.log('No existing quiz progress');
      setQuizStarted(false);
    } finally {
      setIsLoading(false);
    }
  };

  const startQuiz = async () => {
    setIsLoading(true);
    try {
      const response = await apiClient.post<StartQuizResponse>(ApiEndpoints.QUIZ.START, {quizType: 'style'});
      setQuizId(response.quizId);
      setCurrentStep(response.currentQuestionIndex);
      setCurrentQuestion(response.question);
      setTotalQuestions(response.totalQuestions);
      setQuizStarted(true);
    } catch (e) {
      Alert.alert('Error', 'Failed to start quiz');
    } finally {
      setIsLoading(false);
    }
  };

  const loadQuestion = async (quizId: string, questionIndex: number) => {
    try {
      const progress = await apiClient.get<{question: QuestionDTO; totalQuestions: number}>(
        `${ApiEndpoints.QUIZ.BASE}/question/${questionIndex}`
      );
      setCurrentQuestion(progress.question);
      setTotalQuestions(progress.totalQuestions);
    } catch (e) {
      Alert.alert('Error', 'Failed to load question');
    }
  };

  const handleSelect = (optionId: string) => {
    if (currentQuestion) {
      setAnswers(prev => ({...prev, [currentQuestion.id]: optionId}));
    }
  };

  const handleNext = async () => {
    if (!currentQuestion || !answers[currentQuestion.id]) {
      Alert.alert('Error', 'Please select an option');
      return;
    }

    setIsLoading(true);
    try {
      const response = await apiClient.post<SubmitAnswerResponse>(ApiEndpoints.QUIZ.ANSWER, {
        quizId,
        questionId: currentQuestion.id,
        answerId: answers[currentQuestion.id],
      });

      if (response.isComplete) {
        await loadResult(response.quizId);
      } else {
        setCurrentStep(response.currentQuestionIndex);
        setCurrentQuestion(response.question!);
      }
    } catch (e) {
      Alert.alert('Error', 'Failed to submit answer');
    } finally {
      setIsLoading(false);
    }
  };

  const handleComplete = async () => {
    if (!currentQuestion || !answers[currentQuestion.id]) {
      Alert.alert('Error', 'Please select an option');
      return;
    }

    setIsLoading(true);
    try {
      await apiClient.post(ApiEndpoints.QUIZ.COMPLETE, {
        quizId,
        finalAnswers: answers,
      });
      await loadResult(quizId!);
    } catch (e) {
      Alert.alert('Error', 'Failed to complete quiz');
    } finally {
      setIsLoading(false);
    }
  };

  const loadResult = async (quizId: string) => {
    try {
      const quizResult = await apiClient.get<QuizResultResponse>(ApiEndpoints.QUIZ.RESULT(quizId));
      setResult(quizResult);
      setShowResult(true);
    } catch (e) {
      Alert.alert('Error', 'Failed to load result');
    }
  };

  const handleRetry = () => {
    setShowResult(false);
    setQuizStarted(false);
    setQuizId(null);
    setCurrentStep(0);
    setAnswers({});
    setResult(null);
  };

  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#6366F1" />
      </View>
    );
  }

  if (showResult && result) {
    return (
      <ScrollView style={styles.container}>
        <View style={styles.header}>
          <Text style={styles.title}>Quiz Complete!</Text>
          <Text style={styles.subtitle}>Here's your style profile</Text>
        </View>

        <View style={styles.resultCard}>
          <View style={styles.resultIcon}>
            <Icon name="checkmark-circle" size={48} color="#10B981" />
          </View>
          <Text style={styles.resultTitle}>Your Style Profile</Text>
          
          <View style={styles.resultItems}>
            <View style={styles.resultItem}>
              <Icon name="body" size={24} color="#6366F1" />
              <View>
                <Text style={styles.resultLabel}>Body Type</Text>
                <Text style={styles.resultValue}>{result.bodyType}</Text>
              </View>
            </View>
            
            <View style={styles.resultItem}>
              <Icon name="color-palette" size={24} color="#6366F1" />
              <View>
                <Text style={styles.resultLabel}>Skin Tone</Text>
                <Text style={styles.resultValue}>{result.skinTone}</Text>
              </View>
            </View>
            
            <View style={styles.resultItem}>
              <Icon name="shirt" size={24} color="#6366F1" />
              <View>
                <Text style={styles.resultLabel}>Style</Text>
                <Text style={styles.resultValue}>{result.stylePreferences}</Text>
              </View>
            </View>
          </View>

          <TouchableOpacity style={styles.retryButton} onPress={handleRetry}>
            <Text style={styles.retryButtonText}>Take Quiz Again</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>
    );
  }

  if (!quizStarted) {
    return (
      <ScrollView style={styles.container}>
        <View style={styles.header}>
          <Text style={styles.title}>Style Quiz</Text>
          <Text style={styles.subtitle}>Help us understand your style preferences</Text>
        </View>

        <View style={styles.introCard}>
          <View style={styles.introIcon}>
            <Icon name="lightbulb" size={48} color="#F59E0B" />
          </View>
          <Text style={styles.introTitle}>Discover Your Style</Text>
          <Text style={styles.introDescription}>
            Answer a few simple questions and we'll create your personalized style profile.
            This will help us provide better fashion recommendations tailored just for you.
          </Text>
          
          <TouchableOpacity style={styles.startButton} onPress={startQuiz}>
            <Text style={styles.startButtonText}>Start Quiz</Text>
            <Icon name="arrow-forward" size={20} color="#FFFFFF" />
          </TouchableOpacity>
        </View>
      </ScrollView>
    );
  }

  if (!currentQuestion) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#6366F1" />
      </View>
    );
  }

  const isLastQuestion = currentStep === totalQuestions - 1;

  return (
    <ScrollView style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>Style Quiz</Text>
        <Text style={styles.subtitle}>Question {currentStep + 1} of {totalQuestions}</Text>
      </View>

      <View style={styles.progressContainer}>
        <View style={styles.progressBar}>
          <View
            style={[
              styles.progressFill,
              {width: `${((currentStep + 1) / totalQuestions) * 100}%`},
            ]}
          />
        </View>
      </View>

      <View style={styles.questionCard}>
        <View style={styles.questionIcon}>
          <Icon name={currentQuestion.icon || 'help-circle'} size={32} color="#6366F1" />
        </View>
        <Text style={styles.questionText}>{currentQuestion.question}</Text>

        <View style={styles.options}>
          {currentQuestion.options.map((option) => (
            <TouchableOpacity
              key={option.id}
              style={[
                styles.optionButton,
                answers[currentQuestion.id] === option.id && styles.optionSelected,
              ]}
              onPress={() => handleSelect(option.id)}>
              <Text
                style={[
                  styles.optionText,
                  answers[currentQuestion.id] === option.id && styles.optionTextSelected,
                ]}>
                {option.text}
              </Text>
            </TouchableOpacity>
          ))}
        </View>
      </View>

      <View style={styles.navigation}>
        <TouchableOpacity
          style={[styles.navButton, isLastQuestion ? styles.submitButton : styles.nextButton]}
          onPress={isLastQuestion ? handleComplete : handleNext}>
          <Text style={isLastQuestion ? styles.submitButtonText : styles.nextButtonText}>
            {isLastQuestion ? 'Submit' : 'Next'}
          </Text>
          <Icon name={isLastQuestion ? 'checkmark-circle' : 'chevron-forward'} size={20} color="#FFFFFF" />
        </TouchableOpacity>
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F9FAFB',
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  header: {
    padding: 20,
    paddingTop: 60,
    backgroundColor: '#FFFFFF',
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#1F2937',
  },
  subtitle: {
    fontSize: 14,
    color: '#6B7280',
    marginTop: 4,
  },
  introCard: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    alignItems: 'center',
  },
  introIcon: {
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: '#FEF3C7',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 20,
  },
  introTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#1F2937',
    marginBottom: 12,
  },
  introDescription: {
    fontSize: 14,
    color: '#6B7280',
    textAlign: 'center',
    marginBottom: 24,
    lineHeight: 20,
  },
  startButton: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    paddingHorizontal: 32,
    borderRadius: 12,
    backgroundColor: '#6366F1',
    gap: 8,
  },
  startButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
    fontSize: 16,
  },
  progressContainer: {
    padding: 20,
    backgroundColor: '#FFFFFF',
  },
  progressBar: {
    height: 8,
    backgroundColor: '#E5E7EB',
    borderRadius: 4,
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#6366F1',
    borderRadius: 4,
  },
  questionCard: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    alignItems: 'center',
  },
  questionIcon: {
    width: 64,
    height: 64,
    borderRadius: 32,
    backgroundColor: '#EEF2FF',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 20,
  },
  questionText: {
    fontSize: 20,
    fontWeight: '600',
    color: '#1F2937',
    textAlign: 'center',
    marginBottom: 24,
  },
  options: {
    width: '100%',
    gap: 12,
  },
  optionButton: {
    padding: 16,
    backgroundColor: '#F3F4F6',
    borderRadius: 12,
    alignItems: 'center',
  },
  optionSelected: {
    backgroundColor: '#6366F1',
  },
  optionText: {
    fontSize: 16,
    color: '#1F2937',
  },
  optionTextSelected: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  navigation: {
    padding: 20,
  },
  navButton: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    paddingHorizontal: 32,
    borderRadius: 12,
    justifyContent: 'center',
    gap: 8,
    marginLeft: 'auto',
  },
  nextButton: {
    backgroundColor: '#6366F1',
  },
  nextButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  submitButton: {
    backgroundColor: '#10B981',
  },
  submitButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  resultCard: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    alignItems: 'center',
  },
  resultIcon: {
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: '#D1FAE5',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 16,
  },
  resultTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#1F2937',
    marginBottom: 20,
  },
  resultItems: {
    width: '100%',
    gap: 16,
    marginBottom: 24,
  },
  resultItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    padding: 16,
    backgroundColor: '#F9FAFB',
    borderRadius: 12,
  },
  resultLabel: {
    fontSize: 12,
    color: '#6B7280',
  },
  resultValue: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1F2937',
  },
  retryButton: {
    padding: 16,
    paddingHorizontal: 32,
    borderRadius: 12,
    backgroundColor: '#6366F1',
  },
  retryButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
    fontSize: 16,
  },
});