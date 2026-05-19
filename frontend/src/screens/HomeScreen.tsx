import React from 'react';
import {View, Text, StyleSheet, ScrollView, TouchableOpacity} from 'react-native';
import {useAuth} from '../context/AuthContext';
import Icon from 'react-native-vector-icons/Ionicons';

export const HomeScreen: React.FC = () => {
  const {user} = useAuth();

  const features = [
    {
      icon: 'body',
      title: 'Body Analysis',
      description: 'Analyze your body type',
      color: '#6366F1',
    },
    {
      icon: 'shirt',
      title: 'Style Quiz',
      description: 'Discover your style',
      color: '#EC4899',
    },
    {
      icon: 'images',
      title: 'Outfit Matching',
      description: 'AI-powered recommendations',
      color: '#10B981',
    },
    {
      icon: 'diamond',
      title: 'Premium',
      description: 'Unlock all features',
      color: '#F59E0B',
    },
  ];

  return (
    <ScrollView style={styles.container}>
      <View style={styles.header}>
        <View>
          <Text style={styles.greeting}>Hello, {user?.name || 'Fashionista'}!</Text>
          <Text style={styles.subtitle}>Let's find your perfect style</Text>
        </View>
        <TouchableOpacity style={styles.avatar}>
          <Icon name="person" size={24} color="#FFFFFF" />
        </TouchableOpacity>
      </View>

      <View style={styles.pointsCard}>
        <View style={styles.pointsInfo}>
          <Text style={styles.pointsLabel}>Your Points</Text>
          <Text style={styles.pointsValue}>{user?.points || 0}</Text>
        </View>
        <View style={styles.vipBadge}>
          <Text style={styles.vipText}>
            {user?.vipLevel === 0 ? 'VIP 0' : user?.vipLevel === 1 ? 'Silver' : 'Gold'}
          </Text>
        </View>
      </View>

      <Text style={styles.sectionTitle}>Features</Text>
      <View style={styles.featuresGrid}>
        {features.map((feature, index) => (
          <TouchableOpacity key={index} style={styles.featureCard}>
            <View style={[styles.featureIcon, {backgroundColor: feature.color}]}>
              <Icon name={feature.icon} size={24} color="#FFFFFF" />
            </View>
            <Text style={styles.featureTitle}>{feature.title}</Text>
            <Text style={styles.featureDesc}>{feature.description}</Text>
          </TouchableOpacity>
        ))}
      </View>

      <Text style={styles.sectionTitle}>Quick Actions</Text>
      <View style={styles.actions}>
        <TouchableOpacity style={styles.actionButton}>
          <Icon name="camera" size={20} color="#6366F1" />
          <Text style={styles.actionText}>Take Photo</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionButton}>
          <Icon name="image" size={20} color="#6366F1" />
          <Text style={styles.actionText}>Choose from Gallery</Text>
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
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 20,
    paddingTop: 60,
    backgroundColor: '#FFFFFF',
  },
  greeting: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#1F2937',
  },
  subtitle: {
    fontSize: 14,
    color: '#6B7280',
    marginTop: 4,
  },
  avatar: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#6366F1',
    justifyContent: 'center',
    alignItems: 'center',
  },
  pointsCard: {
    margin: 20,
    padding: 20,
    backgroundColor: '#6366F1',
    borderRadius: 16,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  pointsInfo: {},
  pointsLabel: {
    color: '#E0E7FF',
    fontSize: 14,
  },
  pointsValue: {
    color: '#FFFFFF',
    fontSize: 32,
    fontWeight: 'bold',
  },
  vipBadge: {
    backgroundColor: 'rgba(255,255,255,0.2)',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 20,
  },
  vipText: {
    color: '#FFFFFF',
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
  featuresGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    paddingHorizontal: 12,
  },
  featureCard: {
    width: '46%',
    margin: '2%',
    backgroundColor: '#FFFFFF',
    borderRadius: 16,
    padding: 16,
    alignItems: 'center',
  },
  featureIcon: {
    width: 48,
    height: 48,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 12,
  },
  featureTitle: {
    fontSize: 14,
    fontWeight: '600',
    color: '#1F2937',
  },
  featureDesc: {
    fontSize: 12,
    color: '#6B7280',
    marginTop: 4,
    textAlign: 'center',
  },
  actions: {
    flexDirection: 'row',
    paddingHorizontal: 20,
    gap: 12,
  },
  actionButton: {
    flex: 1,
    flexDirection: 'row',
    backgroundColor: '#FFFFFF',
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  actionText: {
    color: '#6366F1',
    fontWeight: '500',
  },
});