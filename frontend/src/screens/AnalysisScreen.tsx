import React, {useState, useEffect} from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
  Image,
} from 'react-native';
import Icon from 'react-native-vector-icons/Ionicons';
import * as ImagePicker from 'react-native-image-picker';
import {apiClient} from '../utils/apiClient';
import {ApiEndpoints} from '../config/api';

export interface AnalysisRecord {
  id: string;
  type: string;
  date: string;
  imageUrl: string;
  bodyType?: string;
  styleSuggestion?: string;
}

export interface AnalysisResult {
  id: string;
  bodyType: string;
  skinTone: string;
  styleSuggestion: string;
  recommendations: string[];
  imageUrl: string;
  createdAt: string;
}

export const AnalysisScreen: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [history, setHistory] = useState<AnalysisRecord[]>([]);
  const [selectedImage, setSelectedImage] = useState<string | null>(null);
  const [showResult, setShowResult] = useState(false);
  const [analysisResult, setAnalysisResult] = useState<AnalysisResult | null>(null);

  useEffect(() => {
    loadHistory();
  }, []);

  const loadHistory = async () => {
    setIsLoading(true);
    try {
      const records = await apiClient.get<AnalysisRecord[]>(ApiEndpoints.AI.HISTORY);
      setHistory(records);
    } catch (e) {
      console.log('Failed to load analysis history');
    } finally {
      setIsLoading(false);
    }
  };

  const handleImageSelect = async () => {
    const options: ImagePicker.ImagePickerOptions = {
      mediaType: 'photo',
      quality: 0.8,
      maxWidth: 1024,
      maxHeight: 1024,
    };

    ImagePicker.launchImageLibrary(options, async (response) => {
      if (response.didCancel) {
        return;
      }

      if (response.errorCode) {
        Alert.alert('Error', response.errorMessage || 'Failed to select image');
        return;
      }

      if (response.assets && response.assets.length > 0) {
        const imageUri = response.assets[0].uri;
        setSelectedImage(imageUri);
        await analyzeImage(imageUri);
      }
    });
  };

  const handleCameraCapture = async () => {
    const options: ImagePicker.ImagePickerOptions = {
      mediaType: 'photo',
      quality: 0.8,
      maxWidth: 1024,
      maxHeight: 1024,
    };

    ImagePicker.launchCamera(options, async (response) => {
      if (response.didCancel) {
        return;
      }

      if (response.errorCode) {
        Alert.alert('Error', response.errorMessage || 'Failed to capture image');
        return;
      }

      if (response.assets && response.assets.length > 0) {
        const imageUri = response.assets[0].uri;
        setSelectedImage(imageUri);
        await analyzeImage(imageUri);
      }
    });
  };

  const analyzeImage = async (imageUri: string) => {
    setIsAnalyzing(true);
    
    try {
      const formData = new FormData();
      const fileName = imageUri.split('/').pop();
      
      formData.append('image', {
        uri: imageUri,
        type: 'image/jpeg',
        name: fileName || 'photo.jpg',
      } as any);

      const result = await apiClient.upload<AnalysisResult>(ApiEndpoints.AI.ANALYZE, formData);
      setAnalysisResult(result);
      setShowResult(true);
      await loadHistory();
    } catch (e) {
      Alert.alert('Error', 'Failed to analyze image');
    } finally {
      setIsAnalyzing(false);
      setSelectedImage(null);
    }
  };

  const handleHistoryItemPress = async (item: AnalysisRecord) => {
    setIsLoading(true);
    try {
      const result = await apiClient.get<AnalysisResult>(ApiEndpoints.AI.RESULT(item.id));
      setAnalysisResult(result);
      setShowResult(true);
    } catch (e) {
      Alert.alert('Error', 'Failed to load analysis result');
    } finally {
      setIsLoading(false);
    }
  };

  const handleBack = () => {
    setShowResult(false);
    setAnalysisResult(null);
  };

  if (isLoading && !showResult) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#6366F1" />
      </View>
    );
  }

  if (showResult && analysisResult) {
    return (
      <ScrollView style={styles.container}>
        <View style={styles.header}>
          <TouchableOpacity style={styles.backButton} onPress={handleBack}>
            <Icon name="chevron-back" size={24} color="#1F2937" />
          </TouchableOpacity>
          <Text style={styles.title}>Analysis Result</Text>
          <View style={styles.placeholder} />
        </View>

        <View style={styles.resultImageContainer}>
          <Image source={{uri: analysisResult.imageUrl}} style={styles.resultImage} />
        </View>

        <View style={styles.resultCard}>
          <View style={styles.resultItem}>
            <Icon name="body" size={24} color="#6366F1" />
            <View>
              <Text style={styles.resultLabel}>Body Type</Text>
              <Text style={styles.resultValue}>{analysisResult.bodyType}</Text>
            </View>
          </View>

          <View style={styles.resultItem}>
            <Icon name="color-palette" size={24} color="#6366F1" />
            <View>
              <Text style={styles.resultLabel}>Skin Tone</Text>
              <Text style={styles.resultValue}>{analysisResult.skinTone}</Text>
            </View>
          </View>

          <View style={styles.resultItemFull}>
            <Icon name="shirt" size={24} color="#6366F1" />
            <View style={styles.resultContent}>
              <Text style={styles.resultLabel}>Style Suggestion</Text>
              <Text style={styles.resultValue}>{analysisResult.styleSuggestion}</Text>
            </View>
          </View>
        </View>

        <View style={styles.recommendationsCard}>
          <Text style={styles.sectionTitle}>Recommendations</Text>
          <View style={styles.recommendationsList}>
            {analysisResult.recommendations.map((rec, index) => (
              <View key={index} style={styles.recommendationItem}>
                <Icon name="check-circle" size={16} color="#10B981" />
                <Text style={styles.recommendationText}>{rec}</Text>
              </View>
            ))}
          </View>
        </View>

        <TouchableOpacity style={styles.newAnalysisButton} onPress={handleBack}>
          <Text style={styles.newAnalysisButtonText}>New Analysis</Text>
        </TouchableOpacity>
      </ScrollView>
    );
  }

  return (
    <ScrollView style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>AI Analysis</Text>
        <Text style={styles.subtitle}>Body analysis & outfit matching</Text>
      </View>

      <View style={styles.uploadSection}>
        <TouchableOpacity style={styles.uploadCard} onPress={handleCameraCapture}>
          <View style={styles.uploadIcon}>
            <Icon name="camera" size={48} color="#6366F1" />
          </View>
          <Text style={styles.uploadTitle}>Take Photo</Text>
          <Text style={styles.uploadDesc}>
            Take a full-body photo for analysis
          </Text>
        </TouchableOpacity>

        <View style={styles.divider}>
          <View style={styles.dividerLine} />
          <Text style={styles.dividerText}>or</Text>
          <View style={styles.dividerLine} />
        </View>

        <TouchableOpacity style={styles.galleryButton} onPress={handleImageSelect}>
          <Icon name="images" size={20} color="#6366F1" />
          <Text style={styles.galleryButtonText}>Choose from Gallery</Text>
        </TouchableOpacity>
      </View>

      {isAnalyzing && (
        <View style={styles.analyzingOverlay}>
          <ActivityIndicator size="large" color="#6366F1" />
          <Text style={styles.analyzingText}>Analyzing...</Text>
        </View>
      )}

      <Text style={styles.sectionTitle}>History</Text>
      {history.length === 0 ? (
        <View style={styles.emptyState}>
          <Icon name="images-outline" size={64} color="#D1D5DB" />
          <Text style={styles.emptyText}>No analysis history yet</Text>
          <Text style={styles.emptyHint}>Upload a photo to get started</Text>
        </View>
      ) : (
        <View style={styles.historyList}>
          {history.map(item => (
            <TouchableOpacity
              key={item.id}
              style={styles.historyCard}
              onPress={() => handleHistoryItemPress(item)}>
              {item.imageUrl ? (
                <Image source={{uri: item.imageUrl}} style={styles.historyImage} />
              ) : (
                <View style={styles.historyImagePlaceholder}>
                  <Icon name="image" size={24} color="#9CA3AF" />
                </View>
              )}
              <View style={styles.historyInfo}>
                <Text style={styles.historyType}>{item.type}</Text>
                <Text style={styles.historyDate}>{item.date}</Text>
              </View>
              <Icon name="chevron-forward" size={20} color="#9CA3AF" />
            </TouchableOpacity>
          ))}
        </View>
      )}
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
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  backButton: {
    padding: 8,
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#1F2937',
    flex: 1,
  },
  placeholder: {
    width: 40,
  },
  subtitle: {
    fontSize: 14,
    color: '#6B7280',
    marginTop: 4,
    paddingHorizontal: 20,
    backgroundColor: '#FFFFFF',
    paddingBottom: 12,
  },
  uploadSection: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    alignItems: 'center',
  },
  uploadCard: {
    alignItems: 'center',
    padding: 32,
    borderWidth: 2,
    borderColor: '#E5E7EB',
    borderStyle: 'dashed',
    borderRadius: 16,
    width: '100%',
  },
  uploadIcon: {
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: '#EEF2FF',
    justifyContent: 'center',
    alignItems: 'center',
  },
  uploadTitle: {
    fontSize: 18,
    fontWeight: '600',
    color: '#1F2937',
    marginTop: 16,
  },
  uploadDesc: {
    fontSize: 14,
    color: '#6B7280',
    marginTop: 8,
    textAlign: 'center',
  },
  divider: {
    flexDirection: 'row',
    alignItems: 'center',
    width: '100%',
    marginVertical: 20,
  },
  dividerLine: {
    flex: 1,
    height: 1,
    backgroundColor: '#E5E7EB',
  },
  dividerText: {
    paddingHorizontal: 16,
    color: '#6B7280',
  },
  galleryButton: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    backgroundColor: '#EEF2FF',
    borderRadius: 12,
    gap: 8,
  },
  galleryButtonText: {
    color: '#6366F1',
    fontWeight: '600',
  },
  analyzingOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(255, 255, 255, 0.9)',
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 100,
  },
  analyzingText: {
    marginTop: 16,
    color: '#6366F1',
    fontSize: 16,
    fontWeight: '600',
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: '600',
    color: '#1F2937',
    marginHorizontal: 20,
    marginTop: 20,
    marginBottom: 12,
  },
  emptyState: {
    alignItems: 'center',
    padding: 40,
  },
  emptyText: {
    color: '#9CA3AF',
    marginTop: 16,
    fontSize: 16,
  },
  emptyHint: {
    color: '#D1D5DB',
    marginTop: 8,
    fontSize: 14,
  },
  historyList: {
    padding: 20,
    gap: 12,
  },
  historyCard: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    padding: 16,
    borderRadius: 12,
    gap: 16,
  },
  historyImage: {
    width: 60,
    height: 60,
    borderRadius: 8,
    resizeMode: 'cover',
  },
  historyImagePlaceholder: {
    width: 60,
    height: 60,
    borderRadius: 8,
    backgroundColor: '#F3F4F6',
    justifyContent: 'center',
    alignItems: 'center',
  },
  historyInfo: {
    flex: 1,
  },
  historyType: {
    fontSize: 16,
    fontWeight: '500',
    color: '#1F2937',
  },
  historyDate: {
    fontSize: 12,
    color: '#6B7280',
    marginTop: 4,
  },
  resultImageContainer: {
    margin: 20,
    borderRadius: 16,
    overflow: 'hidden',
    backgroundColor: '#FFFFFF',
  },
  resultImage: {
    width: '100%',
    height: 250,
    resizeMode: 'cover',
  },
  resultCard: {
    margin: 20,
    padding: 20,
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    gap: 16,
  },
  resultItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    padding: 12,
    backgroundColor: '#F9FAFB',
    borderRadius: 12,
  },
  resultItemFull: {
    flexDirection: 'row',
    gap: 12,
    padding: 12,
    backgroundColor: '#F9FAFB',
    borderRadius: 12,
  },
  resultContent: {
    flex: 1,
  },
  resultLabel: {
    fontSize: 12,
    color: '#6B7280',
  },
  resultValue: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1F2937',
    marginTop: 4,
  },
  recommendationsCard: {
    margin: 20,
    padding: 20,
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
  },
  recommendationsList: {
    gap: 12,
    marginTop: 12,
  },
  recommendationItem: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 8,
    padding: 12,
    backgroundColor: '#ECFDF5',
    borderRadius: 8,
  },
  recommendationText: {
    color: '#065F46',
    flex: 1,
  },
  newAnalysisButton: {
    margin: 20,
    padding: 16,
    backgroundColor: '#6366F1',
    borderRadius: 12,
    alignItems: 'center',
  },
  newAnalysisButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
    fontSize: 16,
  },
});